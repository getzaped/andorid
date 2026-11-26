package com.orblabs.zaped.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthFormState())

    /** This form's own loading/error state; the app-wide auth state is shared by both forms. */
    val uiState: StateFlow<AuthFormState> = _uiState.asStateFlow()

    /** Called when the user edits a field: the old error no longer applies. */
    fun clearError() {
        if (_uiState.value.error != null) _uiState.value = _uiState.value.copy(error = null)
    }

    fun signup(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _uiState.runAuth(authRepository) { authRepository.signup(name, email, pass) }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.runAuth(authRepository) { authRepository.loginWithGoogle(idToken) }
        }
    }

    fun formatUserFriendlyError(rawError: String): String =
        com.orblabs.zaped.feature.auth.formatUserFriendlyError(rawError)
}
