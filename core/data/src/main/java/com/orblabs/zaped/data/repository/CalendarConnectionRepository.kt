package com.orblabs.zaped.data.repository

import com.orblabs.zaped.data.model.CalendarAccessRole
import com.orblabs.zaped.data.model.CalendarConnectOutcome
import com.orblabs.zaped.data.model.CalendarConnectReturn
import com.orblabs.zaped.data.model.CalendarConnection
import com.orblabs.zaped.data.model.CalendarConnectionStatus
import com.orblabs.zaped.data.model.ConnectedCalendar
import com.orblabs.zaped.network.api.CalendarConnectionApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarConnectCompleteRequest
import com.orblabs.zaped.network.model.calendar.CalendarConnectRequest
import com.orblabs.zaped.network.model.calendar.CalendarConnectionDto
import com.orblabs.zaped.network.model.calendar.ConnectedCalendarDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant

/**
 * Google Calendar account linking.
 *
 * Connecting is a browser round trip: [startConnect] returns Google's consent URL, the
 * server redirects back to `zaped://integrations/google?state&code`, the activity hands
 * that to [onConnectReturn], and whoever observes [pendingConnectReturn] (Settings)
 * finishes it with [completeConnect].
 */
interface CalendarConnectionRepository {
    val connections: Flow<List<CalendarConnection>>

    /** An OAuth return that arrived via deep link and hasn't been completed yet. */
    val pendingConnectReturn: StateFlow<CalendarConnectReturn?>

    /** Emits after a newly linked account finishes its first sync, so event lists can reload. */
    val calendarsChanged: SharedFlow<Unit>

    suspend fun refresh(): NetworkResult<List<CalendarConnection>>
    suspend fun startConnect(): NetworkResult<String>
    fun onConnectReturn(connectReturn: CalendarConnectReturn)

    /** Finishes the OAuth flow for [connectReturn] and clears it from [pendingConnectReturn]. */
    suspend fun completeConnect(connectReturn: CalendarConnectReturn): NetworkResult<CalendarConnectOutcome>
    fun notifyCalendarsChanged()

    /** Forgets cached connections and any pending OAuth return, e.g. on sign-out. */
    fun clear()
}

class CalendarConnectionRepositoryImpl(
    private val api: CalendarConnectionApiService,
) : CalendarConnectionRepository {

    private val _connections = MutableStateFlow<List<CalendarConnection>>(emptyList())
    override val connections: Flow<List<CalendarConnection>> = _connections.asStateFlow()

    private val _pendingConnectReturn = MutableStateFlow<CalendarConnectReturn?>(null)
    override val pendingConnectReturn: StateFlow<CalendarConnectReturn?> = _pendingConnectReturn.asStateFlow()

    private val _calendarsChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val calendarsChanged: SharedFlow<Unit> = _calendarsChanged.asSharedFlow()

    override suspend fun refresh(): NetworkResult<List<CalendarConnection>> =
        when (val result = api.getConnections()) {
            is NetworkResult.Success -> {
                val mapped = result.data.map { it.toDomain() }
                _connections.value = mapped
                NetworkResult.Success(mapped)
            }
            is NetworkResult.Error -> result
        }

    override suspend fun startConnect(): NetworkResult<String> =
        when (val result = api.connect(CalendarConnectRequest(client = CLIENT_APP))) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.url)
            is NetworkResult.Error -> result
        }

    override fun onConnectReturn(connectReturn: CalendarConnectReturn) {
        _pendingConnectReturn.value = connectReturn
    }

    override suspend fun completeConnect(
        connectReturn: CalendarConnectReturn,
    ): NetworkResult<CalendarConnectOutcome> {
        // Clear first: the OAuth state is single-use, so a retry would only ever fail.
        _pendingConnectReturn.compareAndSet(connectReturn, null)
        val request = CalendarConnectCompleteRequest(
            state = connectReturn.state,
            code = connectReturn.code,
            error = connectReturn.error,
        )
        return when (val result = api.completeConnect(request)) {
            is NetworkResult.Success -> {
                val connectionId = result.data.connectionId
                val outcome = when {
                    result.data.result == RESULT_CONNECTED && connectionId != null ->
                        CalendarConnectOutcome.Connected(connectionId)
                    result.data.result == RESULT_DENIED -> CalendarConnectOutcome.Denied
                    else -> CalendarConnectOutcome.Failed
                }
                NetworkResult.Success(outcome)
            }
            is NetworkResult.Error -> result
        }
    }

    override fun clear() {
        _connections.value = emptyList()
        _pendingConnectReturn.value = null
    }

    override fun notifyCalendarsChanged() {
        _calendarsChanged.tryEmit(Unit)
    }

    private fun CalendarConnectionDto.toDomain() = CalendarConnection(
        id = id,
        email = email,
        status = if (status == CalendarConnectionStatus.ERROR.name) {
            CalendarConnectionStatus.ERROR
        } else {
            CalendarConnectionStatus.ACTIVE
        },
        lastError = lastError,
        lastSyncedAt = lastSyncedAt?.let { runCatching { Instant.parse(it) }.getOrNull() },
        calendars = calendars.map { it.toDomain() },
    )

    private fun ConnectedCalendarDto.toDomain() = ConnectedCalendar(
        id = id,
        name = name,
        colorHex = color,
        accessRole = CalendarAccessRole.entries.firstOrNull { it.name == accessRole }
            ?: CalendarAccessRole.READER,
        isPrimary = isPrimary,
        isVisible = isVisible,
        isDefault = isDefault,
    )

    private companion object {
        const val CLIENT_APP = "APP"
        const val RESULT_CONNECTED = "CONNECTED"
        const val RESULT_DENIED = "DENIED"
    }
}
