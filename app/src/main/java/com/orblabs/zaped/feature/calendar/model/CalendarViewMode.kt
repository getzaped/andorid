package com.orblabs.zaped.feature.calendar.model

import com.orblabs.zaped.data.model.CalendarEvent

/** Modes for displaying calendar views. */
enum class CalendarViewMode {
    SCHEDULED,
    DAY_1,
    DAYS_3,
    /** A week, starting on the locale's first day of the week. */
    DAYS_7,
}

/**
 * Represents an event positioned within an overlapping time grid column structure.
 */
data class PositionedCalendarEvent(
    val event: CalendarEvent,
    val columnIndex: Int,
    val totalColumns: Int,
)