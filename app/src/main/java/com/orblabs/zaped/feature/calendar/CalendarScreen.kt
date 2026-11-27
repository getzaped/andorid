package com.orblabs.zaped.feature.calendar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.components.ZapedTopBar
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.components.AddEventBottomSheet
import com.orblabs.zaped.feature.calendar.components.AgendaView
import com.orblabs.zaped.feature.calendar.components.CalendarViewMenu
import com.orblabs.zaped.feature.calendar.components.CalendarViewMenuTrigger
import com.orblabs.zaped.feature.calendar.components.ContinuousTimeGrid
import com.orblabs.zaped.feature.calendar.components.DRAFT_EVENT_ID_PREFIX
import com.orblabs.zaped.feature.calendar.components.EventDetailsDialog
import com.orblabs.zaped.feature.calendar.components.GridAgendaTransition
import com.orblabs.zaped.feature.calendar.components.MonthCalendarView
import com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun CalendarScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.message.collect { snackbarHostState.showSnackbar(it) }
    }
    CalendarContent(
        uiState = uiState,
        onDateSelected = viewModel::selectDate,
        onVisibleDateChanged = viewModel::setDisplayedDate,
        onViewModeSelected = viewModel::setViewMode,
        onOpenSettings = onOpenSettings,
        onRsvp = viewModel::updateRsvpStatus,
        onSaveEvent = viewModel::addEvent,
        onUpdateEvent = viewModel::updateEvent,
        onDeleteEvent = viewModel::deleteEvent,
        onRefresh = viewModel::refresh,
        onScheduleVisibleDateChanged = viewModel::setScheduleVisibleDate,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/** An unsaved event shown on the grid while the "new event" sheet is open. */
private fun newDraftEvent(start: LocalDateTime) = CalendarEvent(
    id = "$DRAFT_EVENT_ID_PREFIX${System.currentTimeMillis()}",
    title = "",
    startTime = start,
    endTime = start.plusHours(1),
)

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleDateChanged: (LocalDate) -> Unit,
    onViewModeSelected: (CalendarViewMode) -> Unit,
    onRsvp: (String, String) -> Unit,
    onSaveEvent: (CalendarEvent) -> Unit,
    onUpdateEvent: (String, CalendarEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onRefresh: () -> Unit,
    onScheduleVisibleDateChanged: (LocalDate) -> Unit,
    onOpenSettings: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    var showMonthView by remember { mutableStateOf(false) }
    var showViewMenu by remember { mutableStateOf(false) }
    var topBarHeightPx by remember { mutableStateOf(0) }
    var selectedEventForDetails by remember { mutableStateOf<CalendarEvent?>(null) }
    // Events still being saved have no server id yet, so there is nothing to open.
    val openDetails: (CalendarEvent) -> Unit = { event ->
        if (!event.id.startsWith(PENDING_EVENT_ID_PREFIX)) selectedEventForDetails = event
    }
    var draftEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    // Set while the sheet edits an existing event (draftEvent then holds the edited copy).
    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    // Bumped on every explicit date pick, so views scroll to it even if it is already selected.
    var jumpRequest by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val timeGridScrollState = rememberScrollState()
    val agendaScrollState = rememberLazyListState()

    BackHandler(enabled = showViewMenu) { showViewMenu = false }
    BackHandler(enabled = showMonthView && !showViewMenu) { showMonthView = false }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LocalZapedColors.current.bgWhite0)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZapedTopBar(
                title = uiState.dateHeader.title,
                subtitle = uiState.dateHeader.subtitle,
                modifier = Modifier.statusBarsPadding().onSizeChanged { topBarHeightPx = it.height },
            ) {
                CalendarViewMenuTrigger(
                    currentMode = uiState.currentViewMode,
                    expanded = showViewMenu,
                    onClick = { showViewMenu = !showViewMenu },
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                GridAgendaTransition(currentMode = uiState.currentViewMode, modifier = Modifier.fillMaxSize()) { isAgenda ->
                    if (isAgenda) {
                        val eventsByDay = remember(uiState.events) { agendaDays(uiState.events) }
                        AgendaView(
                            eventsByDay = eventsByDay,
                            is24HourFormat = uiState.is24HourFormat,
                            onAddEventClick = { date ->
                                val now = LocalDateTime.now()
                                val start = if (date == now.toLocalDate()) {
                                    now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
                                } else {
                                    date.atTime(9, 0)
                                }
                                draftEvent = newDraftEvent(start)
                            },
                            onEventClick = openDetails,
                            state = agendaScrollState,
                            endDate = LocalDate.now().plusDays(CalendarViewModel.SCHEDULE_DAYS - 1),
                            isLoading = uiState.isLoading,
                            isRefreshing = uiState.isRefreshing,
                            hasConnectedCalendars = uiState.hasConnectedCalendars,
                            onGoToIntegrations = onOpenSettings,
                            onRefresh = onRefresh,
                            onVisibleDateChanged = onScheduleVisibleDateChanged,
                            scrollToDate = uiState.selectedDate,
                            scrollRequest = jumpRequest,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val eventsToRender = remember(uiState.positionedEventsByDay, draftEvent, editingEvent) {
                            val draft = draftEvent
                            val editingId = editingEvent?.id
                            if (draft == null) return@remember uiState.positionedEventsByDay
                            val modified = uiState.positionedEventsByDay.toMutableMap()
                            // While editing, the preview replaces the original block.
                            if (editingId != null) {
                                for ((date, dayEvents) in uiState.positionedEventsByDay) {
                                    if (dayEvents.any { it.event.id == editingId }) {
                                        modified[date] = EventLayoutCalculator.calculateLayout(
                                            dayEvents.map { it.event }.filter { it.id != editingId }
                                        )
                                    }
                                }
                            }
                            // All-day events aren't drawn on the timed grid.
                            if (!draft.isAllDay) {
                                val date = draft.startTime.toLocalDate()
                                val dayEvents = (modified[date]?.map { it.event } ?: emptyList()) + draft
                                modified[date] = EventLayoutCalculator.calculateLayout(dayEvents)
                            }
                            modified
                        }
                        ContinuousTimeGrid(
                            selectedDate = uiState.selectedDate,
                            eventsByDay = eventsToRender,
                            is24HourFormat = uiState.is24HourFormat,
                            currentMode = uiState.currentViewMode,
                            onModeChange = onViewModeSelected,
                            onDateSelected = onDateSelected,
                            onVisibleDateChanged = onVisibleDateChanged,
                            onEventClick = openDetails,
                            onTimeSlotClick = { date, time -> draftEvent = newDraftEvent(date.atTime(time)) },
                            scrollState = timeGridScrollState,
                            jumpRequest = jumpRequest,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isLoading && !uiState.isRefreshing,
                    enter = fadeIn(tween(150, delayMillis = 300)),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier.align(Alignment.TopCenter),
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = LocalZapedColors.current.primaryBase,
                        trackColor = LocalZapedColors.current.bgWhite0,
                    )
                }

                // Fully qualified: inside a Column, the unqualified name resolves
                // to the ColumnScope extension instead of this overlay.
                androidx.compose.animation.AnimatedVisibility(
                    visible = showMonthView,
                    enter = slideInVertically { -it / 3 } + fadeIn(),
                    exit = slideOutVertically { -it / 3 } + fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    MonthCalendarView(
                        selectedDate = uiState.selectedDate,
                        onDateSelected = { date ->
                            onDateSelected(date)
                            jumpRequest++
                            showMonthView = false
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (showViewMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { showViewMenu = false }
                    }
            )
        }

        AnimatedVisibility(
            visible = showViewMenu,
            enter = fadeIn() + scaleIn(
                initialScale = 0.94f,
                transformOrigin = TransformOrigin(1f, 0f),
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.94f,
                transformOrigin = TransformOrigin(1f, 0f),
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = with(density) { topBarHeightPx.toDp() } + 8.dp,
                    end = 16.dp,
                ),
        ) {
            CalendarViewMenu(
                currentMode = uiState.currentViewMode,
                onModeSelected = { mode ->
                    showViewMenu = false
                    showMonthView = false
                    onViewModeSelected(mode)
                },
                onPickDate = {
                    showViewMenu = false
                    showMonthView = true
                },
                onOpenSettings = {
                    showViewMenu = false
                    onOpenSettings()
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                // Clear the floating bottom bar.
                .padding(bottom = 88.dp),
        )

        selectedEventForDetails?.let { selected ->
            // Follow the latest copy (e.g. after an RSVP lands) rather than the tapped snapshot.
            val event = uiState.events.firstOrNull { it.id == selected.id } ?: selected
            EventDetailsDialog(
                event = event,
                is24HourFormat = uiState.is24HourFormat,
                onDismiss = { selectedEventForDetails = null },
                onRsvp = { status -> onRsvp(event.id, status) },
                onEdit = {
                    selectedEventForDetails = null
                    editingEvent = event
                    draftEvent = event.copy(id = "${DRAFT_EVENT_ID_PREFIX}edit_${event.id}")
                },
                onDelete = {
                    selectedEventForDetails = null
                    onDeleteEvent(event.id)
                },
            )
        }

        draftEvent?.let { draft ->
            AddEventBottomSheet(
                draftEvent = draft,
                is24HourFormat = uiState.is24HourFormat,
                availableCalendars = uiState.availableCalendars,
                isEditing = editingEvent != null,
                onDismissRequest = {
                    draftEvent = null
                    editingEvent = null
                },
                onSaveEvent = { saved ->
                    val original = editingEvent
                    if (original != null) onUpdateEvent(original.id, saved) else onSaveEvent(saved)
                    draftEvent = null
                    editingEvent = null
                },
                onDraftChange = { updated ->
                    // Only while the sheet is still open; a late update must not revive it.
                    if (draftEvent != null) draftEvent = updated
                },
            )
        }
    }
}

/**
 * Agenda days from today on. An event still running from an earlier day is listed under
 * today rather than dropped.
 */
private fun agendaDays(events: List<CalendarEvent>): Map<LocalDate, List<CalendarEvent>> {
    val today = LocalDate.now()
    val todayStart = today.atStartOfDay()
    return events
        // The schedule lists timed events only; all-day ones stay in the calendar views.
        .filter { !it.isAllDay && it.endTime.isAfter(todayStart) }
        .groupBy { event ->
            val start = event.startTime.toLocalDate()
            if (start.isBefore(today)) today else start
        }
}
