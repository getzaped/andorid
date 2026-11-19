package com.orblabs.zaped.feature.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.feature.calendar.components.AgendaView
import com.orblabs.zaped.feature.calendar.components.ContinuousTimeGrid
import com.orblabs.zaped.feature.calendar.components.GridAgendaTransition
import com.orblabs.zaped.feature.calendar.components.MonthCalendarView
import com.orblabs.zaped.feature.calendar.components.ViewModeSelector
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import java.time.LocalDate

private val CalendarMonthIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CalendarMonth",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 4f); lineTo(18f, 4f); lineTo(18f, 2f); lineTo(16f, 2f); lineTo(16f, 4f)
            lineTo(8f, 4f); lineTo(8f, 2f); lineTo(6f, 2f); lineTo(6f, 4f); lineTo(5f, 4f)
            arcTo(2f, 2f, 0f, false, false, 3f, 6f); lineTo(3f, 20f)
            arcTo(2f, 2f, 0f, false, false, 5f, 22f); lineTo(19f, 22f)
            arcTo(2f, 2f, 0f, false, false, 21f, 20f); lineTo(21f, 6f)
            arcTo(2f, 2f, 0f, false, false, 19f, 4f); close()

            moveTo(19f, 20f); lineTo(5f, 20f); lineTo(5f, 10f); lineTo(19f, 10f); close()
            moveTo(19f, 8f); lineTo(5f, 8f); lineTo(5f, 6f); lineTo(19f, 6f); close()
        }
    }.build()
}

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
        modifier = modifier,
    )
}

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleDateChanged: (LocalDate) -> Unit,
    onViewModeSelected: (CalendarViewMode) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMonthView by remember { mutableStateOf(false) }
    val timeGridScrollState = rememberScrollState()
    val agendaScrollState = rememberLazyListState()

    Column(modifier = modifier.fillMaxSize().background(LocalZapedColors.current.bgWhite0)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DateHeaderTitle(uiState.dateHeader)

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViewModeSelector(
                    currentMode = uiState.currentViewMode,
                    onModeSelected = {
                        showMonthView = false
                        onViewModeSelected(it)
                    },
                )

                IconButton(
                    onClick = { showMonthView = !showMonthView },
                    modifier = Modifier.semantics { contentDescription = "Toggle monthly calendar" },
                ) {
                    Icon(
                        imageVector = CalendarMonthIcon,
                        contentDescription = null,
                        tint = if (showMonthView) LocalZapedColors.current.primaryBase else LocalZapedColors.current.textStrong950,
                    )
                }

                ProfileChip(
                    initials = uiState.initials,
                    onClick = onOpenSettings,
                )
            }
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
                        onEventClick = { /* TODO */ },
                        state = agendaScrollState,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ContinuousTimeGrid(
                        selectedDate = uiState.selectedDate,
                        eventsByDay = uiState.positionedEventsByDay,
                        is24HourFormat = uiState.is24HourFormat,
                        currentMode = mode,
                        onModeChange = onViewModeSelected,
                        onDateSelected = onDateSelected,
                        onVisibleDateChanged = onVisibleDateChanged,
                        onEventClick = { /* TODO */ },
                        scrollState = timeGridScrollState,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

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
}

@Composable
private fun DateHeaderTitle(
    header: DateHeader,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = header.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (header.subtitle.isNotBlank()) {
            Text(
                text = header.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalZapedColors.current.textSub600,
            )
        }
    }
}

@Composable
private fun ProfileChip(
    initials: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(zapedColors.aiLighter)
            .semantics { contentDescription = "Open settings" }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall,
            color = zapedColors.aiBase,
        )
    }
}
