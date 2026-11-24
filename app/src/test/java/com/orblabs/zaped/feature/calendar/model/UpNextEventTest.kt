package com.orblabs.zaped.feature.calendar.model

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpNextEventTest {

    private val today = LocalDate.of(2026, 3, 30)
    private val now = today.atTime(10, 0)

    @Test
    fun allDayEventsAreExcludedFromTheCard() {
        val allDay = event(
            id = "all-day",
            start = today.atStartOfDay(),
            end = today.plusDays(1).atStartOfDay(),
            isAllDay = true,
        )
        val upcoming = event(
            id = "timed",
            start = today.atTime(11, 0),
            end = today.atTime(12, 0),
        )

        assertEquals(upcoming, selectUpNextEvent(listOf(allDay, upcoming), now))
    }

    @Test
    fun onlyAllDayEventsReturnsNull() {
        val allDay = event(
            id = "all-day",
            start = today.atStartOfDay(),
            end = today.plusDays(1).atStartOfDay(),
            isAllDay = true,
        )

        assertNull(selectUpNextEvent(listOf(allDay), now))
    }

    @Test
    fun earliestOngoingTimedEventWins() {
        val ended = event(
            id = "ended",
            start = today.atTime(8, 0),
            end = today.atTime(9, 0),
        )
        val ongoing = event(
            id = "ongoing",
            start = today.atTime(9, 30),
            end = today.atTime(10, 30),
        )
        val upcoming = event(
            id = "upcoming",
            start = today.atTime(11, 0),
            end = today.atTime(12, 0),
        )

        assertEquals(ongoing, selectUpNextEvent(listOf(ended, upcoming, ongoing), now))
    }

    @Test
    fun endedEventsAreIgnored() {
        val ended = event(
            id = "ended",
            start = today.atTime(8, 0),
            end = today.atTime(9, 0),
        )
        val upcoming = event(
            id = "upcoming",
            start = today.atTime(11, 0),
            end = today.atTime(12, 0),
        )

        assertEquals(upcoming, selectUpNextEvent(listOf(ended, upcoming), now))
    }

    @Test
    fun returnsNullWhenNothingIsActiveOrUpcoming() {
        val ended = event(
            id = "ended",
            start = today.atTime(8, 0),
            end = today.atTime(9, 0),
        )

        assertNull(selectUpNextEvent(listOf(ended), now))
    }

    private fun event(
        id: String,
        start: LocalDateTime,
        end: LocalDateTime,
        isAllDay: Boolean = false,
    ) = CalendarEvent(
        id = id,
        title = id,
        startTime = start,
        endTime = end,
        isAllDay = isAllDay,
    )
}
