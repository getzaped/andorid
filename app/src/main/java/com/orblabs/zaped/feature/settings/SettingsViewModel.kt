package com.orblabs.zaped.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.storage.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userEmail: String? = null,
    val themeMode: String = "System"
)

/**
 * Handles logout. Navigation back to Welcome is a reaction to the resulting
 * [com.orblabs.zaped.auth.model.AuthState.Unauthenticated] in
 * [com.orblabs.zaped.navigation.ZapedApp].
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val appPreferences: AppPreferences,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = kotlinx.coroutines.flow.combine(
        authRepository.authState,
        appPreferences.themeModeFlow
    ) { authState, themeMode ->
        SettingsUiState(
            userEmail = (authState as? AuthState.Authenticated)?.user?.email,
            themeMode = themeMode.ifEmpty { "System" }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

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
}
