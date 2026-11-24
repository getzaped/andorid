package com.orblabs.zaped.feature.calendar.model

import java.time.LocalDateTime

/**
 * Picks the event for the "Up Next" card.
 *
 * All-day events are excluded; the earliest timed event that is ongoing or
 * still upcoming is chosen.
 */
internal fun selectUpNextEvent(
    events: List<CalendarEvent>,
    now: LocalDateTime,
): CalendarEvent? = events
    .filter { !it.isAllDay && it.endTime.isAfter(now) }
    .minWithOrNull(compareBy({ it.startTime }, { it.title }))
