package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Represents a single date item in the navigation strip. */
data class DateStripItem(
    val date: LocalDate,
    val isEnabled: Boolean,
)

/** Helper function to generate date strip items based on view mode. */
fun generateDateItems(
    selectedDate: LocalDate,
    viewMode: CalendarViewMode,
    today: LocalDate = LocalDate.now(),
): List<DateStripItem> {
    val dates = when (viewMode) {
        CalendarViewMode.DAY_1 -> {
            (-3L..3L).map { selectedDate.plusDays(it) }
        }
        CalendarViewMode.DAYS_3 -> {
            (0L..2L).map { selectedDate.plusDays(it) }
        }
        CalendarViewMode.DAYS_7 -> {
            (0L..6L).map { selectedDate.plusDays(it) }
        }
        CalendarViewMode.SCHEDULED -> emptyList()
    }

    val maxAllowedDate = today.plusDays(3)

    return dates.map { date ->
        val enabled = if (viewMode == CalendarViewMode.DAY_1) {
            !date.isAfter(maxAllowedDate)
        } else {
            true
        }
        DateStripItem(date = date, isEnabled = enabled)
    }
}

/**
 * Adaptive date navigation strip displaying a horizontal strip of dates.
 * Hidden automatically when in [CalendarViewMode.SCHEDULED] mode.
 *
 * @param selectedDate Currently selected date.
 * @param viewMode Active [CalendarViewMode] ([CalendarViewMode.DAY_1] or [CalendarViewMode.DAYS_3]).
 * @param onDateSelected Callback invoked when a user taps an enabled date item.
 * @param modifier Optional modifier.
 * @param today Reference date for today (defaults to [LocalDate.now]).
 */
@Composable
fun DateNavigationStrip(
    selectedDate: LocalDate,
    viewMode: CalendarViewMode,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    windowAnchor: LocalDate = selectedDate,
    onShiftWindow: (Int) -> Unit = {},
) {
    if (viewMode == CalendarViewMode.SCHEDULED) return

    val dateItems = generateDateItems(windowAnchor, viewMode, today)

    if (viewMode == CalendarViewMode.DAYS_3) {
        // 3-Day view: three consecutive days starting at windowAnchor; swipe to shift window.
        var dragOffset by remember { mutableStateOf(0f) }
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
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
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Align with TimeGrid axis
            Box(modifier = Modifier.width(56.dp))
            
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                dateItems.forEach { item ->
                    Day3ItemCell(
                        dateItem = item,
                        isSelected = item.date == selectedDate,
                        today = today,
                        onClick = { onDateSelected(item.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    } else {
        // 1-Day view: centered 7-day strip with snap-scrolling
        val lazyListState = rememberLazyListState()
        val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = lazyListState)

        val selectedIndex = dateItems.indexOfFirst { it.date == selectedDate }
        LaunchedEffect(selectedDate, viewMode) {
            if (selectedIndex >= 0) {
                val targetIndex = (selectedIndex - 2).coerceAtLeast(0)
                lazyListState.animateScrollToItem(targetIndex)
            }
        }

        LazyRow(
            state = lazyListState,
            flingBehavior = snapFlingBehavior,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = modifier.fillMaxWidth(),
        ) {
            items(
                items = dateItems,
                key = { it.date.toString() },
            ) { item ->
                Day1ItemCell(
                    dateItem = item,
                    isSelected = item.date == selectedDate,
                    today = today,
                    onClick = { onDateSelected(item.date) },
                )
            }
        }
    }
}

/** Cell for 1-Day view (Picture 1 style): single-letter weekday + circular selection */
@Composable
private fun Day1ItemCell(
    dateItem: DateStripItem,
    isSelected: Boolean,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    val isPast = dateItem.date.isBefore(today)

    val dayTextColor = when {
        isSelected -> zapedColors.textOnAccent
        isPast -> zapedColors.textDisabled300
        else -> zapedColors.textStrong950
    }

    val weekdayTextColor = when {
        isPast -> zapedColors.textDisabled300
        else -> zapedColors.textSub600
    }

    val singleLetterWeekday = dateItem.date.dayOfWeek
        .getDisplayName(TextStyle.NARROW, Locale.getDefault())
        .uppercase()

    Column(
        modifier = modifier
            .padding(horizontal = 6.dp)
            .semantics {
                contentDescription = "${dateItem.date.dayOfWeek.name} ${dateItem.date.dayOfMonth}"
            }
            .clickable(
                enabled = dateItem.isEnabled,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = singleLetterWeekday,
            style = MaterialTheme.typography.labelMedium,
            color = weekdayTextColor,
            fontWeight = FontWeight.Medium,
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) zapedColors.primaryBase else androidx.compose.ui.graphics.Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = dateItem.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = dayTextColor,
                    fontWeight = if (isSelected || !isPast) FontWeight.Bold else FontWeight.Normal,
                )
            }
            if (dateItem.date == today) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(zapedColors.primaryBase)
                )
            } else {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(6.dp))
            }
        }
    }
}

/** Cell for 3-Day view (Picture 2 style): 3-letter weekday + blue weekday text when selected + circular selection */
@Composable
private fun Day3ItemCell(
    dateItem: DateStripItem,
    isSelected: Boolean,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    val weekdayTextColor = if (isSelected) zapedColors.primaryBase else zapedColors.textSub600
    val dayTextColor = if (isSelected) zapedColors.textOnAccent else zapedColors.textStrong950
    val isToday = dateItem.date == today

    val threeLetterWeekday = dateItem.date.dayOfWeek
        .getDisplayName(TextStyle.SHORT, Locale.getDefault())
        .uppercase()

    Column(
        modifier = modifier
            .semantics {
                contentDescription = "${dateItem.date.dayOfWeek.name} ${dateItem.date.dayOfMonth}"
            }
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = threeLetterWeekday,
            style = MaterialTheme.typography.labelMedium,
            color = weekdayTextColor,
            fontWeight = FontWeight.Bold,
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) zapedColors.primaryBase else androidx.compose.ui.graphics.Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = dateItem.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = dayTextColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (isToday) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(zapedColors.primaryBase)
                )
            } else {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(6.dp))
            }
        }
    }
}

@Preview(showBackground = true, name = "1-Day View")
@Composable
fun Day1NavigationStripPreview() {
    ZapedTheme {
        DateNavigationStrip(
            selectedDate = LocalDate.now(),
            viewMode = CalendarViewMode.DAY_1,
            onDateSelected = {},
        )
    }
}

@Preview(showBackground = true, name = "3-Day View")
@Composable
fun Day3NavigationStripPreview() {
    ZapedTheme {
        DateNavigationStrip(
            selectedDate = LocalDate.now(),
            viewMode = CalendarViewMode.DAYS_3,
            onDateSelected = {},
        )
    }
}
