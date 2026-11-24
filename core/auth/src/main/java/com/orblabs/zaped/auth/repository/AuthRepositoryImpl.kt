package com.orblabs.zaped.auth.repository

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.network.api.AuthApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.auth.LoginRequest
import com.orblabs.zaped.network.model.auth.SocialLoginRequest
import com.orblabs.zaped.network.model.auth.IdToken
import com.orblabs.zaped.network.model.auth.SignupRequest
import com.orblabs.zaped.storage.secure.SecureStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

import com.orblabs.zaped.storage.preferences.AppPreferences
import com.orblabs.zaped.storage.db.ZapedDatabase

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Implementation of [AuthRepository] backed by [AuthApiService] and [SecureStorage].
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val secureStorage: SecureStorage,
    private val appPreferences: AppPreferences,
    private val zapedDatabase: ZapedDatabase,
) : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState

    init {
        checkInitialSession()
    }

    private fun checkInitialSession() {
        val token = secureStorage.getAuthToken()
        if (!token.isNullOrBlank()) {
            _authState.value = AuthState.Authenticated(
                UserProfile(id = "user", email = "session@active", name = "Session User")
            )
            CoroutineScope(Dispatchers.IO).launch {
                fetchSession()
            }
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    override suspend fun login(email: String, password: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Email must not be blank")
            return
        }

        _authState.value = AuthState.Loading
        when (val result = authApiService.login(LoginRequest(email = email, password = password))) {
            is NetworkResult.Success -> {
                val token = result.data.token
                if (token.isNotBlank()) {
                    secureStorage.saveAuthToken(token)
                }
                val user = result.data.user
                if (user != null) {
                    _authState.value = AuthState.Authenticated(
                        UserProfile(
                            id = user.id,
                            email = user.email,
                            name = user.name
                        )
                    )
                } else {
                    _authState.value = AuthState.Error("User session not found")
                }
            }
            is NetworkResult.Error -> {
                _authState.value = AuthState.Error(result.error.message ?: "Authentication failed")
            }
        }
    }

    override suspend fun signup(name: String, email: String, password: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Email must not be blank")
            return
        }
        if (name.isBlank()) {
            _authState.value = AuthState.Error("Name must not be blank")
            return
        }

        _authState.value = AuthState.Loading
        when (val result = authApiService.signup(SignupRequest(name = name, email = email, password = password))) {
            is NetworkResult.Success -> {
                val token = result.data.token
                if (token.isNotBlank()) {
                    secureStorage.saveAuthToken(token)
                }
                val user = result.data.user
                if (user != null) {
                    _authState.value = AuthState.Authenticated(
                        UserProfile(
                            id = user.id,
                            email = user.email,
                            name = user.name
                        )
                    )
                } else {
                    _authState.value = AuthState.Error("User session not found")
                }
            }
            is NetworkResult.Error -> {
                _authState.value = AuthState.Error(result.error.message ?: "Signup failed")
            }
        }
    }

    override suspend fun loginWithGoogle(idToken: String) {
        _authState.value = AuthState.Loading
        val request = SocialLoginRequest(provider = "google", idToken = IdToken(token = idToken))
        when (val result = authApiService.loginWithGoogle(request)) {
            is NetworkResult.Success -> {
                val token = result.data.token
                if (token.isNotBlank()) {
                    secureStorage.saveAuthToken(token)
                }
                val user = result.data.user
                if (user != null) {
                    _authState.value = AuthState.Authenticated(
                        UserProfile(
                            id = user.id,
                            email = user.email,
                            name = user.name
                        )
                    )
                } else {
                    _authState.value = AuthState.Error("User details missing in social login response")
                }
            }
            is NetworkResult.Error -> {
                _authState.value = AuthState.Error(result.error.message ?: "Google login failed")
            }
        }
    }

    private suspend fun fetchSession() {
        when (val result = authApiService.getSession()) {
            is NetworkResult.Success -> {
                val session = result.data
                if (session != null) {
                    _authState.value = AuthState.Authenticated(
                        UserProfile(
                            id = session.user.id,
                            email = session.user.email,
                            name = session.user.name
                        )
                    )
                } else {
                    _authState.value = AuthState.Unauthenticated
                    secureStorage.clearTokens()
                }
            }
            is NetworkResult.Error -> {
                if (result.error is NetworkError.Unauthorized || (result.error as? NetworkError.HttpError)?.statusCode == 401) {
                    _authState.value = AuthState.Unauthenticated
                    secureStorage.clearTokens()
                }
            }
        }
    }

    override suspend fun logout() {
        authApiService.logout()
        withContext(Dispatchers.IO) {
            secureStorage.clearAll()
            appPreferences.clearAll()
            zapedDatabase.clearAllTables()
        }
        _authState.value = AuthState.Unauthenticated
    }
}
