package com.orblabs.zaped.feature.calendar.model

import java.time.LocalDateTime

/**
 * Represents a single event in the calendar.
 *
 * @property id Unique identifier for the event.
 * @property title Short summary or title of the event.
 * @property startTime Start date and time of the event.
 * @property endTime End date and time of the event.
 * @property description Detailed description or notes for the event.
 * @property category Fallback palette when the source calendar has no colour.
 * @property colorHex Colour of the source calendar as "#RRGGBB" or "#AARRGGBB"; null when unknown.
 * @property isAllDay Whether the event spans whole days instead of a time range.
 * @property location Optional location name or address.
 */
data class CalendarEvent(
    val id: String,
    val title: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val description: String = "",
    val category: EventCategory = EventCategory.WORK,
    val colorHex: String? = null,
    val isAllDay: Boolean = false,
    val location: String = "",
)

enum class EventCategory {
    WORK, FOCUS, MEETING, HEALTH, PERSONAL
}

/** Modes for displaying calendar views. */
enum class CalendarViewMode {
    SCHEDULED,
    DAY_1,
    DAYS_3,
}

/**
 * Represents an event positioned within an overlapping time grid column structure.
 *
 * @property event The underlying [CalendarEvent].
 * @property columnIndex 0-based horizontal column index in an overlapping cluster.
 * @property totalColumns Total number of parallel columns required for the overlap cluster.
 */
data class PositionedCalendarEvent(
    val event: CalendarEvent,
    val columnIndex: Int,
    val totalColumns: Int,
)
