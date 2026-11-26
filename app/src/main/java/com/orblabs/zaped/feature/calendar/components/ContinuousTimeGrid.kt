package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.ZapedEventState
import com.orblabs.zaped.components.drawZapedCurrentTimeIndicator
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.eventCategoryColor
import com.orblabs.zaped.feature.calendar.PENDING_EVENT_ID_PREFIX
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.feature.calendar.model.PositionedCalendarEvent
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import com.orblabs.zaped.theme.Sub2xs
import com.orblabs.zaped.theme.ZapedCategoryColor
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlinx.coroutines.launch

/** Prefix of the id given to the not-yet-saved event shown while creating one. */
const val DRAFT_EVENT_ID_PREFIX = "draft_"

private val HeaderHeight = 72.dp
private val TimeAxisWidth = 56.dp
/** Room under the last hour so it isn't hidden behind the floating bottom bar. */
private val BottomInset = 120.dp

private const val MIN_VISIBLE_DAYS = 1f
private const val MAX_VISIBLE_DAYS = 7f
private const val MIN_HOUR_HEIGHT = 40f
private const val MAX_HOUR_HEIGHT = 120f
/** Selecting a date further away than this jumps instead of scrolling through every day. */
private const val MAX_ANIMATED_JUMP_PAGES = 10

/** Columns narrower than this get a title-only event block (the week view on phones). */
private val CompactEventWidth = 64.dp

private fun visibleDaysFor(mode: CalendarViewMode): Float = when (mode) {
    CalendarViewMode.DAY_1 -> 1f
    CalendarViewMode.DAYS_7 -> 7f
    else -> 3f
}

private fun hourHeightFor(mode: CalendarViewMode): Float = when (mode) {
    CalendarViewMode.DAY_1 -> 100f
    CalendarViewMode.DAYS_7 -> 56f
    else -> 72f
}

private fun pagesPerFling(mode: CalendarViewMode): Int = when (mode) {
    CalendarViewMode.DAY_1 -> 1
    CalendarViewMode.DAYS_7 -> 7
    else -> 3
}

/** Pinch settles on whichever mode's width is nearest. */
private fun nearestMode(visibleDays: Float): CalendarViewMode = when {
    visibleDays < 2f -> CalendarViewMode.DAY_1
    visibleDays < 5f -> CalendarViewMode.DAYS_3
    else -> CalendarViewMode.DAYS_7
}

private val FirstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek

private fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(FirstDayOfWeek))

private fun <T> zoomSpring() = spring<T>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/**
 * Day/3-day time grid: one infinite horizontal pager of day columns with a shared vertical
 * scroll. Pinching morphs between 1 and 3 days and snaps to the nearest mode on release.
 *
 * @param jumpRequest bump to scroll to [selectedDate] even when it hasn't changed (e.g. the
 * user picked the already-selected date after swiping away from it).
 */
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
    scrollState: ScrollState = rememberScrollState(),
    jumpRequest: Int = 0,
) {
    val zapedColors = LocalZapedColors.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val now by rememberNow()

    val currentModeState by rememberUpdatedState(currentMode)
    val selectedDateState by rememberUpdatedState(selectedDate)
    val onModeChangeState by rememberUpdatedState(onModeChange)
    val onDateSelectedState by rememberUpdatedState(onDateSelected)
    val onVisibleDateChangedState by rememberUpdatedState(onVisibleDateChanged)

    // Animatables for continuous pinch-to-zoom morphing
    val visibleDaysAnim = remember { Animatable(visibleDaysFor(currentMode)) }
    val hourHeightAnim = remember { Animatable(hourHeightFor(currentMode)) }

    LaunchedEffect(currentMode) {
        launch { visibleDaysAnim.animateTo(visibleDaysFor(currentMode), zoomSpring()) }
        launch { hourHeightAnim.animateTo(hourHeightFor(currentMode), zoomSpring()) }
    }

    // Keep the time in the middle of the viewport fixed while the hour height changes,
    // so zooming doesn't make the content slide away.
    LaunchedEffect(scrollState) {
        var previous = hourHeightAnim.value
        snapshotFlow { hourHeightAnim.value }.collect { height ->
            if (previous > 0f && height != previous) {
                val half = scrollState.viewportSize / 2f
                val target = (scrollState.value + half) * (height / previous) - half
                scrollState.dispatchRawDelta(target - scrollState.value)
            }
            previous = height
        }
    }

    // Open on the current time (a little above it), once the content can scroll.
    var didInitialScroll by remember { mutableStateOf(false) }
    LaunchedEffect(scrollState.maxValue > 0) {
        if (didInitialScroll || scrollState.maxValue <= 0) return@LaunchedEffect
        didInitialScroll = true
        if (scrollState.value == 0) {
            val hourPx = with(density) { hourHeightAnim.value.dp.toPx() }
            val nowTime = LocalTime.now()
            val target = ((nowTime.hour + nowTime.minute / 60f) - 1.5f) * hourPx
            scrollState.scrollTo(target.toInt().coerceAtLeast(0))
        }
    }

    val anchorDate = remember { selectedDate }
    val initialPage = Int.MAX_VALUE / 2
    val pagerState = rememberPagerState(initialPage = initialPage) { Int.MAX_VALUE }
    fun dateForPage(page: Int): LocalDate = anchorDate.plusDays((page - initialPage).toLong())
    fun pageFor(date: LocalDate): Int = initialPage + ChronoUnit.DAYS.between(anchorDate, date).toInt()

    // Report the leftmost settled day (drives the top bar title). In day view the visible
    // day *is* the selection, so swiping moves it along.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val date = dateForPage(page)
            onVisibleDateChangedState(date)
            when (currentModeState) {
                CalendarViewMode.DAY_1 -> if (date != selectedDateState) onDateSelectedState(date)
                // A week view always shows whole weeks: a drag that stopped mid-week
                // settles onto the nearest week start.
                CalendarViewMode.DAYS_7 -> {
                    val start = weekStart(date)
                    val daysIn = ChronoUnit.DAYS.between(start, date).toInt()
                    if (daysIn != 0) {
                        val target = if (daysIn <= 3) start else start.plusDays(7)
                        pagerState.animateScrollToPage(pageFor(target))
                    }
                }
                else -> Unit
            }
        }
    }

    // Entering the week view lines the grid up with the start of the week.
    LaunchedEffect(currentMode) {
        if (currentMode != CalendarViewMode.DAYS_7) return@LaunchedEffect
        val target = pageFor(weekStart(dateForPage(pagerState.currentPage)))
        if (target != pagerState.currentPage) pagerState.animateScrollToPage(target)
    }

    // Bring the selected date into view, but only if it isn't on screen already: changing
    // mode or tapping a visible day shouldn't yank the pager around.
    LaunchedEffect(selectedDate, jumpRequest) {
        val selectedPage = pageFor(selectedDate)
        val first = pagerState.currentPage
        val visibleCount = ceil(visibleDaysAnim.targetValue).toInt().coerceAtLeast(1)
        if (selectedPage in first until first + visibleCount) return@LaunchedEffect
        // In the week view, bring in the whole week containing the date.
        val target = if (currentModeState == CalendarViewMode.DAYS_7) pageFor(weekStart(selectedDate)) else selectedPage
        if (abs(target - first) > MAX_ANIMATED_JUMP_PAGES) {
            pagerState.scrollToPage(target)
        } else {
            pagerState.animateScrollToPage(target)
        }
    }

    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm a")
    }

    Row(modifier = modifier.fillMaxSize()) {
        // FIXED TIME AXIS COLUMN
        Column(modifier = Modifier.width(TimeAxisWidth).fillMaxHeight()) {
            Spacer(modifier = Modifier.height(HeaderHeight))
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
                    // Two-finger pinch. Handled in the Initial pass and consumed, so the pager
                    // and the vertical scroll don't also move while zooming.
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        var zoomed = false
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.count { it.pressed } >= 2) {
                                val zoom = event.calculateZoom()
                                if (zoom != 1f) {
                                    zoomed = true
                                    val newDays = (visibleDaysAnim.value / zoom)
                                        .coerceIn(MIN_VISIBLE_DAYS, MAX_VISIBLE_DAYS)
                                    val newHeight = (hourHeightAnim.value * zoom)
                                        .coerceIn(MIN_HOUR_HEIGHT, MAX_HOUR_HEIGHT)
                                    coroutineScope.launch { visibleDaysAnim.snapTo(newDays) }
                                    coroutineScope.launch { hourHeightAnim.snapTo(newHeight) }
                                }
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } while (event.changes.any { it.pressed })

                        if (zoomed) {
                            // Settle on the nearest mode. Animate explicitly: if the mode
                            // doesn't change, nothing else would snap the zoom back.
                            val closest = nearestMode(visibleDaysAnim.value)
                            coroutineScope.launch { visibleDaysAnim.animateTo(visibleDaysFor(closest), zoomSpring()) }
                            coroutineScope.launch { hourHeightAnim.animateTo(hourHeightFor(closest), zoomSpring()) }
                            if (closest != currentModeState) onModeChangeState(closest)
                        }
                    }
                }
        ) {
            val maxW = constraints.maxWidth
            val dayWidthPx = if (maxW > 0) maxW / visibleDaysAnim.value else 1f
            val dayWidthDp = with(density) { dayWidthPx.toDp() }
            val hourHeightDp = hourHeightAnim.value.dp
            val pagesPerFling = pagesPerFling(currentMode)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(dayWidthDp),
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    pagerSnapDistance = PagerSnapDistance.atMost(pagesPerFling),
                ),
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val date = dateForPage(page)
                val isSelected = date == selectedDate
                val isToday = date == now.toLocalDate()
                val dayEvents = eventsByDay[date] ?: emptyList()

                Column(modifier = Modifier.fillMaxSize()) {
                    DayHeader(
                        date = date,
                        isSelected = isSelected,
                        isToday = isToday,
                        onClick = { onDateSelected(date) },
                    )

                    // Day column (scrolls together with the time axis)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .drawBehind {
                                val hourHeightPx = hourHeightDp.toPx()
                                for (hour in 0..24) {
                                    val y = hour * hourHeightPx
                                    drawLine(
                                        color = zapedColors.strokeSoft200,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1f
                                    )
                                }
                                drawLine(
                                    color = zapedColors.strokeSoft200,
                                    start = Offset(size.width, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1f
                                )
                            }
                            .pointerInput(date) {
                                detectTapGestures { offset ->
                                    val hours = offset.y / hourHeightAnim.value.dp.toPx()
                                    if (hours >= 24f) return@detectTapGestures
                                    val hour = hours.toInt().coerceIn(0, 23)
                                    val minute = if (hours - hour >= 0.5f) 30 else 0
                                    onTimeSlotClick(date, LocalTime.of(hour, minute))
                                }
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(hourHeightDp * 24 + BottomInset)) {
                            val dayStart = date.atStartOfDay()
                            val dayEnd = dayStart.plusDays(1)
                            dayEvents.forEach { positionedEvent ->
                                val event = positionedEvent.event
                                // Clip to this day so events crossing midnight sit right on both days.
                                val segmentStart = if (event.startTime.isAfter(dayStart)) event.startTime else dayStart
                                val segmentEnd = if (event.endTime.isBefore(dayEnd)) event.endTime else dayEnd
                                val startMinutes = Duration.between(dayStart, segmentStart).toMinutes()
                                val durationMinutes = maxOf(Duration.between(segmentStart, segmentEnd).toMinutes(), 15L)

                                val topOffset = hourHeightDp * (startMinutes / 60f)
                                val height = hourHeightDp * (durationMinutes / 60f)
                                val eventWidth = dayWidthDp / positionedEvent.totalColumns.toFloat()
                                val startOffset = eventWidth * positionedEvent.columnIndex.toFloat()

                                val isDraft = event.id.startsWith(DRAFT_EVENT_ID_PREFIX)
                                val isPending = event.id.startsWith(PENDING_EVENT_ID_PREFIX)
                                val state = when {
                                    // An existing event being edited previews as selected, not as a draft.
                                    event.id.startsWith("${DRAFT_EVENT_ID_PREFIX}edit_") -> ZapedEventState.SELECTED
                                    isDraft -> ZapedEventState.DRAFT
                                    !event.endTime.isAfter(now) -> ZapedEventState.PAST
                                    else -> ZapedEventState.DEFAULT
                                }

                                val blockModifier = Modifier
                                    .offset(x = startOffset, y = topOffset)
                                    .width(eventWidth)
                                    .height(height)
                                    .padding(end = 2.dp, bottom = 2.dp)
                                    .clip(RoundedCornerShape(RadiusButton))
                                    .clickable(enabled = !isDraft && !isPending) { onEventClick(event) }
                                if (eventWidth < CompactEventWidth) {
                                    CompactEventBlock(
                                        title = event.title.ifBlank { "New event" },
                                        categoryColor = event.eventCategoryColor(),
                                        state = state,
                                        modifier = blockModifier,
                                    )
                                } else {
                                    ZapedEventBlock(
                                        title = event.title.ifBlank { "New event" },
                                        timeRange = "${event.startTime.format(timeFormatter)} – ${event.endTime.format(timeFormatter)}",
                                        categoryColor = event.eventCategoryColor(),
                                        state = state,
                                        modifier = blockModifier,
                                        isShort = height < 50.dp
                                    )
                                }
                            }

                            if (isToday) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val minutes = now.hour * 60 + now.minute
                                    drawZapedCurrentTimeIndicator(
                                        startX = 6.dp.toPx(),
                                        endX = size.width,
                                        y = minutes / 60f * hourHeightDp.toPx()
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

/**
 * Title-only block for narrow columns: a thin colour bar and as much of the title as fits,
 * wrapping instead of truncating to a few letters.
 */
@Composable
private fun CompactEventBlock(
    title: String,
    categoryColor: ZapedCategoryColor,
    state: ZapedEventState,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val isDraft = state == ZapedEventState.DRAFT
    val background = if (isDraft) zapedColors.aiLighter else categoryColor.bg
    val bar = if (isDraft) zapedColors.aiBase else categoryColor.bar
    val outlined = state == ZapedEventState.SELECTED || isDraft
    Box(
        modifier = modifier
            .alpha(if (state == ZapedEventState.PAST) 0.55f else 1f)
            .background(background)
            .then(if (outlined) Modifier.border(1.dp, bar, RoundedCornerShape(RadiusButton)) else Modifier)
            .drawBehind {
                drawRect(color = bar, size = size.copy(width = 2.dp.toPx()))
            }
            .padding(start = 5.dp, end = 2.dp, top = 3.dp),
    ) {
        Text(
            text = title,
            style = Sub2xs,
            color = if (isDraft) zapedColors.aiFg else categoryColor.fg,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun DayHeader(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
) {
    val zapedColors = LocalZapedColors.current
    val circleColor by animateColorAsState(
        targetValue = if (isSelected) zapedColors.primaryBase else Color.Transparent,
        label = "dayHeaderCircle",
    )
    val numberColor by animateColorAsState(
        targetValue = when {
            isSelected -> zapedColors.textOnAccent
            isToday -> zapedColors.primaryBase
            else -> zapedColors.textStrong950
        },
        label = "dayHeaderNumber",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(HeaderHeight)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected || isToday) zapedColors.primaryBase else zapedColors.textSub600,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = numberColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TimeAxis(
    is24HourFormat: Boolean,
    hourHeight: Dp,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = BottomInset
) {
    val formatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h a")
    }
    val zapedColors = LocalZapedColors.current

    Layout(
        content = {
            for (hour in 0..23) {
                Text(
                    text = LocalTime.of(hour, 0).format(formatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = zapedColors.textSub600,
                    textAlign = TextAlign.End,
                    maxLines = 1,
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
            placeables.forEachIndexed { hour, placeable ->
                // Labels are centred on their hour line; midnight sits flush at the top.
                val y = if (hour == 0) 0f else hour * hourHeightPx - placeable.height / 2f
                placeable.place(x = 0, y = y.toInt())
            }
        }
    }
}
