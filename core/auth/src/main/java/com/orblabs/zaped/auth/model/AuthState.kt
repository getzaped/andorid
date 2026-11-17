package com.orblabs.zaped.auth.model

/**
 * Authentication state of the app. Other modules should collect
 * [com.orblabs.zaped.auth.repository.AuthRepository.authState] to react to it.
 */
sealed interface AuthState {
    /** Session is being established (initial state, or a login/signup in flight). */
    data object Loading : AuthState

    /** User is signed in. */
    data class Authenticated(val user: UserProfile) : AuthState

    /** No active session. */
    data object Unauthenticated : AuthState

    /** The last auth operation failed. */
    data class Error(val message: String) : AuthState
}
