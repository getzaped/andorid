package com.orblabs.zaped.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.data.model.CalendarConnectOutcome
import com.orblabs.zaped.data.model.CalendarConnectReturn
import com.orblabs.zaped.data.model.CalendarConnection
import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.storage.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Loading state of the calendar integration list. */
sealed interface IntegrationsState {
    data object Loading : IntegrationsState
    data class Loaded(val connections: List<CalendarConnection>) : IntegrationsState
    data object Failed : IntegrationsState
}

data class SettingsUiState(
    val themeMode: String = "System",
    val integrations: IntegrationsState = IntegrationsState.Loading,
    /** A connect is in flight: fetching the consent URL or completing the OAuth return. */
    val isConnecting: Boolean = false,
)

/** One-off things the screen does outside its state. */
sealed interface SettingsEffect {
    data class OpenUrl(val url: String) : SettingsEffect
    data class ShowMessage(val message: String) : SettingsEffect
}

/**
 * Handles logout and the Google Calendar integration. Navigation back to Welcome is a
 * reaction to the resulting [com.orblabs.zaped.auth.model.AuthState.Unauthenticated] in
 * [com.orblabs.zaped.navigation.ZapedApp].
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val appPreferences: AppPreferences,
    private val connectionRepository: CalendarConnectionRepository,
) : ViewModel() {

    private val integrations = MutableStateFlow<IntegrationsState>(IntegrationsState.Loading)
    private val isConnecting = MutableStateFlow(false)

    private val effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effect: Flow<SettingsEffect> = effects.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        appPreferences.themeModeFlow,
        integrations,
        isConnecting,
    ) { themeMode, integrations, isConnecting ->
        SettingsUiState(
            themeMode = themeMode.ifEmpty { "System" },
            integrations = integrations,
            isConnecting = isConnecting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    init {
        loadConnections()
        viewModelScope.launch {
            connectionRepository.pendingConnectReturn.filterNotNull().collect { finishConnect(it) }
        }
    }

    fun loadConnections() {
        viewModelScope.launch {
            if (integrations.value !is IntegrationsState.Loaded) {
                integrations.value = IntegrationsState.Loading
            }
            refreshConnections()
        }
    }

    /** Starts linking a Google account (also used to reconnect one that lost access). */
    fun connectGoogleCalendar() {
        if (isConnecting.value) return
        viewModelScope.launch {
            isConnecting.value = true
            when (val result = connectionRepository.startConnect()) {
                is NetworkResult.Success -> effects.send(SettingsEffect.OpenUrl(result.data))
                is NetworkResult.Error -> effects.send(
                    SettingsEffect.ShowMessage(result.error.toMessage(CONNECT_FAILED))
                )
            }
            isConnecting.value = false
        }
    }

    fun updateTheme(newTheme: String) {
        viewModelScope.launch {
            appPreferences.setThemeMode(newTheme)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    private suspend fun finishConnect(connectReturn: CalendarConnectReturn) {
        isConnecting.value = true
        val result = connectionRepository.completeConnect(connectReturn)
        isConnecting.value = false
        when (result) {
            is NetworkResult.Error ->
                effects.send(SettingsEffect.ShowMessage(result.error.toMessage(CONNECT_RESULT_FAILED)))
            is NetworkResult.Success -> when (val outcome = result.data) {
                is CalendarConnectOutcome.Connected -> {
                    effects.send(SettingsEffect.ShowMessage(CONNECTED_SYNCING))
                    awaitFirstSync(outcome.connectionId)
                }
                CalendarConnectOutcome.Denied -> {
                    effects.send(SettingsEffect.ShowMessage(CONNECT_DENIED))
                    refreshConnections()
                }
                CalendarConnectOutcome.Failed -> {
                    effects.send(SettingsEffect.ShowMessage(CONNECT_RESULT_FAILED))
                    refreshConnections()
                }
            }
        }
    }

    /**
     * The server queues the first sync after connecting, so calendars and events land a
     * few seconds later. Poll until the connection reports a sync (or an error).
     */
    private suspend fun awaitFirstSync(connectionId: String) {
        repeat(FIRST_SYNC_POLLS) { attempt ->
            val connection = refreshConnections()?.firstOrNull { it.id == connectionId }
            if (connection != null && (connection.lastSyncedAt != null || connection.needsReconnect)) {
                connectionRepository.notifyCalendarsChanged()
                return
            }
            if (attempt < FIRST_SYNC_POLLS - 1) delay(FIRST_SYNC_INTERVAL_MS)
        }
        connectionRepository.notifyCalendarsChanged()
    }

    private suspend fun refreshConnections(): List<CalendarConnection>? =
        when (val result = connectionRepository.refresh()) {
            is NetworkResult.Success -> {
                integrations.value = IntegrationsState.Loaded(result.data)
                result.data
            }
            is NetworkResult.Error -> {
                if (integrations.value is IntegrationsState.Loaded) {
                    effects.send(SettingsEffect.ShowMessage(result.error.toMessage(LOAD_FAILED)))
                } else {
                    integrations.value = IntegrationsState.Failed
                }
                null
            }
        }

    private fun NetworkError.toMessage(fallback: String): String = when (this) {
        NetworkError.NetworkUnavailable -> OFFLINE
        else -> fallback
    }

    private companion object {
        const val FIRST_SYNC_POLLS = 10
        const val FIRST_SYNC_INTERVAL_MS = 3_000L

        const val OFFLINE = "You're offline. Check your connection and try again."
        const val LOAD_FAILED = "Couldn't load your calendars. Try again."
        const val CONNECT_FAILED = "Couldn't start connecting. Try again."
        const val CONNECT_RESULT_FAILED = "Connecting didn't work. Try again."
        const val CONNECT_DENIED =
            "Calendar access wasn't granted. Allow both calendar permissions to connect."
        const val CONNECTED_SYNCING = "Google Calendar connected, syncing…"
    }
}
