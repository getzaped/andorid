package com.orblabs.zaped.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles the Get Started flow: signs the user in via [AuthRepository].
 * Navigation to Home is a reaction to the resulting [AuthState.Authenticated]
 * in [com.orblabs.zaped.navigation.ZapedApp].
 */
@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    fun getStarted() {
        viewModelScope.launch {
            authRepository.login(DEMO_EMAIL, DEMO_PASSWORD)
        }
    }

    private companion object {
        // Placeholder credentials until a real sign-in UI exists.
        const val DEMO_EMAIL = "demo@zaped.app"
        const val DEMO_PASSWORD = "password"
    }
}
