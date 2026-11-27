package com.orblabs.zaped.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.data.model.CalendarConnection
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.ConnectedCalendar
import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
    /** Calendars new events can be written to, default first. */
    val availableCalendars: List<CalendarChoice> = emptyList(),
    /** Events are being fetched for the current window. */
    val isLoading: Boolean = false,
    /** A pull-to-refresh is in progress. */
    val isRefreshing: Boolean = false,
    val hasConnectedCalendars: Boolean = false,
)

/** A calendar the user can create events in. */
data class CalendarChoice(
    val id: String?,
    val name: String,
    val colorHex: String?,
)

/** Prefix of the id of an event that is saved locally but not yet confirmed by the server. */
const val PENDING_EVENT_ID_PREFIX = "pending_"

private data class Selection(
    val selectedDate: LocalDate,
    val displayedDate: LocalDate,
    val viewMode: CalendarViewMode,
    val threeDayAnchor: LocalDate,
)

/**
 * Manages the calendar tab's state: date selection, view mode ([CalendarViewMode]),
 * 24-hour formatting preferences, and filtered/positioned events.
 *
 * Events are fetched for a window of [WINDOW_DAYS] either side of the date on screen; the
 * window moves as the user scrolls near its edge, so any date can be browsed.
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val calendarRepository: CalendarRepository,
    private val calendarConnectionRepository: CalendarConnectionRepository,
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

    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    /** Events just created, shown until the server confirms them so saving feels instant. */
    private val pendingEvents = MutableStateFlow<List<CalendarEvent>>(emptyList())

    /**
     * Edits and deletes applied locally until the server answers (a null value hides the
     * event), so both feel instant and roll back cleanly on failure.
     */
    private val optimisticChanges = MutableStateFlow<Map<String, CalendarEvent?>>(emptyMap())

    private val allEvents: Flow<List<CalendarEvent>> = combine(
        _events,
        pendingEvents,
        optimisticChanges,
    ) { events, pending, changes ->
        val shown = if (changes.isEmpty()) {
            events
        } else {
            events.mapNotNull { event -> if (changes.containsKey(event.id)) changes[event.id] else event }
        }
        if (pending.isEmpty()) shown else shown + pending
    }

    private val isLoading = MutableStateFlow(false)
    private val isRefreshing = MutableStateFlow(false)
    private val connections = MutableStateFlow<List<CalendarConnection>>(emptyList())

    private val messages = Channel<String>(Channel.BUFFERED)

    /** Short, user-facing messages (failed saves, offline) for a snackbar. */
    val message: Flow<String> = messages.receiveAsFlow()

    private var loadJob: Job? = null

    /** The window last requested; null after a failure, so the next scroll retries. */
    private var requestedWindow: ClosedRange<LocalDate>? = null

    /** Positions only depend on the events, so they aren't recomputed while scrolling. */
    private val positionedEventsByDay: StateFlow<Map<LocalDate, List<PositionedCalendarEvent>>> = allEvents
        .map { layoutByDay(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val selection: Flow<Selection> = combine(
        _selectedDate,
        _displayedDate,
        _currentViewMode,
        _threeDayAnchor,
    ) { selected, displayed, mode, anchor -> Selection(selected, displayed, mode, anchor) }

    private val writableCalendars: Flow<List<ConnectedCalendar>> = connections.map { list ->
        list.filterNot { it.needsReconnect }
            .flatMap { it.calendars }
            .filter { it.isWritable }
            .sortedWith(compareByDescending<ConnectedCalendar> { it.isDefault }.thenByDescending { it.isPrimary })
    }

    private class MiscState(val loading: Boolean, val refreshing: Boolean, val is24Hour: Boolean, val hasConnections: Boolean)

    internal val uiState: StateFlow<CalendarUiState> = combine(
        authRepository.authState,
        selection,
        combine(allEvents, positionedEventsByDay) { events, positioned -> events to positioned },
        writableCalendars,
        combine(isLoading, isRefreshing, _is24HourFormat, connections) { loading, refreshing, is24Hour, conns ->
            MiscState(loading, refreshing, is24Hour, conns.isNotEmpty())
        },
    ) { authState, selection, (eventsList, positioned), writable, misc ->
        val visibleDates = computeVisibleDates(
            selection.selectedDate,
            selection.viewMode,
            selection.threeDayAnchor,
        )
        val activeEvents = eventsList.filter { event ->
            val eventStartDate = event.startTime.toLocalDate()
            val eventEndDate = event.endTime.toLocalDate()
            visibleDates.any { date -> !date.isBefore(eventStartDate) && !date.isAfter(eventEndDate) }
        }
        CalendarUiState(
            selectedDate = selection.selectedDate,
            currentViewMode = selection.viewMode,
            is24HourFormat = misc.is24Hour,
            events = eventsList,
            positionedEventsByDay = positioned,
            filteredEvents = activeEvents,
            dateHeader = dateHeader(selection.displayedDate),
            initials = authState.initials(),
            threeDayAnchor = selection.threeDayAnchor,
            availableCalendars = writable
                .map { CalendarChoice(id = it.id, name = it.name, colorHex = it.colorHex) }
                .distinctBy { it.id }
                .ifEmpty {
                    eventsList.filter { it.calendarName.isNotBlank() }
                        .distinctBy { it.calendarName }
                        .map { CalendarChoice(id = it.calendarId.ifBlank { null }, name = it.calendarName, colorHex = it.colorHex) }
                },
            isLoading = misc.loading,
            isRefreshing = misc.refreshing,
            hasConnectedCalendars = misc.hasConnections,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(dateHeader = dateHeader(LocalDate.now())),
    )

    init {
        viewModelScope.launch {
            calendarRepository.events.collect { _events.value = it }
        }
        viewModelScope.launch {
            calendarConnectionRepository.connections.collect { connections.value = it }
        }
        viewModelScope.launch {
            calendarConnectionRepository.calendarsChanged.collect {
                calendarConnectionRepository.refresh()
                reloadCurrentWindow()
            }
        }
        viewModelScope.launch { calendarConnectionRepository.refresh() }
        reloadCurrentWindow()
    }

    /** Pull-to-refresh: refetches what is on screen plus the connected calendars. */
    fun refresh() {
        isRefreshing.value = true
        viewModelScope.launch { calendarConnectionRepository.refresh() }
        reloadCurrentWindow()
        val job = loadJob
        if (job == null) isRefreshing.value = false else job.invokeOnCompletion { isRefreshing.value = false }
    }

    private fun reloadCurrentWindow() {
        if (_currentViewMode.value == CalendarViewMode.SCHEDULED) {
            loadSchedule(force = true)
        } else {
            loadEvents()
        }
    }

    /**
     * The schedule lists [SCHEDULE_DAYS] days from today in one request (the API's maximum
     * range), so there is nothing to page in while scrolling.
     */
    private fun loadSchedule(force: Boolean = false) {
        val today = LocalDate.now()
        // The repository treats the end date as exclusive.
        val window = today..today.plusDays(SCHEDULE_DAYS)
        if (!force && requestedWindow == window) return
        loadEvents(window.start, window.endInclusive)
    }

    fun loadEvents(
        startDate: LocalDate = _displayedDate.value.minusDays(WINDOW_DAYS),
        endDate: LocalDate = _displayedDate.value.plusDays(WINDOW_DAYS),
    ) {
        val safeStart = if (startDate.isAfter(endDate)) endDate else startDate
        val safeEnd = if (startDate.isAfter(endDate)) startDate else endDate
        loadJob?.cancel()
        requestedWindow = safeStart..safeEnd
        loadJob = viewModelScope.launch {
            isLoading.value = true
            try {
                val result = calendarRepository.refresh(safeStart, safeEnd)
                if (result is NetworkResult.Error) {
                    requestedWindow = null
                    messages.send(result.error.toMessage("Couldn't load events."))
                }
            } finally {
                isLoading.value = false
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedDate.value = date
        _threeDayAnchor.value = date
        // The schedule's window is fixed; it just scrolls to the date.
        if (_currentViewMode.value != CalendarViewMode.SCHEDULED) ensureLoaded(date)
    }

    /** The schedule's first visible day changed: only the top bar follows it. */
    fun setScheduleVisibleDate(date: LocalDate) {
        _displayedDate.value = date
    }

    fun setDisplayedDate(date: LocalDate) {
        _displayedDate.value = date
        ensureLoaded(date)
    }

    fun setViewMode(mode: CalendarViewMode) {
        _currentViewMode.value = mode
        when (mode) {
            CalendarViewMode.DAYS_3, CalendarViewMode.DAYS_7 -> _threeDayAnchor.value = _selectedDate.value
            CalendarViewMode.SCHEDULED -> {
                // The schedule always starts at today.
                _displayedDate.value = LocalDate.now()
                loadSchedule()
            }
            CalendarViewMode.DAY_1 -> Unit
        }
    }

    fun shiftThreeDayWindow(deltaDays: Int) {
        val newAnchor = _threeDayAnchor.value.plusDays(deltaDays.toLong())
        _threeDayAnchor.value = newAnchor
        _selectedDate.value = newAnchor
    }

    fun addEvent(event: CalendarEvent) {
        val resolvedCalendarId = event.calendarId.takeIf { it.isNotBlank() }
            ?: connections.value.flatMap { it.calendars }
                .firstOrNull { it.isWritable && it.name == event.calendarName }?.id
            ?: _events.value.firstOrNull { it.calendarName == event.calendarName && it.calendarId.isNotBlank() }?.calendarId
        val request = CreateCalendarEventRequest(
            title = event.title,
            description = event.description.takeIf { it.isNotBlank() },
            location = event.location.takeIf { it.isNotBlank() },
            calendarId = resolvedCalendarId,
            times = timesFor(event),
        )
        val pending = event.copy(
            id = "$PENDING_EVENT_ID_PREFIX${System.nanoTime()}",
            calendarId = resolvedCalendarId.orEmpty(),
        )
        pendingEvents.value = pendingEvents.value + pending
        viewModelScope.launch {
            val result = calendarRepository.createEvent(request)
            // On success the repository already holds the real event.
            pendingEvents.value = pendingEvents.value.filterNot { it.id == pending.id }
            if (result is NetworkResult.Error) {
                messages.send(result.error.toMessage("Couldn't create the event. Try again."))
            }
        }
    }

    /** Saves [edited] over the event with [eventId]; shown immediately, reverted on failure. */
    fun updateEvent(eventId: String, edited: CalendarEvent) {
        val request = UpdateCalendarEventRequest(
            title = edited.title,
            // Empty strings clear the field on the server; nulls would leave it unchanged.
            description = edited.description,
            location = edited.location,
            times = timesFor(edited),
        )
        val existing = _events.value.firstOrNull { it.id == eventId }
        val preview = (existing ?: edited).copy(
            title = edited.title,
            description = edited.description,
            location = edited.location,
            isAllDay = edited.isAllDay,
            startTime = edited.startTime,
            endTime = edited.endTime,
        )
        optimisticChanges.value = optimisticChanges.value + (eventId to preview)
        viewModelScope.launch {
            val result = calendarRepository.updateEvent(eventId, request)
            optimisticChanges.value = optimisticChanges.value - eventId
            if (result is NetworkResult.Error) {
                messages.send(result.error.toMessage("Couldn't save your changes. Try again."))
            }
        }
    }

    /** Removes the event straight away; it comes back with a message if the server refuses. */
    fun deleteEvent(eventId: String) {
        optimisticChanges.value = optimisticChanges.value + (eventId to null)
        viewModelScope.launch {
            val result = calendarRepository.deleteEvent(eventId)
            optimisticChanges.value = optimisticChanges.value - eventId
            if (result is NetworkResult.Error) {
                messages.send(result.error.toMessage("Couldn't delete the event. Try again."))
            } else {
                messages.send("Event deleted")
            }
        }
    }

    private fun timesFor(event: CalendarEvent): CalendarEventTimesDto {
        if (event.isAllDay) {
            val startDay = event.startTime.toLocalDate()
            // All-day ranges are end-exclusive: a one-day event ends the next day.
            val endDay = event.endTime.toLocalDate().let { if (it.isAfter(startDay)) it else startDay.plusDays(1) }
            return CalendarEventTimesDto(startDate = startDay.toString(), endDate = endDay.toString())
        }
        val zone = ZoneId.systemDefault()
        return CalendarEventTimesDto(
            startsAt = event.startTime.atZone(zone).toInstant().toString(),
            endsAt = event.endTime.atZone(zone).toInstant().toString(),
            timeZone = zone.id,
        )
    }

    fun set24HourFormat(enabled: Boolean) {
        _is24HourFormat.value = enabled
    }

    fun setEvents(events: List<CalendarEvent>) {
        _events.value = events
    }

    /** [response] is `ACCEPTED`, `TENTATIVE` or `DECLINED`. */
    fun updateRsvpStatus(eventId: String, response: String) {
        viewModelScope.launch {
            val result = calendarRepository.respondToEvent(eventId, response)
            if (result is NetworkResult.Error) {
                messages.send(result.error.toMessage("Couldn't update your response. Try again."))
            }
        }
    }

    /** Moves the fetch window once [date] gets within [WINDOW_MARGIN_DAYS] of its edge. */
    private fun ensureLoaded(date: LocalDate) {
        val window = requestedWindow
        val inside = window != null &&
            !date.isBefore(window.start.plusDays(WINDOW_MARGIN_DAYS)) &&
            !date.isAfter(window.endInclusive.minusDays(WINDOW_MARGIN_DAYS))
        if (!inside) loadEvents(date.minusDays(WINDOW_DAYS), date.plusDays(WINDOW_DAYS))
    }

    private fun NetworkError.toMessage(fallback: String): String = when (this) {
        NetworkError.NetworkUnavailable -> "You're offline. Check your connection."
        is NetworkError.HttpError -> serverMessage() ?: fallback
        else -> fallback
    }

    /** oRPC 4xx errors carry a readable `message`, e.g. "This calendar is read-only". */
    private fun NetworkError.HttpError.serverMessage(): String? {
        if (statusCode !in 400..499) return null
        return Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(message)?.groupValues?.get(1)
            ?.takeIf { it.length < 120 }
    }

    companion object {
        /** Days fetched either side of the date on screen; the API allows 62 in total. */
        private const val WINDOW_DAYS = 30L

        /** Days the schedule covers, starting today; the API allows 62 per request. */
        const val SCHEDULE_DAYS = 62L
        private const val WINDOW_MARGIN_DAYS = 7L

        fun computeVisibleDates(selectedDate: LocalDate, mode: CalendarViewMode, threeDayAnchor: LocalDate = selectedDate): List<LocalDate> {
            return when (mode) {
                CalendarViewMode.DAY_1 -> listOf(selectedDate)
                CalendarViewMode.DAYS_3 -> (0L..2L).map { threeDayAnchor.plusDays(it) }
                CalendarViewMode.DAYS_7 -> (0L..6L).map { threeDayAnchor.plusDays(it) }
                CalendarViewMode.SCHEDULED -> (0L..13L).map { selectedDate.plusDays(it) }
            }
        }

        /**
         * Timed events per day they cover, laid out into overlap columns. All-day events live
         * outside the timed grid: including them makes every timed event look like it overlaps.
         */
        private fun layoutByDay(events: List<CalendarEvent>): Map<LocalDate, List<PositionedCalendarEvent>> {
            val byDay = HashMap<LocalDate, MutableList<CalendarEvent>>()
            for (event in events) {
                if (event.isAllDay || !event.endTime.isAfter(event.startTime)) continue
                var day = event.startTime.toLocalDate()
                // An event ending exactly at midnight doesn't spill into the next day.
                val lastDay = event.endTime.minusNanos(1).toLocalDate()
                while (!day.isAfter(lastDay)) {
                    byDay.getOrPut(day) { mutableListOf() }.add(event)
                    day = day.plusDays(1)
                }
            }
            return byDay.mapValues { (_, dayEvents) -> EventLayoutCalculator.calculateLayout(dayEvents) }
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
