package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventDto
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface CalendarApiService {
    suspend fun getEvents(
        from: String,
        to: String,
        fromDay: String,
        toDay: String,
    ): NetworkResult<List<CalendarEventDto>>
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
}
