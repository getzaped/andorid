package com.orblabs.zaped.data.model

import java.time.Instant

/** A linked Google account and the calendars it brings in. */
data class CalendarConnection(
    val id: String,
    val email: String,
    val status: CalendarConnectionStatus,
    val lastError: String?,
    val lastSyncedAt: Instant?,
    val calendars: List<ConnectedCalendar>,
) {
    val needsReconnect: Boolean get() = status == CalendarConnectionStatus.ERROR

    /** Calendars worth listing: free/busy-only calendars carry no event details. */
    val listedCalendars: List<ConnectedCalendar>
        get() = calendars.filter { it.accessRole != CalendarAccessRole.FREE_BUSY }
}

data class ConnectedCalendar(
    val id: String,
    val name: String,
    val colorHex: String,
    val accessRole: CalendarAccessRole,
    val isPrimary: Boolean,
    val isVisible: Boolean,
    val isDefault: Boolean,
) {
    val isWritable: Boolean
        get() = accessRole == CalendarAccessRole.OWNER || accessRole == CalendarAccessRole.WRITER
}

enum class CalendarConnectionStatus { ACTIVE, ERROR }

enum class CalendarAccessRole { OWNER, WRITER, READER, FREE_BUSY }

/** Result of finishing the Google OAuth flow. */
sealed interface CalendarConnectOutcome {
    data class Connected(val connectionId: String) : CalendarConnectOutcome
    /** The user declined, or didn't grant both calendar permissions. */
    data object Denied : CalendarConnectOutcome
    data object Failed : CalendarConnectOutcome
}

/** Query params the server appends to `zaped://integrations/google` after Google's consent screen. */
data class CalendarConnectReturn(
    val state: String,
    val code: String?,
    val error: String?,
)
