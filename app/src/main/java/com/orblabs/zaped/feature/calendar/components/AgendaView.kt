package com.orblabs.zaped.feature.calendar.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.EventCategory
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.ZapedUpNextCard
import com.orblabs.zaped.components.ZapedCurrentTimeIndicator
import com.orblabs.zaped.theme.ZapedCategoryColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.offset
import java.util.Locale

import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AgendaView(
    eventsByDay: Map<LocalDate, List<CalendarEvent>>,
    is24HourFormat: Boolean,
    onAddEventClick: (LocalDate) -> Unit,
    onEventClick: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState()
) {
    val today = LocalDate.now()

    if (eventsByDay.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No upcoming events scheduled",
                style = MaterialTheme.typography.bodyMedium,
                color = LocalZapedColors.current.textSub600
            )
        }
        return
    }

    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp) // Leave space for bottom navigation
    ) {
        eventsByDay.entries.sortedBy { it.key }.forEach { (date, events) ->
            val isHistorical = date.isBefore(today)
            val isToday = date == today
            val now = LocalDateTime.now()
            val sortedEvents = events.sortedBy { it.startTime }

            if (isHistorical && events.isEmpty()) {
                // Streamlined collapsed timeline indicator for historical empty days
                item(key = "historical_${date}") {
                    HistoricalEmptyDayIndicator(date)
                }
            } else {
                stickyHeader(key = "header_${date}") {
                    AgendaDateHeader(date = date)
                }

                // If today, show "Up Next" card if there is an upcoming event
                if (isToday) {
                    val nextEvent = sortedEvents.firstOrNull { it.endTime.isAfter(now) }
                    if (nextEvent != null) {
                        item(key = "up_next_${date}") {
                            val zc = LocalZapedColors.current
                            val categoryColor = when (nextEvent.category) {
                                EventCategory.WORK -> zc.categories.work
                                EventCategory.FOCUS -> zc.categories.focus
                                EventCategory.MEETING -> zc.categories.meeting
                                EventCategory.HEALTH -> zc.categories.health
                                EventCategory.PERSONAL -> zc.categories.personal
                            }
                            val timeFormatter = if (is24HourFormat) DateTimeFormatter.ofPattern("HH:mm") else DateTimeFormatter.ofPattern("h:mm a")
                            val startTimeStr = nextEvent.startTime.format(timeFormatter)
                            val endTimeStr = nextEvent.endTime.format(timeFormatter)
                            val detailsStr = "$startTimeStr – $endTimeStr" + if (nextEvent.location.isNotBlank()) " · ${nextEvent.location}" else ""

                            val minutesUntil = java.time.Duration.between(now, nextEvent.startTime).toMinutes()
                            val subtitleStr = when {
                                minutesUntil < 0 -> "Happening now"
                                minutesUntil < 60 -> "Up next · in ${minutesUntil}m"
                                else -> "Up next · in ${minutesUntil / 60}h ${minutesUntil % 60}m"
                            }

                            com.orblabs.zaped.components.ZapedUpNextCard(
                                subtitle = subtitleStr,
                                title = nextEvent.title,
                                details = detailsStr,
                                barColor = categoryColor.bar,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clickable { onEventClick(nextEvent) }
                            )
                        }
                    }
                }

                if (events.isEmpty()) {
                    if (isToday) {
                        item(key = "now_indicator_${date}") {
                            NowIndicator()
                        }
                    }
                    item(key = "empty_${date}") {
                        AgendaEmptyDayState(
                            onAddClick = { onAddEventClick(date) }
                        )
                    }
                } else {
                    var nowInserted = false
                    val nowTime = LocalTime.now()

                    sortedEvents.forEach { event ->
                        if (isToday && !nowInserted && event.startTime.toLocalTime().isAfter(nowTime)) {
                            item(key = "now_indicator_${date}") {
                                NowIndicator()
                            }
                            nowInserted = true
                        }

                        item(key = "event_${event.id}") {
                            val zc = LocalZapedColors.current
                            val categoryColor = when (event.category) {
                                EventCategory.WORK -> zc.categories.work
                                EventCategory.FOCUS -> zc.categories.focus
                                EventCategory.MEETING -> zc.categories.meeting
                                EventCategory.HEALTH -> zc.categories.health
                                EventCategory.PERSONAL -> zc.categories.personal
                            }
                            val timeFormatter = if (is24HourFormat) {
                                DateTimeFormatter.ofPattern("HH:mm")
                            } else {
                                DateTimeFormatter.ofPattern("h:mm a")
                            }
                            val startTimeStr = event.startTime.format(timeFormatter)
                            val endTimeStr = event.endTime.format(timeFormatter)
                            val timeRange = "$startTimeStr - $endTimeStr"

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEventClick(event) }
                                    .padding(horizontal = 16.dp, vertical = 3.dp),
                            ) {
                                // Left column for time
                                val timeString = event.startTime.format(
                                    if (is24HourFormat) DateTimeFormatter.ofPattern("HH:mm") 
                                    else DateTimeFormatter.ofPattern("hh:mm\na")
                                )

                                Text(
                                    text = timeString,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = zc.textSoft400,
                                    modifier = Modifier
                                        .width(48.dp)
                                        .padding(top = 8.dp),
                                    textAlign = TextAlign.End,
                                    lineHeight = 14.sp
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                // Right column for event block
                                ZapedEventBlock(
                                    title = event.title,
                                    timeRange = timeRange,
                                    categoryColor = categoryColor,
                                    modifier = Modifier.weight(1f),
                                    isShort = false
                                )
                            }
                        }
                    }

                    if (isToday && !nowInserted) {
                        item(key = "now_indicator_${date}") {
                            NowIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaDateHeader(date: LocalDate) {
    val zapedColors = LocalZapedColors.current
    val today = LocalDate.now()
    val isToday = date == today

    val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    val dayOfMonth = date.dayOfMonth.toString()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(zapedColors.bgWhite0)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isToday) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(zapedColors.primaryBase),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dayOfWeek.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = zapedColors.textWhite0,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dayOfMonth,
                        style = MaterialTheme.typography.titleMedium,
                        color = zapedColors.textWhite0,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dayOfWeek.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = zapedColors.textSub600,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = dayOfMonth,
                        style = MaterialTheme.typography.titleMedium,
                        color = zapedColors.textStrong950,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}



@Composable
private fun AgendaEmptyDayState(onAddClick: () -> Unit) {
    val zapedColors = LocalZapedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(zapedColors.strokeSoft200)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "No events scheduled",
            style = MaterialTheme.typography.bodyMedium,
            color = zapedColors.textSub600,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onAddClick,
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text("+ Add Event", color = zapedColors.primaryBase)
        }
    }
}

@Composable
private fun NowIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Space matching the left time column offset (48dp time + 12dp space = 60dp)
        Box(modifier = Modifier.width(60.dp))

        ZapedCurrentTimeIndicator(
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HistoricalEmptyDayIndicator(date: LocalDate) {
    val zapedColors = LocalZapedColors.current
    val dayFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = date.format(dayFormatter),
            style = MaterialTheme.typography.bodySmall,
            color = zapedColors.textSub600,
            modifier = Modifier.widthIn(min = 60.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = zapedColors.strokeSoft200
        )
    }
}
