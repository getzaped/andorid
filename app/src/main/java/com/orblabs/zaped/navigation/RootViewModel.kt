package com.orblabs.zaped.navigation

import androidx.lifecycle.ViewModel
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * App-root ViewModel. Exposes the authentication state that drives the start
 * destination. Auth mutations live in the per-flow ViewModels
 * ([com.orblabs.zaped.feature.onboarding.WelcomeViewModel],
 * [com.orblabs.zaped.feature.calendar.HomeViewModel]); navigation is a pure
 * reaction to this state in [ZapedApp].
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState
}
