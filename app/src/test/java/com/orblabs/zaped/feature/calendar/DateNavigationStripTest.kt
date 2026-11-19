package com.orblabs.zaped.feature.calendar

import com.orblabs.zaped.feature.calendar.components.generateDateItems
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateNavigationStripTest {

    private val today = LocalDate.of(2026, 3, 30)

    @Test
    fun day1ViewModeGenerates7CenteredDaysWithMaxDateLimit() {
        val selectedDate = today
        val items = generateDateItems(selectedDate, CalendarViewMode.DAY_1, today)

        assertEquals(7, items.size)
        assertEquals(today.minusDays(3), items.first().date)
        assertEquals(today, items[3].date)
        assertEquals(today.plusDays(3), items.last().date)

        // All items up to today + 3 days are enabled
        items.forEach { item ->
            assertTrue("Date ${item.date} should be enabled", item.isEnabled)
        }
    }

    @Test
    fun day1ViewModeDisablesDatesFurtherThan3DaysAheadOfToday() {
        // Selected date is 2 days ahead of today (e.g. today + 2)
        // Strip shows (today - 1) to (today + 5)
        val selectedDate = today.plusDays(2)
        val items = generateDateItems(selectedDate, CalendarViewMode.DAY_1, today)

        assertEquals(7, items.size)

        // Items <= today + 3 should be enabled
        val maxAllowed = today.plusDays(3)
        items.forEach { item ->
            if (item.date.isAfter(maxAllowed)) {
                assertFalse("Date ${item.date} should be disabled", item.isEnabled)
            } else {
                assertTrue("Date ${item.date} should be enabled", item.isEnabled)
            }
        }
    }

    @Test
    fun days7ViewModeStartsOnMonday() {
        val selectedDate = today // 2026-03-30 is a Monday
        val items = generateDateItems(selectedDate, CalendarViewMode.DAYS_7, today)

        assertEquals(7, items.size)
        assertEquals(DayOfWeek.MONDAY, items.first().date.dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, items.last().date.dayOfWeek)
    }

    @Test
    fun scheduledViewModeGeneratesEmptyList() {
        val selectedDate = today
        val items = generateDateItems(selectedDate, CalendarViewMode.SCHEDULED, today)

        assertEquals(0, items.size)
    }
}
