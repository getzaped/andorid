package com.orblabs.zaped.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** What [CalendarScreen] renders: the date header and the profile-chip initials. */
internal data class CalendarUiState(
    val dateHeader: DateHeader,
    val initials: String,
)

/**
 * Holds the calendar tab's header state: today's [DateHeader] strings and the
 * signed-in user's initials for the profile chip. Agenda and event state
 * lands here as the screen grows.
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    internal val uiState: StateFlow<CalendarUiState> = authRepository.authState
        .map { auth ->
            CalendarUiState(
                dateHeader = dateHeader(LocalDate.now()),
                initials = auth.initials(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            // Chip renders empty until the session resolves.
            initialValue = CalendarUiState(
                dateHeader = dateHeader(LocalDate.now()),
                initials = "",
            ),
        )
}

/** Initials of the signed-in user, or empty while no session is active. */
private fun AuthState.initials(): String = when (this) {
    is AuthState.Authenticated -> user.initials()
    else -> ""
}

/**
 * First letters of the user's name ("Ada May" -> "AM"); falls back to the
 * first two characters of the email's local part ("demo" -> "DE").
 */
private fun UserProfile.initials(): String {
    val words = (name?.takeIf { it.isNotBlank() } ?: email.substringBefore('@'))
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
    val raw = if (words.size == 1) {
        words[0].take(2)
    } else {
        words.take(2).mapNotNull { it.firstOrNull() }.joinToString("")
    }
    return raw.uppercase()
}
