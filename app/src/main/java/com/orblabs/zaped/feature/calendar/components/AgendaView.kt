package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.components.ZapedCurrentTimeIndicator
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.ZapedEventState
import com.orblabs.zaped.components.ZapedUpNextCard
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.eventCategoryColor
import com.orblabs.zaped.data.model.selectUpNextEvent
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** One line of the agenda; [key] is stable so the list can animate changes. */
private sealed interface AgendaRow {
    val key: String

    data class Header(val date: LocalDate) : AgendaRow {
        override val key = "header_$date"
    }

    data class UpNext(val event: CalendarEvent) : AgendaRow {
        override val key = "up_next"
    }

    data class Event(val date: LocalDate, val event: CalendarEvent) : AgendaRow {
        override val key = "event_${date}_${event.id}"
    }

    data object Now : AgendaRow {
        override val key = "now"
    }

    data class Empty(val date: LocalDate) : AgendaRow {
        override val key = "empty_$date"
    }
}

/**
 * Upcoming events grouped by day, starting today.
 *
 * @param scrollToDate when [scrollRequest] changes, the list scrolls to this day (or the
 * first day after it that has events).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AgendaView(
    eventsByDay: Map<LocalDate, List<CalendarEvent>>,
    is24HourFormat: Boolean,
    onAddEventClick: (LocalDate) -> Unit,
    onEventClick: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    scrollToDate: LocalDate? = null,
    scrollRequest: Int = 0,
) {
    val now by rememberNow()
    val today = now.toLocalDate()
    val rows = remember(eventsByDay, now) { buildAgendaRows(eventsByDay, now) }
    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm a")
    }
    val startFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm\na")
    }

    LaunchedEffect(scrollRequest) {
        val target = scrollToDate ?: return@LaunchedEffect
        val index = rows.indexOfFirst { it is AgendaRow.Header && !it.date.isBefore(target) }
        if (index >= 0) state.animateScrollToItem(index)
    }

    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp) // Leave space for bottom navigation
    ) {
        rows.forEach { row ->
            when (row) {
                is AgendaRow.Header -> stickyHeader(key = row.key) {
                    AgendaDateHeader(date = row.date, isToday = row.date == today)
                }

                is AgendaRow.UpNext -> item(key = row.key) {
                    val event = row.event
                    val details = "${event.startTime.format(timeFormatter)} – ${event.endTime.format(timeFormatter)}" +
                        if (event.location.isNotBlank()) " · ${event.location}" else ""
                    ZapedUpNextCard(
                        subtitle = upNextSubtitle(event, now),
                        title = event.title,
                        details = details,
                        barColor = event.eventCategoryColor().bar,
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clickable { onEventClick(event) }
                    )
                }

                is AgendaRow.Event -> item(key = row.key) {
                    val event = row.event
                    val zc = LocalZapedColors.current
                    val timeRange = if (event.isAllDay) {
                        "All day"
                    } else {
                        "${event.startTime.format(timeFormatter)} – ${event.endTime.format(timeFormatter)}"
                    }
                    Row(
                        modifier = Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .clickable { onEventClick(event) }
                            .padding(horizontal = 16.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = when {
                                event.isAllDay -> "All day"
                                // Started on an earlier day: show it as running, not a stale time.
                                event.startTime.toLocalDate().isBefore(row.date) -> "Ongoing"
                                else -> event.startTime.format(startFormatter)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = zc.textSoft400,
                            modifier = Modifier
                                .width(48.dp)
                                .padding(top = 8.dp),
                            textAlign = TextAlign.End,
                            lineHeight = 14.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        ZapedEventBlock(
                            title = event.title,
                            timeRange = timeRange,
                            categoryColor = event.eventCategoryColor(),
                            state = if (event.endTime.isAfter(now)) ZapedEventState.DEFAULT else ZapedEventState.PAST,
                            modifier = Modifier.weight(1f),
                            isShort = false
                        )
                    }
                }

                AgendaRow.Now -> item(key = row.key) {
                    NowIndicator(modifier = Modifier.animateItem())
                }

                is AgendaRow.Empty -> item(key = row.key) {
                    AgendaEmptyDayState(
                        onAddClick = { onAddEventClick(row.date) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

/**
 * Flattens the days into rows. Today is always listed (with the now-line and an empty
 * state when it has no events) so the agenda never opens blank.
 */
private fun buildAgendaRows(
    eventsByDay: Map<LocalDate, List<CalendarEvent>>,
    now: LocalDateTime,
): List<AgendaRow> {
    val today = now.toLocalDate()
    val days = (eventsByDay.keys + today).filter { !it.isBefore(today) }.sorted()
    val rows = mutableListOf<AgendaRow>()
    for (date in days) {
        val events = eventsByDay[date].orEmpty()
            .sortedWith(compareByDescending<CalendarEvent> { it.isAllDay }.thenBy { it.startTime })
        rows += AgendaRow.Header(date)
        if (date != today) {
            events.forEach { rows += AgendaRow.Event(date, it) }
            continue
        }
        selectUpNextEvent(events, now)?.let { rows += AgendaRow.UpNext(it) }
        if (events.isEmpty()) {
            rows += AgendaRow.Now
            rows += AgendaRow.Empty(date)
        } else {
            var nowInserted = false
            for (event in events) {
                if (!nowInserted && !event.isAllDay && event.startTime.isAfter(now)) {
                    rows += AgendaRow.Now
                    nowInserted = true
                }
                rows += AgendaRow.Event(date, event)
            }
            if (!nowInserted) rows += AgendaRow.Now
        }
    }
    return rows
}

private fun upNextSubtitle(event: CalendarEvent, now: LocalDateTime): String {
    val minutesUntil = Duration.between(now, event.startTime).toMinutes()
    return when {
        minutesUntil <= 0 -> "Happening now"
        minutesUntil < 60 -> "Up next · in ${minutesUntil}m"
        minutesUntil % 60 == 0L -> "Up next · in ${minutesUntil / 60}h"
        else -> "Up next · in ${minutesUntil / 60}h ${minutesUntil % 60}m"
    }
}

@Composable
private fun AgendaDateHeader(date: LocalDate, isToday: Boolean) {
    val zapedColors = LocalZapedColors.current
    val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(zapedColors.bgWhite0)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .then(if (isToday) Modifier.background(zapedColors.primaryBase) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = dayOfWeek,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) zapedColors.textOnAccent else zapedColors.textSub600,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isToday) zapedColors.textOnAccent else zapedColors.textStrong950,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AgendaEmptyDayState(onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    val zapedColors = LocalZapedColors.current
    Row(
        modifier = modifier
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
            Text("+ Add event", color = zapedColors.primaryBase)
        }
    }
}

@Composable
private fun NowIndicator(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Space matching the left time column offset (48dp time + 12dp space = 60dp)
        Box(modifier = Modifier.width(60.dp))
        ZapedCurrentTimeIndicator(modifier = Modifier.weight(1f))
    }
}
