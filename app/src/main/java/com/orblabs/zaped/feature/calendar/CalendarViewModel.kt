package com.orblabs.zaped.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.EventCategory
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** What [CalendarScreen] renders: state for header, settings, date selection, view mode, and events. */
internal data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentViewMode: CalendarViewMode = CalendarViewMode.SCHEDULED,
    val is24HourFormat: Boolean = false,
    val events: List<CalendarEvent> = emptyList(),
    val positionedEventsByDay: Map<LocalDate, List<PositionedCalendarEvent>> = emptyMap(),
    val filteredEvents: List<CalendarEvent> = emptyList(),
    val dateHeader: DateHeader = DateHeader("", ""),
    val initials: String = "",
    val threeDayAnchor: LocalDate = LocalDate.now(),
)

/**
 * Manages the calendar tab's state: date selection, view mode ([CalendarViewMode]),
 * 24-hour formatting preferences, and filtered/positioned events.
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayedDate = MutableStateFlow(LocalDate.now())
    val displayedDate: StateFlow<LocalDate> = _displayedDate.asStateFlow()

    private val _currentViewMode = MutableStateFlow(CalendarViewMode.SCHEDULED)
    val currentViewMode: StateFlow<CalendarViewMode> = _currentViewMode.asStateFlow()

    private val _threeDayAnchor = MutableStateFlow(LocalDate.now())
    val threeDayAnchor: StateFlow<LocalDate> = _threeDayAnchor.asStateFlow()

    private val _is24HourFormat = MutableStateFlow(false)
    val is24HourFormat: StateFlow<Boolean> = _is24HourFormat.asStateFlow()



    private val mockEvents = listOf(
        CalendarEvent(
            id = "1",
            title = "Morning Standup",
            startTime = LocalDate.now().atTime(9, 0),
            endTime = LocalDate.now().atTime(10, 0),
            category = EventCategory.WORK,
            location = "Zoom"
        ),
        CalendarEvent(
            id = "2",
            title = "Design Review",
            startTime = LocalDate.now().atTime(10, 0),
            endTime = LocalDate.now().atTime(11, 30),
            category = EventCategory.FOCUS,
            location = "Room 4A"
        ),
        CalendarEvent(
            id = "3",
            title = "Sync with QA",
            startTime = LocalDate.now().atTime(10, 30),
            endTime = LocalDate.now().atTime(11, 30),
            category = EventCategory.MEETING,
        ),
        CalendarEvent(
            id = "4",
            title = "Lunch with Team",
            startTime = LocalDate.now().atTime(13, 0),
            endTime = LocalDate.now().atTime(14, 0),
            category = EventCategory.PERSONAL,
            location = "Cafeteria"
        ),
        CalendarEvent(
            id = "5",
            title = "Project Planning",
            startTime = LocalDate.now().plusDays(1).atTime(14, 0),
            endTime = LocalDate.now().plusDays(1).atTime(16, 0),
            category = EventCategory.WORK,
            location = "Room 2B"
        ),
        CalendarEvent(
            id = "6",
            title = "1:1 with Manager",
            startTime = LocalDate.now().minusDays(1).atTime(15, 0),
            endTime = LocalDate.now().minusDays(1).atTime(16, 0),
            category = EventCategory.HEALTH,
        ),
        CalendarEvent(
            id = "7",
            title = "Evening Strategy Sync",
            startTime = LocalDate.now().atTime(18, 30), // 6:30 PM today
            endTime = LocalDate.now().atTime(19, 30),   // 7:30 PM today
            category = EventCategory.MEETING,
            location = "Main Boardroom"
        ),
        CalendarEvent(
            id = "8",
            title = "Upcoming Team Catchup",
            startTime = LocalDateTime.now().plusHours(1).withMinute(0), // Always 1 hr in the future
            endTime = LocalDateTime.now().plusHours(2).withMinute(0),
            category = EventCategory.WORK,
            location = "Virtual Studio"
        )
    )

    private val _events = MutableStateFlow<List<CalendarEvent>>(mockEvents)
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    internal val uiState: StateFlow<CalendarUiState> = combine(
        authRepository.authState,
        _selectedDate,
        _displayedDate,
        _currentViewMode,
        _events,
    ) { authState, selectedDate, displayedDate, viewMode, eventsList ->
        val header = dateHeader(displayedDate)
        val userInitials = authState.initials()
        val visibleDates = computeVisibleDates(selectedDate, viewMode)

        val activeEvents = eventsList.filter { event ->
            val eventStartDate = event.startTime.toLocalDate()
            val eventEndDate = event.endTime.toLocalDate()
            visibleDates.any { date ->
                !date.isBefore(eventStartDate) && !date.isAfter(eventEndDate)
            }
        }

        val allEventDates = eventsList.flatMap { event ->
            val start = event.startTime.toLocalDate()
            val end = event.endTime.toLocalDate()
            var current = start
            val dates = mutableListOf<LocalDate>()
            while (!current.isAfter(end)) {
                dates.add(current)
                current = current.plusDays(1)
            }
            dates
        }.toSet()

        val positionedMap = allEventDates.associateWith { date ->
            val dayEvents = eventsList.filter { event ->
                val start = event.startTime.toLocalDate()
                val end = event.endTime.toLocalDate()
                !date.isBefore(start) && !date.isAfter(end)
            }
            EventLayoutCalculator.calculateLayout(dayEvents)
        }

        CalendarUiState(
            selectedDate = selectedDate,
            currentViewMode = viewMode,
            is24HourFormat = _is24HourFormat.value,
            events = eventsList,
            positionedEventsByDay = positionedMap,
            filteredEvents = activeEvents,
            dateHeader = header,
            initials = userInitials,
            threeDayAnchor = selectedDate,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(
            selectedDate = LocalDate.now(),
            currentViewMode = CalendarViewMode.SCHEDULED,
            is24HourFormat = false,
            events = emptyList(),
            positionedEventsByDay = emptyMap(),
            filteredEvents = emptyList(),
            dateHeader = dateHeader(LocalDate.now()),
            initials = "",
            threeDayAnchor = LocalDate.now(),
        ),
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedDate.value = date
        _threeDayAnchor.value = date
    }

    fun setDisplayedDate(date: LocalDate) {
        _displayedDate.value = date
    }

    fun setViewMode(mode: CalendarViewMode) {
        _currentViewMode.value = mode
        if (mode == CalendarViewMode.DAYS_3) {
            _threeDayAnchor.value = _selectedDate.value
        }
    }

    fun shiftThreeDayWindow(deltaDays: Int) {
        val newAnchor = _threeDayAnchor.value.plusDays(deltaDays.toLong())
        _threeDayAnchor.value = newAnchor
        _selectedDate.value = newAnchor
    }

    fun set24HourFormat(enabled: Boolean) {
        _is24HourFormat.value = enabled
    }

    fun setEvents(events: List<CalendarEvent>) {
        _events.value = events
    }

    companion object {
        fun computeVisibleDates(selectedDate: LocalDate, mode: CalendarViewMode, threeDayAnchor: LocalDate = selectedDate): List<LocalDate> {
            return when (mode) {
                CalendarViewMode.DAY_1 -> listOf(selectedDate)
                CalendarViewMode.DAYS_3 -> (0L..2L).map { threeDayAnchor.plusDays(it) }
                CalendarViewMode.SCHEDULED -> (0L..13L).map { selectedDate.plusDays(it) }
            }
        }
    }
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
