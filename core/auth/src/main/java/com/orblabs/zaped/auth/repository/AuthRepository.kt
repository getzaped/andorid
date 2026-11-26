package com.orblabs.zaped.auth.repository

import com.orblabs.zaped.auth.model.AuthState
import kotlinx.coroutines.flow.StateFlow

/**
 * Single source of truth for the app's authentication status.
 *
 * The current implementation is an in-memory fake: operations only change
 * [authState] and nothing is persisted. Swap the implementation for a real
 * backend later without changing this interface.
 */
interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun login(email: String, password: String)

    suspend fun signup(name: String, email: String, password: String)

    suspend fun loginWithGoogle(idToken: String)

    suspend fun logout()
}
