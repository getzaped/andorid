@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.orblabs.zaped.network.model.calendar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One calendar inside a [CalendarConnectionDto] (`GET /v1/calendar/connections`). */
@Serializable
data class ConnectedCalendarDto(
    @SerialName("id") val id: String,
    @SerialName("connectionId") val connectionId: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("color") val color: String = "",
    @SerialName("accessRole") val accessRole: String = "",
    @SerialName("isPrimary") val isPrimary: Boolean = false,
    @SerialName("isVisible") val isVisible: Boolean = true,
    @SerialName("isDefault") val isDefault: Boolean = false,
)

/** A linked Google account (`GET /v1/calendar/connections`). */
@Serializable
data class CalendarConnectionDto(
    @SerialName("id") val id: String,
    @SerialName("email") val email: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("lastError") val lastError: String? = null,
    @SerialName("lastSyncedAt") val lastSyncedAt: String? = null,
    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("calendars") val calendars: List<ConnectedCalendarDto> = emptyList(),
)

/**
 * Body of `POST /v1/calendar/connections`. [client] has no default on purpose: the
 * client JSON config sets `encodeDefaults = false`, and the server falls back to `WEB`
 * when the field is missing, which would send the OAuth result to the web app.
 */
@Serializable
data class CalendarConnectRequest(
    @SerialName("client") val client: String,
)

@Serializable
data class CalendarConnectResponse(
    @SerialName("url") val url: String,
)

/** Body of `POST /v1/calendar/connections/complete`. */
@Serializable
data class CalendarConnectCompleteRequest(
    @SerialName("state") val state: String,
    @SerialName("code") val code: String? = null,
    @SerialName("error") val error: String? = null,
)

/** `result` is `CONNECTED`, `DENIED` or `FAILED`; [connectionId] is set when connected. */
@Serializable
data class CalendarConnectOutcomeDto(
    @SerialName("result") val result: String,
    @SerialName("connectionId") val connectionId: String? = null,
)
