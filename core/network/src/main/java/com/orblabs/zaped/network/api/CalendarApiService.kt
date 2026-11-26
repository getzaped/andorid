package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.DeleteCalendarEventResponse
import com.orblabs.zaped.network.model.calendar.RespondCalendarEventRequest
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

interface CalendarApiService {
    suspend fun getEvents(
        from: String,
        to: String,
        fromDay: String,
        toDay: String,
    ): NetworkResult<List<CalendarEventDto>>

    suspend fun createEvent(
        request: CreateCalendarEventRequest,
    ): NetworkResult<CalendarEventDto>

    suspend fun updateEvent(
        id: String,
        request: UpdateCalendarEventRequest,
    ): NetworkResult<CalendarEventDto>

    suspend fun deleteEvent(
        id: String,
    ): NetworkResult<DeleteCalendarEventResponse>

    /** RSVP to an event the user is invited to. */
    suspend fun respondToEvent(
        id: String,
        request: RespondCalendarEventRequest,
    ): NetworkResult<CalendarEventDto>
}

class KtorCalendarApiService(
    private val httpClient: HttpClient,
) : CalendarApiService {

    override suspend fun getEvents(
        from: String,
        to: String,
        fromDay: String,
        toDay: String,
    ): NetworkResult<List<CalendarEventDto>> = safeApiCall {
        httpClient.get(ApiEndpoints.GET_CALENDAR_EVENTS) {
            parameter("from", from)
            parameter("to", to)
            parameter("fromDay", fromDay)
            parameter("toDay", toDay)
        }.body()
    }

    override suspend fun createEvent(
        request: CreateCalendarEventRequest,
    ): NetworkResult<CalendarEventDto> = safeApiCall {
        httpClient.post(ApiEndpoints.POST_CALENDAR_EVENTS) {
            setBody(request)
        }.body()
    }

    override suspend fun updateEvent(
        id: String,
        request: UpdateCalendarEventRequest,
    ): NetworkResult<CalendarEventDto> = safeApiCall {
        httpClient.patch("${ApiEndpoints.PATCH_CALENDAR_EVENTS}/$id") {
            setBody(request)
        }.body()
    }

    override suspend fun deleteEvent(
        id: String,
    ): NetworkResult<DeleteCalendarEventResponse> = safeApiCall {
        httpClient.delete("${ApiEndpoints.DELETE_CALENDAR_EVENTS}/$id").body()
    }

    override suspend fun respondToEvent(
        id: String,
        request: RespondCalendarEventRequest,
    ): NetworkResult<CalendarEventDto> = safeApiCall {
        httpClient.post("${ApiEndpoints.POST_CALENDAR_EVENTS}/$id/respond") {
            setBody(request)
        }.body()
    }
}
