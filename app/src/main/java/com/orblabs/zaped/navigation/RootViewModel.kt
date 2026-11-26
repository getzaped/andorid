package com.orblabs.zaped.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.data.repository.TodoRepository
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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
    calendarConnectionRepository: CalendarConnectionRepository,
    calendarRepository: CalendarRepository,
    todoRepository: TodoRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    /** A Google Calendar OAuth return is waiting for Settings to complete it. */
    val hasCalendarConnectReturn: StateFlow<Boolean> = calendarConnectionRepository.pendingConnectReturn
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        // The repositories are app-wide singletons: drop the last account's data on sign-out
        // so the next sign-in never shows it, even briefly.
        viewModelScope.launch {
            authRepository.authState.collect { state ->
                if (state is AuthState.Unauthenticated) {
                    calendarRepository.clear()
                    todoRepository.clear()
                    calendarConnectionRepository.clear()
                }
            }
        }
    }
}
