package com.orblabs.zaped.auth.repository

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory implementation of [AuthRepository]: any non-blank credentials
 * succeed, blank ones produce [AuthState.Error]. Sessions are not persisted.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState

    init {
        // No persisted session yet, so the initial check resolves immediately.
        _authState.value = AuthState.Unauthenticated
    }

    override suspend fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        _authState.value = authenticate(email)
    }

    override suspend fun signup(email: String, password: String) {
        _authState.value = AuthState.Loading
        _authState.value = authenticate(email)
    }

    override suspend fun logout() {
        _authState.value = AuthState.Unauthenticated
    }

    private fun authenticate(email: String): AuthState =
        if (email.isBlank()) {
            AuthState.Error("Email must not be blank")
        } else {
            AuthState.Authenticated(
                UserProfile(id = email, email = email),
            )
        }
}
