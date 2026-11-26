package com.orblabs.zaped.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            authRepository.login(email, pass)
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            authRepository.loginWithGoogle(idToken)
        }
    }

    fun formatUserFriendlyError(rawError: String): String =
        com.orblabs.zaped.feature.auth.formatUserFriendlyError(rawError)
}
