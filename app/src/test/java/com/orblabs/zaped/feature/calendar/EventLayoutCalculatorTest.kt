package com.orblabs.zaped.feature.calendar

import com.orblabs.zaped.feature.calendar.layout.EventLayoutCalculator
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventLayoutCalculatorTest {

    private val today = LocalDate.of(2026, 3, 30)

    private fun createEvent(
        id: String,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        title: String = "Event $id",
    ): CalendarEvent {
        val startTime = LocalDateTime.of(today, LocalTime.of(startHour, startMinute))
        val endTime = LocalDateTime.of(today, LocalTime.of(endHour, endMinute))
        return CalendarEvent(
            id = id,
            title = title,
            startTime = startTime,
            endTime = endTime,
        )
    }

    @Test
    fun `empty events list returns empty layout`() {
        val result = EventLayoutCalculator.calculateLayout(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invalid time range events are filtered out`() {
        val invalidEvent = createEvent("1", 10, 0, 9, 0) // End before start
        val sameTimeEvent = createEvent("2", 10, 0, 10, 0) // End equals start

        val result = EventLayoutCalculator.calculateLayout(listOf(invalidEvent, sameTimeEvent))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `single event has columnIndex 0 and totalColumns 1`() {
        val event = createEvent("1", 9, 0, 10, 0)
        val result = EventLayoutCalculator.calculateLayout(listOf(event))

        assertEquals(1, result.size)
        assertEquals("1", result[0].event.id)
        assertEquals(0, result[0].columnIndex)
        assertEquals(1, result[0].totalColumns)
    }

    @Test
    fun `non-overlapping events are placed in separate clusters with 1 column each`() {
        val event1 = createEvent("1", 9, 0, 10, 0)
        val event2 = createEvent("2", 10, 0, 11, 0)
        val event3 = createEvent("3", 11, 30, 12, 30)

        val result = EventLayoutCalculator.calculateLayout(listOf(event3, event1, event2))

        assertEquals(3, result.size)

        val pos1 = result.first { it.event.id == "1" }
        assertEquals(0, pos1.columnIndex)
        assertEquals(1, pos1.totalColumns)

        val pos2 = result.first { it.event.id == "2" }
        assertEquals(0, pos2.columnIndex)
        assertEquals(1, pos2.totalColumns)

        val pos3 = result.first { it.event.id == "3" }
        assertEquals(0, pos3.columnIndex)
        assertEquals(1, pos3.totalColumns)
    }

    @Test
    fun `two overlapping events share 2 columns`() {
        val event1 = createEvent("1", 9, 0, 10, 30)
        val event2 = createEvent("2", 9, 30, 11, 0)

        val result = EventLayoutCalculator.calculateLayout(listOf(event2, event1))

        assertEquals(2, result.size)

        val pos1 = result.first { it.event.id == "1" }
        val pos2 = result.first { it.event.id == "2" }

        assertEquals(0, pos1.columnIndex)
        assertEquals(2, pos1.totalColumns)

        assertEquals(1, pos2.columnIndex)
        assertEquals(2, pos2.totalColumns)
    }

    @Test
    fun `sequential non-overlapping sub-events share column adjacent to longer event`() {
        // Event 1: 9:00 - 11:00 (Longer event) -> Col 0
        // Event 2: 9:00 - 10:00 -> Col 1
        // Event 3: 10:00 - 11:00 -> Col 1 (reused since Event 2 finished at 10:00)
        val event1 = createEvent("1", 9, 0, 11, 0)
        val event2 = createEvent("2", 9, 0, 10, 0)
        val event3 = createEvent("3", 10, 0, 11, 0)

        val result = EventLayoutCalculator.calculateLayout(listOf(event1, event2, event3))

        assertEquals(3, result.size)

        val pos1 = result.first { it.event.id == "1" }
        val pos2 = result.first { it.event.id == "2" }
        val pos3 = result.first { it.event.id == "3" }

        assertEquals(0, pos1.columnIndex)
        assertEquals(2, pos1.totalColumns)

        assertEquals(1, pos2.columnIndex)
        assertEquals(2, pos2.totalColumns)

        assertEquals(1, pos3.columnIndex)
        assertEquals(2, pos3.totalColumns)
    }

    @Test
    fun `three fully concurrent overlapping events occupy 3 columns`() {
        val event1 = createEvent("1", 9, 0, 10, 0)
        val event2 = createEvent("2", 9, 15, 10, 15)
        val event3 = createEvent("3", 9, 30, 10, 30)

        val result = EventLayoutCalculator.calculateLayout(listOf(event1, event2, event3))

        assertEquals(3, result.size)

        result.forEach {
            assertEquals(3, it.totalColumns)
        }

        val indices = result.map { it.columnIndex }.sorted()
        assertEquals(listOf(0, 1, 2), indices)
    }
}
