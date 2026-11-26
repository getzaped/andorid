package com.orblabs.zaped.data.repository

import com.orblabs.zaped.data.model.Attendee
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.EventCategory
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

interface CalendarRepository {
    val events: Flow<List<CalendarEvent>>
    val isLoading: Flow<Boolean>

    suspend fun refresh(from: LocalDate, to: LocalDate): NetworkResult<Unit>
    suspend fun getEvents(from: String, to: String, fromDay: String, toDay: String): NetworkResult<List<CalendarEvent>>
    suspend fun createEvent(request: CreateCalendarEventRequest): NetworkResult<CalendarEvent>
    suspend fun updateEvent(id: String, request: UpdateCalendarEventRequest): NetworkResult<CalendarEvent>
    suspend fun deleteEvent(id: String): NetworkResult<Unit>
    suspend fun respondToEvent(id: String, response: String): NetworkResult<CalendarEvent>

    /** Forgets cached events, e.g. on sign-out. */
    fun clear()
}

class CalendarRepositoryImpl(
    private val api: com.orblabs.zaped.network.api.CalendarApiService,
) : CalendarRepository {

    private val _events = kotlinx.coroutines.flow.MutableStateFlow<List<CalendarEvent>>(emptyList())
    override val events: Flow<List<CalendarEvent>> = _events

    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(false)
    override val isLoading: Flow<Boolean> = _isLoading

    override suspend fun refresh(from: LocalDate, to: LocalDate): NetworkResult<Unit> {
        _isLoading.value = true
        val validFrom = if (from.isAfter(to)) to else from
        val validTo = if (from.isAfter(to)) from else to
        val fromInstant = validFrom.atStartOfDay(ZoneId.systemDefault()).toInstant().toString()
        val toInstant = validTo.atStartOfDay(ZoneId.systemDefault()).toInstant().toString()
        val result = api.getEvents(
            from = fromInstant,
            to = toInstant,
            fromDay = validFrom.toString(),
            toDay = validTo.toString(),
        )
        _isLoading.value = false
        return when (result) {
            is NetworkResult.Success -> {
                try {
                    _events.value = result.data.map { it.toDomainModel() }
                    NetworkResult.Success(Unit)
                } catch (e: Exception) {
                    NetworkResult.Error(com.orblabs.zaped.network.model.NetworkError.UnknownError(e))
                }
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun getEvents(from: String, to: String, fromDay: String, toDay: String): NetworkResult<List<CalendarEvent>> {
        val validFrom = if (from > to) to else from
        val validTo = if (from > to) from else to
        val validFromDay = if (fromDay > toDay) toDay else fromDay
        val validToDay = if (fromDay > toDay) fromDay else toDay
        val result = api.getEvents(from = validFrom, to = validTo, fromDay = validFromDay, toDay = validToDay)
        return when (result) {
            is NetworkResult.Success -> {
                try {
                    NetworkResult.Success(result.data.map { it.toDomainModel() })
                } catch (e: Exception) {
                    NetworkResult.Error(com.orblabs.zaped.network.model.NetworkError.UnknownError(e))
                }
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun createEvent(request: CreateCalendarEventRequest): NetworkResult<CalendarEvent> {
        val validTimes = validateTimes(request.times)
        val validRequest = request.copy(times = validTimes)
        val result = api.createEvent(validRequest)
        return when (result) {
            is NetworkResult.Success -> {
                val domain = result.data.toDomainModel()
                _events.value = (_events.value + domain).distinctBy { it.id }
                NetworkResult.Success(domain)
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun updateEvent(id: String, request: UpdateCalendarEventRequest): NetworkResult<CalendarEvent> {
        val validTimes = request.times?.let { validateTimes(it) }
        val validRequest = if (validTimes != null) request.copy(times = validTimes) else request
        val result = api.updateEvent(id, validRequest)
        return when (result) {
            is NetworkResult.Success -> {
                val domain = result.data.toDomainModel()
                _events.value = _events.value.map { if (it.id == id) domain else it }
                NetworkResult.Success(domain)
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun deleteEvent(id: String): NetworkResult<Unit> {
        val result = api.deleteEvent(id)
        return when (result) {
            is NetworkResult.Success -> {
                _events.value = _events.value.filter { it.id != id }
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> result
        }
    }

    override fun clear() {
        _events.value = emptyList()
    }

    override suspend fun respondToEvent(id: String, response: String): NetworkResult<CalendarEvent> {
        val result = api.respondToEvent(
            id,
            com.orblabs.zaped.network.model.calendar.RespondCalendarEventRequest(response = response),
        )
        return when (result) {
            is NetworkResult.Success -> {
                val domain = result.data.toDomainModel()
                _events.value = _events.value.map { if (it.id == id) domain else it }
                NetworkResult.Success(domain)
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    private fun CalendarEventDto.toDomainModel(): CalendarEvent {
        val startStr = startsAt
        val endStr = endsAt
        val startDateStr = startDate
        val endDateStr = endDate
        val parsedStartTime = when {
            !startStr.isNullOrBlank() -> parseDateTime(startStr)
            !startDateStr.isNullOrBlank() -> LocalDate.parse(startDateStr).atStartOfDay()
            else -> LocalDateTime.now()
        }
        val parsedEndTime = when {
            !endStr.isNullOrBlank() -> parseDateTime(endStr)
            !endDateStr.isNullOrBlank() -> LocalDate.parse(endDateStr).atStartOfDay()
            else -> parsedStartTime.plusHours(1)
        }
        return CalendarEvent(
            id = id,
            title = title?.takeIf { it.isNotBlank() } ?: "Untitled Event",
            startTime = parsedStartTime,
            endTime = parsedEndTime,
            description = description ?: "",
            isAllDay = isAllDay,
            category = EventCategory.WORK,
            colorHex = calendarColor.takeIf { it.isNotBlank() },
            location = location ?: "",
            attendees = attendees.map {
                Attendee(
                    email = it.email,
                    name = it.name,
                    responseStatus = it.responseStatus,
                    isOrganizer = it.isOrganizer,
                    isSelf = it.isSelf,
                )
            },
            calendarId = calendarId,
            calendarName = calendarName,
            conferenceUrl = conferenceUrl,
            responseStatus = responseStatus,
            canRespond = canRespond,
            isEditable = isEditable,
        )
    }

    private fun parseDateTime(dateTimeString: String): LocalDateTime {
        return try {
            Instant.parse(dateTimeString).atZone(ZoneId.systemDefault()).toLocalDateTime()
        } catch (_: Exception) {
            try {
                LocalDateTime.parse(dateTimeString)
            } catch (_: Exception) {
                LocalDateTime.now()
            }
        }
    }

    private fun validateTimes(times: com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto): com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto {
        val startStr = times.startsAt
        val endStr = times.endsAt
        val startDateStr = times.startDate
        val endDateStr = times.endDate

        val finalStartsAt = if (startStr != null && endStr != null && startStr > endStr) endStr else startStr
        val finalEndsAt = if (startStr != null && endStr != null && startStr > endStr) startStr else endStr

        val finalStartDate = if (startDateStr != null && endDateStr != null && startDateStr > endDateStr) endDateStr else startDateStr
        val finalEndDate = if (startDateStr != null && endDateStr != null && startDateStr > endDateStr) startDateStr else endDateStr

        return times.copy(
            startsAt = finalStartsAt,
            endsAt = finalEndsAt,
            startDate = finalStartDate,
            endDate = finalEndDate
        )
    }
}