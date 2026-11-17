package com.orblabs.zaped.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles logout. Navigation back to Welcome is a reaction to the resulting
 * [com.orblabs.zaped.auth.model.AuthState.Unauthenticated] in
 * [com.orblabs.zaped.navigation.ZapedApp].
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
