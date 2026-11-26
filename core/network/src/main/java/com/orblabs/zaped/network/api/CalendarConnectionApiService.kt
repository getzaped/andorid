package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarConnectCompleteRequest
import com.orblabs.zaped.network.model.calendar.CalendarConnectOutcomeDto
import com.orblabs.zaped.network.model.calendar.CalendarConnectRequest
import com.orblabs.zaped.network.model.calendar.CalendarConnectResponse
import com.orblabs.zaped.network.model.calendar.CalendarConnectionDto
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** Google Calendar account linking (`/v1/calendar/connections`). */
interface CalendarConnectionApiService {
    /** Google accounts linked to the signed-in user, each with its calendars. */
    suspend fun getConnections(): NetworkResult<List<CalendarConnectionDto>>

    /** Starts the Google OAuth flow; returns the consent URL to open in the browser. */
    suspend fun connect(request: CalendarConnectRequest): NetworkResult<CalendarConnectResponse>

    /** Finishes the OAuth flow with the `state`/`code`/`error` the server redirected back to the app. */
    suspend fun completeConnect(
        request: CalendarConnectCompleteRequest,
    ): NetworkResult<CalendarConnectOutcomeDto>
}

class KtorCalendarConnectionApiService(
    private val httpClient: HttpClient,
) : CalendarConnectionApiService {

    override suspend fun getConnections(): NetworkResult<List<CalendarConnectionDto>> = safeApiCall {
        httpClient.get(ApiEndpoints.CALENDAR_CONNECTIONS).body()
    }

    override suspend fun connect(
        request: CalendarConnectRequest,
    ): NetworkResult<CalendarConnectResponse> = safeApiCall {
        httpClient.post(ApiEndpoints.CALENDAR_CONNECTIONS) {
            setBody(request)
        }.body()
    }

    override suspend fun completeConnect(
        request: CalendarConnectCompleteRequest,
    ): NetworkResult<CalendarConnectOutcomeDto> = safeApiCall {
        httpClient.post(ApiEndpoints.CALENDAR_CONNECTIONS_COMPLETE) {
            setBody(request)
        }.body()
    }
}
