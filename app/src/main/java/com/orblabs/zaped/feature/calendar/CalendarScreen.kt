package com.orblabs.zaped.feature.calendar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.orblabs.zaped.feature.calendar.components.AgendaView
import com.orblabs.zaped.feature.calendar.components.CalendarViewMenu
import com.orblabs.zaped.feature.calendar.components.CalendarViewMenuTrigger
import com.orblabs.zaped.feature.calendar.components.ContinuousTimeGrid
import com.orblabs.zaped.feature.calendar.components.GridAgendaTransition
import com.orblabs.zaped.feature.calendar.components.MonthCalendarView
import com.orblabs.zaped.feature.calendar.components.EventDetailsDialog
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.LocalDate

@Composable
fun CalendarScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarContent(
        uiState = uiState,
        onDateSelected = viewModel::selectDate,
        onVisibleDateChanged = viewModel::setDisplayedDate,
        onViewModeSelected = viewModel::setViewMode,
        onOpenSettings = onOpenSettings,
        onRsvp = viewModel::updateRsvpStatus,
        onSaveEvent = viewModel::addEvent,
        modifier = modifier,
    )
}

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleDateChanged: (LocalDate) -> Unit,
    onViewModeSelected: (CalendarViewMode) -> Unit,
    onRsvp: (String, String) -> Unit,
    onSaveEvent: (CalendarEvent) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMonthView by remember { mutableStateOf(false) }
    var showViewMenu by remember { mutableStateOf(false) }
    var topBarHeightPx by remember { mutableStateOf(0) }
    var selectedEventForDetails by remember { mutableStateOf<CalendarEvent?>(null) }
    var draftEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    val density = LocalDensity.current
    val timeGridScrollState = rememberScrollState()
    val agendaScrollState = rememberLazyListState()

    BackHandler(enabled = showViewMenu) { showViewMenu = false }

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
                GridAgendaTransition(currentMode = uiState.currentViewMode, modifier = Modifier.fillMaxSize()) { mode ->
                    if (mode == CalendarViewMode.SCHEDULED) {
                        val eventsByDay = remember(uiState.events) {
                            val today = LocalDate.now()
                            uiState.events
                                .filter { !it.startTime.toLocalDate().isBefore(today) }
                                .groupBy { it.startTime.toLocalDate() }
                                .filterValues { it.isNotEmpty() }
                        }
                        AgendaView(
                            eventsByDay = eventsByDay,
                            is24HourFormat = uiState.is24HourFormat,
                            onAddEventClick = { /* TODO */ },
                            onEventClick = { selectedEventForDetails = it },
                            state = agendaScrollState,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val eventsToRender = remember(uiState.positionedEventsByDay, draftEvent) {
                            val draft = draftEvent
                            if (draft == null) {
                                uiState.positionedEventsByDay
                            } else {
                                val modified = uiState.positionedEventsByDay.toMutableMap()
                                val date = draft.startTime.toLocalDate()
                                val dayEvents = (modified[date]?.map { it.event } ?: emptyList()) + draft
                                modified[date] = com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator.calculateLayout(dayEvents)
                                modified
                            }
                        }
                        ContinuousTimeGrid(
                            selectedDate = uiState.selectedDate,
                            eventsByDay = eventsToRender,
                            is24HourFormat = uiState.is24HourFormat,
                            currentMode = mode,
                            onModeChange = onViewModeSelected,
                            onDateSelected = onDateSelected,
                            onVisibleDateChanged = onVisibleDateChanged,
                            onEventClick = { selectedEventForDetails = it },
                            onTimeSlotClick = { date, time ->
                                val start = date.atTime(time)
                                val end = start.plusHours(1)
                                draftEvent = CalendarEvent(
                                    id = "draft_${System.currentTimeMillis()}",
                                    title = "",
                                    startTime = start,
                                    endTime = end,
                                )
                            },
                            scrollState = timeGridScrollState,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Fully qualified: inside a Column, the unqualified name resolves
                // to the ColumnScope extension instead of this overlay.
                androidx.compose.animation.AnimatedVisibility(
                    visible = showMonthView,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    MonthCalendarView(
                        selectedDate = uiState.selectedDate,
                        onDateSelected = { date ->
                            onDateSelected(date)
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

        selectedEventForDetails?.let { event ->
            EventDetailsDialog(
                event = event,
                onDismiss = { selectedEventForDetails = null },
                onRsvp = { status ->
                    onRsvp(event.id, status)
                    selectedEventForDetails = null
                }
            )
        }

        draftEvent?.let { draft ->
            com.orblabs.zaped.feature.calendar.components.AddEventBottomSheet(
                draftEvent = draft,
                is24HourFormat = uiState.is24HourFormat,
                availableCalendars = uiState.availableCalendars,
                onDismissRequest = { draftEvent = null },
                onSaveEvent = { 
                    onSaveEvent(it)
                    draftEvent = null
                }
            )
        }
    }
}
