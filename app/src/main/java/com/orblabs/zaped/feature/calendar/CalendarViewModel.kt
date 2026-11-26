package com.orblabs.zaped.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator
import com.orblabs.zaped.data.model.Attendee
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.data.model.EventCategory
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What [CalendarScreen] renders: state for header, settings, date selection, view mode, and events. */
internal data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentViewMode: CalendarViewMode = CalendarViewMode.SCHEDULED,
    val is24HourFormat: Boolean = false,
    val events: List<CalendarEvent> = emptyList(),
    val positionedEventsByDay: Map<LocalDate, List<PositionedCalendarEvent>> = emptyMap(),
    val filteredEvents: List<CalendarEvent> = emptyList(),
    val dateHeader: DateHeader = DateHeader("", ""),
    val initials: String = "",
    val threeDayAnchor: LocalDate = LocalDate.now(),
    val availableCalendars: List<String> = emptyList(),
)

/**
 * Manages the calendar tab's state: date selection, view mode ([CalendarViewMode]),
 * 24-hour formatting preferences, and filtered/positioned events.
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val calendarRepository: CalendarRepository,
    calendarConnectionRepository: CalendarConnectionRepository,
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayedDate = MutableStateFlow(LocalDate.now())
    val displayedDate: StateFlow<LocalDate> = _displayedDate.asStateFlow()

    private val _currentViewMode = MutableStateFlow(CalendarViewMode.SCHEDULED)
    val currentViewMode: StateFlow<CalendarViewMode> = _currentViewMode.asStateFlow()

    private val _threeDayAnchor = MutableStateFlow(LocalDate.now())
    val threeDayAnchor: StateFlow<LocalDate> = _threeDayAnchor.asStateFlow()

    private val _is24HourFormat = MutableStateFlow(false)
    val is24HourFormat: StateFlow<Boolean> = _is24HourFormat.asStateFlow()

    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    init {
        viewModelScope.launch {
            calendarRepository.events.collect { _events.value = it }
        }
        viewModelScope.launch {
            calendarConnectionRepository.calendarsChanged.collect { loadEvents() }
        }
        loadEvents()
    }

    fun loadEvents(
        startDate: LocalDate = _displayedDate.value.minusDays(15),
        endDate: LocalDate = _displayedDate.value.plusDays(15),
    ) {
        val safeStart = if (startDate.isAfter(endDate)) endDate else startDate
        val safeEnd = if (startDate.isAfter(endDate)) startDate else endDate
        viewModelScope.launch {
            when (val result = calendarRepository.refresh(safeStart, safeEnd)) {
                is NetworkResult.Success -> {
                    // events flow will update _events via collection below
                }
                is NetworkResult.Error -> {
                    // Retain current events on error
                }
            }
        }
    }

    internal val uiState: StateFlow<CalendarUiState> = combine(
        authRepository.authState,
        _selectedDate,
        _displayedDate,
        _currentViewMode,
        _events,
    ) { authState, selectedDate, displayedDate, viewMode, eventsList ->
        val header = dateHeader(displayedDate)
        val userInitials = authState.initials()
        val visibleDates = computeVisibleDates(selectedDate, viewMode)

        val activeEvents = eventsList.filter { event ->
            val eventStartDate = event.startTime.toLocalDate()
            val eventEndDate = event.endTime.toLocalDate()
            visibleDates.any { date ->
                !date.isBefore(eventStartDate) && !date.isAfter(eventEndDate)
            }
        }

        val allEventDates = eventsList.flatMap { event ->
            val start = event.startTime.toLocalDate()
            val end = event.endTime.toLocalDate()
            var current = start
            val dates = mutableListOf<LocalDate>()
            while (!current.isAfter(end)) {
                dates.add(current)
                current = current.plusDays(1)
            }
            dates
        }.toSet()

        val datesToPosition = (visibleDates + allEventDates).toSet()

        val positionedMap = datesToPosition.associateWith { date ->
            val dayEvents = eventsList.filter { event ->
                // All-day events live outside the timed grid: including them makes
                // every timed event look like it overlaps and splits into columns.
                if (event.isAllDay) return@filter false
                val start = event.startTime.toLocalDate()
                val end = event.endTime.toLocalDate()
                !date.isBefore(start) && !date.isAfter(end)
            }
            EventLayoutCalculator.calculateLayout(dayEvents)
        }

        CalendarUiState(
            selectedDate = selectedDate,
            currentViewMode = viewMode,
            is24HourFormat = _is24HourFormat.value,
            events = eventsList,
            positionedEventsByDay = positionedMap,
            filteredEvents = activeEvents,
            dateHeader = header,
            initials = userInitials,
            threeDayAnchor = selectedDate,
            availableCalendars = eventsList.map { it.calendarName }.filter { it.isNotBlank() }.distinct(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(
            selectedDate = LocalDate.now(),
            currentViewMode = CalendarViewMode.SCHEDULED,
            is24HourFormat = false,
            events = emptyList(),
            positionedEventsByDay = emptyMap(),
            filteredEvents = emptyList(),
            dateHeader = dateHeader(LocalDate.now()),
            initials = "",
            threeDayAnchor = LocalDate.now(),
        ),
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedDate.value = date
        _threeDayAnchor.value = date
    }

    fun setDisplayedDate(date: LocalDate) {
        _displayedDate.value = date
    }

    fun setViewMode(mode: CalendarViewMode) {
        _currentViewMode.value = mode
        if (mode == CalendarViewMode.DAYS_3) {
            _threeDayAnchor.value = _selectedDate.value
        }
    }

    fun shiftThreeDayWindow(deltaDays: Int) {
        val newAnchor = _threeDayAnchor.value.plusDays(deltaDays.toLong())
        _threeDayAnchor.value = newAnchor
        _selectedDate.value = newAnchor
    }

    fun addEvent(event: CalendarEvent) {
        val resolvedCalendarId = event.calendarId.takeIf { it.isNotBlank() }
            ?: _events.value.firstOrNull { it.calendarName == event.calendarName && it.calendarId.isNotBlank() }?.calendarId
        val request = CreateCalendarEventRequest(
            title = event.title,
            description = event.description.takeIf { it.isNotBlank() },
            location = event.location.takeIf { it.isNotBlank() },
            calendarId = resolvedCalendarId,
            times = CalendarEventTimesDto(
                startsAt = if (!event.isAllDay) event.startTime.atZone(ZoneId.systemDefault()).toInstant().toString() else null,
                endsAt = if (!event.isAllDay) event.endTime.atZone(ZoneId.systemDefault()).toInstant().toString() else null,
                timeZone = ZoneId.systemDefault().id,
                startDate = if (event.isAllDay) event.startTime.toLocalDate().toString() else null,
                endDate = if (event.isAllDay) event.endTime.toLocalDate().toString() else null,
            )
        )
        viewModelScope.launch {
            val result = calendarRepository.createEvent(request)
            if (result is NetworkResult.Error) {
                // Reload to restore server state on failure
                loadEvents()
            }
        }
    }

    fun set24HourFormat(enabled: Boolean) {
        _is24HourFormat.value = enabled
    }

    fun setEvents(events: List<CalendarEvent>) {
        _events.value = events
    }

    fun updateRsvpStatus(eventId: String, responseStatus: String) {
        viewModelScope.launch {
            val request = com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest(
                responseStatus = responseStatus
            )
            val result = calendarRepository.updateEvent(eventId, request)
            if (result is NetworkResult.Error) {
                loadEvents()
            }
        }
    }

    companion object {
        fun computeVisibleDates(selectedDate: LocalDate, mode: CalendarViewMode, threeDayAnchor: LocalDate = selectedDate): List<LocalDate> {
            return when (mode) {
                CalendarViewMode.DAY_1 -> listOf(selectedDate)
                CalendarViewMode.DAYS_3 -> (0L..2L).map { threeDayAnchor.plusDays(it) }
                CalendarViewMode.SCHEDULED -> (0L..13L).map { selectedDate.plusDays(it) }
            }
        }
    }
}

/** Initials of the signed-in user, or empty while no session is active. */
private fun AuthState.initials(): String = when (this) {
    is AuthState.Authenticated -> user.initials()
    else -> ""
}

/**
 * First letters of the user's name ("Ada May" -> "AM"); falls back to the
 * first two characters of the email's local part ("demo" -> "DE").
 */
private fun UserProfile.initials(): String {
    val words = (name?.takeIf { it.isNotBlank() } ?: email.substringBefore('@'))
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
    val raw = if (words.size == 1) {
        words[0].take(2)
    } else {
        words.take(2).mapNotNull { it.firstOrNull() }.joinToString("")
    }
    return raw.uppercase()
}


