package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.EventCategory
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.drawZapedCurrentTimeIndicator
import com.orblabs.zaped.theme.ZapedCategoryColor

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun TimeGrid(
    visibleDates: List<LocalDate>,
    eventsByDay: Map<LocalDate, List<PositionedCalendarEvent>>,
    is24HourFormat: Boolean,
    onEventClick: (CalendarEvent) -> Unit = {},
    onShiftWindow: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val hourHeight = 64.dp
    val hourHeightPxRaw = with(androidx.compose.ui.platform.LocalDensity.current) { hourHeight.toPx() }
    
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val now = LocalTime.now()
        val minutes = now.hour * 60 + now.minute
        val offset = (minutes / 60f) * hourHeightPxRaw
        scrollState.scrollTo((offset - 400).toInt().coerceAtLeast(0))
    }
    val timeAxisWidth = 56.dp
    val totalHeight = hourHeight * 24
    val zapedColors = LocalZapedColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(bottom = 120.dp)
    ) {
        // Time Axis Column
        TimeAxis(
            is24HourFormat = is24HourFormat,
            hourHeight = hourHeight,
            modifier = Modifier
                .width(timeAxisWidth)
                .height(totalHeight)
        )

        var dragOffset by remember { mutableStateOf(0f) }

        // Grid and Columns
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(totalHeight)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragOffset = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragOffset += dragAmount },
                        onDragEnd = {
                            val delta = when {
                                dragOffset < -200f -> 3
                                dragOffset < -80f -> 1
                                dragOffset > 200f -> -3
                                dragOffset > 80f -> -1
                                else -> 0
                            }
                            if (delta != 0) {
                                onShiftWindow(delta)
                            }
                            dragOffset = 0f
                        },
                        onDragCancel = { dragOffset = 0f },
                    )
                }
        ) {
            val lineColor = zapedColors.strokeSoft200
            val numDays = visibleDates.size.coerceAtLeast(1)
            val columnWidth = maxWidth / numDays
            val columnWidthPx = constraints.maxWidth / numDays.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                val hourHeightPx = hourHeight.toPx()

                // Horizontal hour grid lines
                for (hour in 0..24) {
                    val y = hour * hourHeightPx
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                // Vertical day divider lines
                for (day in 1 until numDays) {
                    val x = day * columnWidthPx
                    drawLine(
                        color = lineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                }
            }

            // Event Blocks
            visibleDates.forEachIndexed { dayIndex, date ->
                val dayEvents = eventsByDay[date] ?: emptyList()
                dayEvents.forEach { positionedEvent ->
                    val event = positionedEvent.event
                    val start = event.startTime.toLocalTime()
                    val end = event.endTime.toLocalTime()
                    
                    val startMinutes = start.hour * 60 + start.minute
                    val endMinutes = end.hour * 60 + end.minute
                    val durationMinutes = maxOf(endMinutes - startMinutes, 15) // minimum 15 mins block
                    
                    val topOffset = hourHeight * (startMinutes / 60f)
                    val height = hourHeight * (durationMinutes / 60f)
                    
                    val eventWidth = columnWidth / positionedEvent.totalColumns.toFloat()
                    val startOffset = (columnWidth * dayIndex.toFloat()) + (eventWidth * positionedEvent.columnIndex.toFloat())
                    
                    val categoryColor = when (event.category) {
                        EventCategory.WORK -> zapedColors.categories.work
                        EventCategory.FOCUS -> zapedColors.categories.focus
                        EventCategory.MEETING -> zapedColors.categories.meeting
                        EventCategory.HEALTH -> zapedColors.categories.health
                        EventCategory.PERSONAL -> zapedColors.categories.personal
                    }

                    val timeFormatter = if (is24HourFormat) {
                        DateTimeFormatter.ofPattern("HH:mm")
                    } else {
                        DateTimeFormatter.ofPattern("hh:mm a")
                    }
                    val startTimeStr = event.startTime.format(timeFormatter)
                    val endTimeStr = event.endTime.format(timeFormatter)
                    val timeRange = "$startTimeStr - $endTimeStr"
                    
                    ZapedEventBlock(
                        title = event.title,
                        timeRange = timeRange,
                        categoryColor = categoryColor,
                        modifier = Modifier
                            .offset(x = startOffset, y = topOffset)
                            .width(eventWidth - 2.dp)
                            .height(height)
                            .padding(end = 2.dp, bottom = 2.dp)
                            .clickable { onEventClick(event) }
                    )
                }
            }

            // Current Time Indicator Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val hourHeightPx = hourHeight.toPx()
                val now = LocalTime.now()
                val today = LocalDate.now()
                
                if (visibleDates.contains(today)) {
                    val currentTimeY = (now.hour * 60 + now.minute) / 60f * hourHeightPx
                    val dayIndex = visibleDates.indexOf(today)
                    val startX = dayIndex * columnWidthPx
                    val endX = startX + columnWidthPx
                    
                    drawZapedCurrentTimeIndicator(
                        startX = startX,
                        endX = endX,
                        y = currentTimeY
                    )
                }
            }
        }
    }
}



@Composable
private fun TimeAxis(
    is24HourFormat: Boolean,
    hourHeight: Dp,
    modifier: Modifier = Modifier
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
        // Strip the incoming exact height constraints so Text wraps its content naturally
        val childConstraints = constraints.copy(minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val hourHeightPx = hourHeight.toPx()

        layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEachIndexed { index, placeable ->
                val hour = index
                val y = if (hour == 0) {
                    0f // the first 12 AM sits at the very top (0:00)
                } else {
                    (hour * hourHeightPx) - (placeable.height / 2f)
                }
                placeable.place(x = 0, y = y.toInt())
            }
        }
    }
}