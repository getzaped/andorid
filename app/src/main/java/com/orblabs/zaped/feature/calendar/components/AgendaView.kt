package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.R
import com.orblabs.zaped.components.ZapedCurrentTimeIndicator
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.eventCategoryColor
import com.orblabs.zaped.data.model.selectUpNextEvent
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.RadiusCheck
import com.orblabs.zaped.theme.Sub2xs
import com.orblabs.zaped.theme.ZapedTheme
import com.orblabs.zaped.theme.ZapedTypography
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private const val RESPONSE_DECLINED = "DECLINED"
private const val RESPONSE_TENTATIVE = "TENTATIVE"
private const val RESPONSE_NEEDS_ACTION = "NEEDS_ACTION"

private val DateColumnWidth = 52.dp

/** One line of the schedule; [key] is stable so the list can animate changes. */
private sealed interface ScheduleRow {
    val key: String

    /** The day this row stands for, used for the top bar month and jumping to a date. */
    val date: LocalDate

    data class Month(val month: YearMonth) : ScheduleRow {
        override val key = "month_$month"
        override val date: LocalDate = month.atDay(1)
    }

    data class Day(val day: LocalDate, val events: List<CalendarEvent>) : ScheduleRow {
        override val key = "day_$day"
        override val date = day
    }

    data class End(val lastDay: LocalDate) : ScheduleRow {
        override val key = "end"
        override val date = lastDay
    }
}

/**
 * The schedule: days with events from today to [endDate], each with its date in a sticky
 * left column. Only days with events are listed (plus today); the next (or current) event
 * today is highlighted, and the list ends with a note saying how far it reaches.
 *
 * @param scrollToDate when [scrollRequest] changes, the list scrolls to this day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaView(
    eventsByDay: Map<LocalDate, List<CalendarEvent>>,
    is24HourFormat: Boolean,
    onAddEventClick: (LocalDate) -> Unit,
    onEventClick: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    endDate: LocalDate = LocalDate.now().plusDays(61),
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    hasConnectedCalendars: Boolean = true,
    onGoToIntegrations: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onVisibleDateChanged: (LocalDate) -> Unit = {},
    scrollToDate: LocalDate? = null,
    scrollRequest: Int = 0,
) {
    val now by rememberNow()
    val today = now.toLocalDate()
    val rows = remember(eventsByDay, today, endDate) { buildScheduleRows(eventsByDay, today, endDate) }
    val upNext = remember(eventsByDay, now) {
        selectUpNextEvent(eventsByDay[today].orEmpty(), now)
    }
    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm a")
    }
    val scope = rememberCoroutineScope()
    val currentRows by rememberUpdatedState(rows)
    val onVisibleDateChangedState by rememberUpdatedState(onVisibleDateChanged)

    // The top bar shows the month of the first visible day.
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex }.collect { index ->
            currentRows.getOrNull(index)?.let { onVisibleDateChangedState(it.date) }
        }
    }

    LaunchedEffect(scrollRequest) {
        val target = scrollToDate ?: return@LaunchedEffect
        // The picked day, or the next day that has events.
        val index = rows.indexOfFirst { row -> !row.date.isBefore(target) }
        // Past the end of the schedule: show the "Showing events through …" note.
        state.animateScrollToItem(if (index >= 0) index else rows.lastIndex)
    }

    // Today is the first row, so being scrolled past it means "away from today".
    val showTodayPill by remember { derivedStateOf { state.firstVisibleItemIndex > 0 } }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        if (!hasConnectedCalendars) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(id = com.orblabs.zaped.theme.R.drawable.zaped_logo_monochrome),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp),
                )
                Text(
                    text = "No calendars connected",
                    style = ZapedTypography.titleMedium,
                    color = LocalZapedColors.current.textStrong950,
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onGoToIntegrations) {
                    Text(text = "Go to Integrations", color = LocalZapedColors.current.primaryBase)
                }
            }
        } else if (isLoading && eventsByDay.isEmpty()) {
            ScheduleSkeleton()
        } else {
            LazyColumn(
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 120.dp) // clear the bottom bar
            ) {
                rows.forEachIndexed { index, row ->
                    item(key = row.key) {
                        val itemModifier = Modifier.animateItem()
                        when (row) {
                            is ScheduleRow.Month -> MonthDivider(row.month, itemModifier)
                            is ScheduleRow.End -> null
                            is ScheduleRow.Day -> DayRow(
                                day = row.day,
                                events = row.events,
                                isToday = row.day == today,
                                now = now,
                                upNext = upNext,
                                timeFormatter = timeFormatter,
                                listState = state,
                                itemIndex = index,
                                onEventClick = onEventClick,
                                onAddEventClick = { onAddEventClick(row.day) },
                                modifier = itemModifier,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showTodayPill && !isLoading,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
        ) {
            TodayPill(
                onClick = {
                    scope.launch {
                        // Long jumps first snap close, so the animation stays short.
                        if (state.firstVisibleItemIndex > 12) state.scrollToItem(6)
                        state.animateScrollToItem(0)
                    }
                }
            )
        }
    }
}

/**
 * Today and every day with events through [endDate], with a month heading where a new
 * month's first event appears.
 */
private fun buildScheduleRows(
    eventsByDay: Map<LocalDate, List<CalendarEvent>>,
    today: LocalDate,
    endDate: LocalDate,
): List<ScheduleRow> {
    val lastEventDay = eventsByDay.keys.maxOrNull()
    val lastDay: LocalDate = if (lastEventDay != null && lastEventDay.isAfter(endDate)) lastEventDay else endDate
    // Today, then only days that have events: empty days and months aren't listed at all.
    val days = (eventsByDay.filterValues { it.isNotEmpty() }.keys + today)
        .filter { !it.isBefore(today) && !it.isAfter(lastDay) }
        .sorted()
    val rows = mutableListOf<ScheduleRow>()
    var month = YearMonth.from(today)
    for (day in days) {
        val dayMonth = YearMonth.from(day)
        // A month heading only where that month's first event appears.
        if (dayMonth != month) {
            rows += ScheduleRow.Month(dayMonth)
            month = dayMonth
        }
        rows += ScheduleRow.Day(day, eventsByDay[day].orEmpty().sortedBy { it.startTime })
    }
    rows += ScheduleRow.End(lastDay)
    return rows
}

@Composable
private fun DayRow(
    day: LocalDate,
    events: List<CalendarEvent>,
    isToday: Boolean,
    now: LocalDateTime,
    upNext: CalendarEvent?,
    timeFormatter: DateTimeFormatter,
    listState: LazyListState,
    itemIndex: Int,
    onEventClick: (CalendarEvent) -> Unit,
    onAddEventClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    var labelHeight by remember { mutableIntStateOf(0) }
    // All-day events are left out of the schedule upstream; guard here too.
    val timed = events.filterNot { it.isAllDay }
    // The now-line sits before the first event that hasn't started yet.
    val nowLineBefore = if (isToday) timed.indexOfFirst { it.startTime.isAfter(now) } else -1

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
    ) {
        DateLabel(
            day = day,
            isToday = isToday,
            modifier = Modifier
                .width(DateColumnWidth)
                .onSizeChanged { labelHeight = it.height }
                // Sticky: while this day is scrolling off the top, keep its date pinned to
                // the top of the list until the day's last event pushes it away. Read in the
                // layout phase, so scrolling doesn't recompose.
                .offset {
                    if (listState.firstVisibleItemIndex != itemIndex) return@offset IntOffset.Zero
                    val itemSize = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.index == itemIndex }?.size ?: return@offset IntOffset.Zero
                    val maxShift = (itemSize - labelHeight).coerceAtLeast(0)
                    IntOffset(0, listState.firstVisibleItemScrollOffset.coerceAtMost(maxShift))
                },
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (timed.isEmpty()) {
                if (isToday) NowLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "No events today",
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onAddEventClick, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text("+ Add event", color = zapedColors.primaryBase)
                    }
                }
            }
            timed.forEachIndexed { index, event ->
                if (index == nowLineBefore) NowLine()
                ScheduleEventCard(
                    event = event,
                    day = day,
                    now = now,
                    highlighted = event.id == upNext?.id,
                    timeFormatter = timeFormatter,
                    onClick = { onEventClick(event) },
                )
            }
            if (isToday && timed.isNotEmpty() && nowLineBefore == -1) NowLine()
        }
    }
}

@Composable
private fun DateLabel(day: LocalDate, isToday: Boolean, modifier: Modifier = Modifier) {
    val zapedColors = LocalZapedColors.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
            style = ZapedTypography.labelSmall,
            color = if (isToday) zapedColors.primaryBase else zapedColors.textSub600,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .then(if (isToday) Modifier.background(zapedColors.primaryBase) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.dayOfMonth.toString(),
                style = ZapedTypography.titleMedium,
                color = if (isToday) zapedColors.textOnAccent else zapedColors.textStrong950,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

/**
 * A timed event. The highlighted one (today's current or next event) gets an outline and a
 * "Now" / "in 25m" tag; declined invites are struck through, unanswered and tentative ones
 * are softened.
 */
@Composable
private fun ScheduleEventCard(
    event: CalendarEvent,
    day: LocalDate,
    now: LocalDateTime,
    highlighted: Boolean,
    timeFormatter: DateTimeFormatter,
    onClick: () -> Unit,
) {
    val zapedColors = LocalZapedColors.current
    val colors = event.eventCategoryColor()
    val shape = RoundedCornerShape(RadiusButton)
    val declined = event.responseStatus == RESPONSE_DECLINED
    val inProgress = !event.startTime.isAfter(now) && event.endTime.isAfter(now)
    val isPast = !event.endTime.isAfter(now)
    val alpha = when {
        declined -> 0.5f
        isPast -> 0.55f
        event.responseStatus == RESPONSE_TENTATIVE || event.responseStatus == RESPONSE_NEEDS_ACTION -> 0.8f
        else -> 1f
    }
    val tag = when {
        inProgress -> "Now"
        highlighted -> startsInLabel(now, event.startTime)
        else -> null
    }
    val timeText = when {
        // Started on an earlier day: show when it ends rather than a stale start.
        event.startTime.toLocalDate().isBefore(day) -> "Until ${event.endTime.format(timeFormatter)}"
        else -> "${event.startTime.format(timeFormatter)} – ${event.endTime.format(timeFormatter)}"
    }
    val subtitle = buildString {
        if (event.responseStatus == RESPONSE_NEEDS_ACTION) append("Invitation · ")
        append(timeText)
        if (event.location.isNotBlank()) append(" · ").append(event.location)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .clip(shape)
            .background(colors.bg)
            .then(if (highlighted) Modifier.border(1.5.dp, colors.bar, shape) else Modifier)
            .clickable(onClick = onClick)
            .height(IntrinsicSize.Min)
            .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(RadiusCheck))
                .background(colors.bar)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                style = ZapedTypography.labelMedium,
                color = colors.fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (declined) TextDecoration.LineThrough else null,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = Sub2xs,
                color = colors.fg.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!event.conferenceUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = VideoIcon,
                contentDescription = "Has video call",
                tint = colors.fg.copy(alpha = 0.72f),
                modifier = Modifier.size(16.dp),
            )
        }
        if (tag != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.bar)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(text = tag, style = Sub2xs, color = zapedColors.textOnAccent, maxLines = 1)
            }
        }
    }
}

private fun startsInLabel(now: LocalDateTime, start: LocalDateTime): String {
    val minutes = Duration.between(now, start).toMinutes().coerceAtLeast(1)
    return when {
        minutes < 60 -> "in ${minutes}m"
        minutes % 60 == 0L -> "in ${minutes / 60}h"
        else -> "in ${minutes / 60}h ${minutes % 60}m"
    }
}

@Composable
private fun NowLine() {
    ZapedCurrentTimeIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp))
}

@Composable
private fun MonthDivider(month: YearMonth, modifier: Modifier = Modifier) {
    val zapedColors = LocalZapedColors.current
    val formatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }
    Text(
        text = month.format(formatter),
        style = ZapedTypography.titleSmall,
        color = zapedColors.textStrong950,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun EndRow(lastDay: LocalDate, modifier: Modifier = Modifier) {
    val zapedColors = LocalZapedColors.current
    val formatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    Text(
        text = "Showing events through ${lastDay.format(formatter)}",
        style = ZapedTypography.bodySmall,
        color = zapedColors.textSoft400,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun TodayPill(onClick: () -> Unit) {
    val zapedColors = LocalZapedColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = zapedColors.bgWhite0,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, zapedColors.strokeSoft200),
    ) {
        Text(
            text = "↑ Today",
            style = ZapedTypography.labelMedium,
            color = zapedColors.textStrong950,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

/** Placeholder rows for the first load, so the list doesn't open on a misleading "no events". */
@Composable
private fun ScheduleSkeleton() {
    val zapedColors = LocalZapedColors.current
    val transition = rememberInfiniteTransition(label = "scheduleSkeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "scheduleSkeletonPulse",
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 10.dp).alpha(pulse),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        repeat(4) { index ->
            Row(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp)) {
                Column(
                    modifier = Modifier.width(DateColumnWidth),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(width = 24.dp, height = 8.dp).clip(CircleShape).background(zapedColors.bgSoft200))
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.size(30.dp).clip(CircleShape).background(zapedColors.bgSoft200))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(if (index % 2 == 0) 2 else 1) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(RadiusButton))
                                .background(zapedColors.bgWeak50)
                        )
                    }
                }
            }
        }
    }
}

private val VideoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Video", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(5f, 6f); lineTo(14f, 6f); quadTo(16f, 6f, 16f, 8f); lineTo(16f, 16f); quadTo(16f, 18f, 14f, 18f)
            lineTo(5f, 18f); quadTo(3f, 18f, 3f, 16f); lineTo(3f, 8f); quadTo(3f, 6f, 5f, 6f); close()
            moveTo(16f, 10.5f); lineTo(21f, 7.5f); lineTo(21f, 16.5f); lineTo(16f, 13.5f)
        }
    }.build()
}

@Composable
@Preview(showBackground = true)
private fun AgendaViewPreview() {
    ZapedTheme {
        val today = LocalDate.now()
        val mockEvents = mapOf(
            today to listOf(
                CalendarEvent(
                    id = "1",
                    title = "Team Standup",
                    startTime = today.atTime(10, 0),
                    endTime = today.atTime(10, 30),
                ),
                CalendarEvent(
                    id = "2",
                    title = "Design Sync",
                    startTime = today.atTime(14, 0),
                    endTime = today.atTime(15, 0),
                )
            ),
            today.plusDays(1) to listOf(
                CalendarEvent(
                    id = "3",
                    title = "Project Planning",
                    startTime = today.plusDays(1).atTime(11, 0),
                    endTime = today.plusDays(1).atTime(12, 30),
                )
            )
        )

        AgendaView(
            eventsByDay = mockEvents,
            is24HourFormat = false,
            onAddEventClick = {},
            onEventClick = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun AgendaViewEmptyPreview() {
    ZapedTheme {
        AgendaView(
            eventsByDay = emptyMap(),
            is24HourFormat = false,
            onAddEventClick = {},
            onEventClick = {},
            hasConnectedCalendars = false,
        )
    }
}
