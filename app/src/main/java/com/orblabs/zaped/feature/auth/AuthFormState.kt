package com.orblabs.zaped.feature.auth

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * What a sign-in or sign-up form shows. Owned by each screen's ViewModel, so an error from
 * one form never shows up on the other (the repository's [AuthState] is app-wide).
 */
data class AuthFormState(
    val isLoading: Boolean = false,
    val error: String? = null,
)

/**
 * Runs an auth call for a form: clears the old error, shows loading, and afterwards picks
 * up the failure (if any) from the repository as a friendly message. Success needs nothing
 * here: navigation reacts to [AuthState.Authenticated].
 */
internal suspend fun MutableStateFlow<AuthFormState>.runAuth(
    authRepository: AuthRepository,
    action: suspend () -> Unit,
) {
    value = AuthFormState(isLoading = true)
    action()
    val error = (authRepository.authState.value as? AuthState.Error)?.message
    value = AuthFormState(isLoading = false, error = error?.let(::formatUserFriendlyError))
}
