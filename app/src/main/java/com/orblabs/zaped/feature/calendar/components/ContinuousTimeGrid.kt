package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.drawZapedCurrentTimeIndicator
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.data.model.eventCategoryColor
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun ContinuousTimeGrid(
    selectedDate: LocalDate,
    eventsByDay: Map<LocalDate, List<PositionedCalendarEvent>>,
    is24HourFormat: Boolean,
    currentMode: CalendarViewMode,
    onModeChange: (CalendarViewMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onVisibleDateChanged: (LocalDate) -> Unit = {},
    onEventClick: (CalendarEvent) -> Unit = {},
    onTimeSlotClick: (LocalDate, LocalTime) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState()
) {
    val zapedColors = LocalZapedColors.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    var hasInitialScrolled by rememberSaveable { mutableStateOf(false) }

    // Map mode to target visible days and target hour height
    val targetDays = when (currentMode) {
        CalendarViewMode.DAY_1 -> 1f
        CalendarViewMode.DAYS_3 -> 3f

        else -> 3f
    }

    val targetHourHeight = when (currentMode) {
        CalendarViewMode.DAY_1 -> 100.dp
        CalendarViewMode.DAYS_3 -> 72.dp

        else -> 72.dp
    }

    // Animatables for continuous pinch-to-zoom morphing
    val visibleDaysAnim = remember { Animatable(targetDays) }
    val hourHeightAnim = remember { Animatable(targetHourHeight.value) }

    LaunchedEffect(currentMode) {
        launch { visibleDaysAnim.animateTo(targetDays, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)) }
        launch { hourHeightAnim.animateTo(targetHourHeight.value, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)) }
    }

    LaunchedEffect(scrollState.maxValue, hasInitialScrolled) {
        if (!hasInitialScrolled && scrollState.maxValue > 0) {
            val now = LocalTime.now()
            val minutes = now.hour * 60 + now.minute
            val initialHourHeightDp = when (currentMode) {
                CalendarViewMode.DAY_1 -> 100.dp
                else -> 72.dp
            }
            val hourHeightPxRaw = with(density) { initialHourHeightDp.toPx() }
            val offset = (minutes / 60f) * hourHeightPxRaw
            scrollState.scrollTo((offset - 400).toInt().coerceAtLeast(0))
            hasInitialScrolled = true
        }
    }

    val anchorDate = remember { selectedDate }
    val initialPage = Int.MAX_VALUE / 2
    val pagerState = rememberPagerState(initialPage = initialPage) { Int.MAX_VALUE }

    // Update top bar title / displayed month when scrolling through pages
    LaunchedEffect(pagerState.settledPage) {
        val visibleDate = anchorDate.plusDays((pagerState.settledPage - initialPage).toLong())
        onVisibleDateChanged(visibleDate)
    }

    // Jump to selected date when changed externally or via explicit header tap
    LaunchedEffect(selectedDate, currentMode) {
        val daysDiff = java.time.temporal.ChronoUnit.DAYS.between(anchorDate, selectedDate).toInt()
        val targetPage = initialPage + daysDiff
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    val timeAxisWidth = 56.dp

    Row(modifier = modifier.fillMaxSize()) {
        // FIXED TIME AXIS COLUMN
        Column(modifier = Modifier.width(timeAxisWidth).fillMaxHeight()) {
            // Header spacer (aligned with DateHeader)
            Spacer(modifier = Modifier.height(72.dp))

            // Scrollable time axis
            TimeAxis(
                is24HourFormat = is24HourFormat,
                hourHeight = hourHeightAnim.value.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
            )
        }

        // ZOOMABLE GRID AREA
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val zoom = event.calculateZoom()
                            
                            if (zoom != 1f) {
                                coroutineScope.launch {
                                    val newDays = (visibleDaysAnim.value / zoom).coerceIn(1f, 7f)
                                    visibleDaysAnim.snapTo(newDays)
                                    
                                    val newHeight = (hourHeightAnim.value * zoom).coerceIn(40f, 120f)
                                    hourHeightAnim.snapTo(newHeight)
                                }
                            }
                            
                            if (event.changes.all { !it.pressed }) {
                                val finalDays = visibleDaysAnim.value
                                val closest = when {
                                    finalDays < 2f -> CalendarViewMode.DAY_1
                                    finalDays < 5f -> CalendarViewMode.DAYS_3
                                    else -> CalendarViewMode.DAYS_3
                                }
                                onModeChange(closest)
                            }
                        }
                    }
                }
        ) {
            val maxW = constraints.maxWidth
            val dayWidthPx = if (maxW > 0) maxW / visibleDaysAnim.value else 1f
            val dayWidthDp = with(density) { dayWidthPx.toDp() }
            val hourHeightDp = hourHeightAnim.value.dp

            // Single unified horizontal pager for both Header and Columns
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(dayWidthDp),
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val date = anchorDate.plusDays((page - initialPage).toLong())
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()
                val dayEvents = eventsByDay[date] ?: emptyList()

                Column(modifier = Modifier.fillMaxSize()) {
                    // Date Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clickable {
                                onDateSelected(date)
                                coroutineScope.launch { pagerState.animateScrollToPage(page) }
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val weekday = date.dayOfWeek.getDisplayName(
                            if (visibleDaysAnim.value < 4) TextStyle.SHORT else TextStyle.NARROW,
                            Locale.getDefault()
                        ).uppercase()

                        Text(
                            text = weekday,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) zapedColors.primaryBase else zapedColors.textSub600,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) zapedColors.primaryBase else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) zapedColors.textOnAccent else zapedColors.textStrong950,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isToday) {
                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(zapedColors.primaryBase))
                        }
                    }

                    // Column Events (Scrollable synced with TimeAxis)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .drawBehind {
                                // Draw horizontal grid lines (they scroll with the Box, but match the left TimeAxis)
                                val hourHeightPxRaw = hourHeightDp.toPx()
                                for (hour in 0..24) {
                                    val y = hour * hourHeightPxRaw
                                    drawLine(
                                        color = zapedColors.strokeSoft200,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1f
                                    )
                                }
                                // Right vertical divider for the column
                                drawLine(
                                    color = zapedColors.strokeSoft200,
                                    start = Offset(size.width, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1f
                                )
                            }
                            .pointerInput(hourHeightDp) {
                                detectTapGestures { offset ->
                                    val hourHeightPxRaw = hourHeightDp.toPx()
                                    val hours = offset.y / hourHeightPxRaw
                                    val hour = hours.toInt().coerceIn(0, 23)
                                    val fraction = hours - hour
                                    val minute = if (fraction >= 0.5f) 30 else 0
                                    val clickedTime = LocalTime.of(hour, minute)
                                    onTimeSlotClick(date, clickedTime)
                                }
                            }
                    ) {
                        // Includes 120dp bottom padding to prevent overlap with bottom nav bar
                        Box(modifier = Modifier.fillMaxWidth().height(hourHeightDp * 24 + 120.dp)) {
                            // Render Events for this day
                            dayEvents.forEach { positionedEvent ->
                                val event = positionedEvent.event
                                val start = event.startTime.toLocalTime()
                                val end = event.endTime.toLocalTime()

                                val startMinutes = start.hour * 60 + start.minute
                                val endMinutes = end.hour * 60 + end.minute
                                val durationMinutes = maxOf(endMinutes - startMinutes, 15)

                                val topOffset = hourHeightDp * (startMinutes / 60f)
                                val height = hourHeightDp * (durationMinutes / 60f)

                                val eventWidth = dayWidthDp / positionedEvent.totalColumns.toFloat()
                                val startOffset = eventWidth * positionedEvent.columnIndex.toFloat()

                                val categoryColor = event.eventCategoryColor()

                                val timeFormatter = if (is24HourFormat) DateTimeFormatter.ofPattern("HH:mm") else DateTimeFormatter.ofPattern("hh:mm a")
                                val timeRange = "${event.startTime.format(timeFormatter)} - ${event.endTime.format(timeFormatter)}"

                                ZapedEventBlock(
                                    title = event.title,
                                    timeRange = timeRange,
                                    categoryColor = categoryColor,
                                    modifier = Modifier
                                        .offset(x = startOffset, y = topOffset)
                                        .width(eventWidth - 2.dp)
                                        .height(height)
                                        .padding(end = 2.dp, bottom = 2.dp)
                                        .clickable { onEventClick(event) },
                                    isShort = height < 50.dp
                                )
                            }

                            // Current Time Indicator (Padded slightly from the left column border so the red dot tip is never cut)
                            if (isToday) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { clip = false }
                                ) {
                                    val now = LocalTime.now()
                                    val currentTimeY = (now.hour * 60 + now.minute) / 60f * hourHeightDp.toPx()
                                    val startPaddingPx = 6.dp.toPx()
                                    drawZapedCurrentTimeIndicator(
                                        startX = startPaddingPx,
                                        endX = size.width,
                                        y = currentTimeY
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeAxis(
    is24HourFormat: Boolean,
    hourHeight: Dp,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 120.dp
) {
    val formatter = remember(is24HourFormat) {
        if (is24HourFormat) {
            DateTimeFormatter.ofPattern("HH:mm")
        } else {
            DateTimeFormatter.ofPattern("h a")
        }
    }
    val zapedColors = LocalZapedColors.current

    Layout(
        content = {
            for (hour in 0..23) {
                val time = LocalTime.of(hour, 0)
                val timeString = time.format(formatter)
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.bodySmall,
                    color = zapedColors.textSub600,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                )
            }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val hourHeightPx = hourHeight.toPx()

        val layoutHeight = (hourHeightPx * 24 + bottomPadding.toPx()).toInt()

        layout(constraints.maxWidth, layoutHeight) {
            placeables.forEachIndexed { index, placeable ->
                val hour = index
                val y = if (hour == 0) {
                    0f
                } else {
                    (hour * hourHeightPx) - (placeable.height / 2f)
                }
                placeable.place(x = 0, y = y.toInt())
            }
        }
    }
}
