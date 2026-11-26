package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthCalendarView(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val zapedColors = LocalZapedColors.current
    val initialPage = Int.MAX_VALUE / 2
    val anchorMonth = remember { YearMonth.from(selectedDate) }

    val pagerState = rememberPagerState(initialPage = initialPage) { Int.MAX_VALUE }

    val visibleMonth = anchorMonth.plusMonths((pagerState.currentPage - initialPage).toLong())
    val monthTitleFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxSize().background(zapedColors.bgWhite0).padding(bottom = 120.dp)) {
        Text(
            text = visibleMonth.format(monthTitleFormatter),
            style = MaterialTheme.typography.titleMedium,
            color = zapedColors.textStrong950,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)
        )

        // Days of week header
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val daysOfWeek = listOf(
                java.time.DayOfWeek.SUNDAY, java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.TUESDAY,
                java.time.DayOfWeek.WEDNESDAY, java.time.DayOfWeek.THURSDAY, java.time.DayOfWeek.FRIDAY, java.time.DayOfWeek.SATURDAY
            )
            daysOfWeek.forEach { day ->
                Text(
                    text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = zapedColors.textSub600,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { page ->
            val monthOffset = page - initialPage
            val currentMonth = anchorMonth.plusMonths(monthOffset.toLong())
            val firstDayOfMonth = currentMonth.atDay(1)
            val daysInMonth = currentMonth.lengthOfMonth()

            // Adjust to Sunday start
            val firstDayOfWeekValue = firstDayOfMonth.dayOfWeek.value
            val offset = if (firstDayOfWeekValue == 7) 0 else firstDayOfWeekValue

            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                var currentDay = 1
                for (row in 0 until 6) {
                    if (currentDay > daysInMonth) break
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0 until 7) {
                            if (row == 0 && col < offset || currentDay > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val date = currentMonth.atDay(currentDay)
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.now()

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) zapedColors.primaryBase
                                                else if (isToday) zapedColors.primaryBase.copy(alpha = 0.1f)
                                                else Color.Transparent
                                            )
                                            .clickable { onDateSelected(date) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = currentDay.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) zapedColors.textOnAccent
                                                    else if (isToday) zapedColors.primaryBase
                                                    else zapedColors.textStrong950,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                                currentDay++
                            }
                        }
                    }
                }
            }
        }
    }
}
