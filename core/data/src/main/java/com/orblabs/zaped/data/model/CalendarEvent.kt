package com.orblabs.zaped.data.model

import java.time.LocalDateTime

data class Attendee(
    val email: String = "",
    val name: String? = null,
    val responseStatus: String? = null,
    val isOrganizer: Boolean = false,
    val isSelf: Boolean = false,
)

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
    val attendees: List<Attendee> = emptyList(),
    val calendarId: String = "",
    val calendarName: String = "",
    val conferenceUrl: String? = null,
    /** `NEEDS_ACTION`, `ACCEPTED`, `TENTATIVE` or `DECLINED`; null when the user isn't a guest. */
    val responseStatus: String? = null,
    /** The user is a guest (not the organiser) and can RSVP. */
    val canRespond: Boolean = false,
    val isEditable: Boolean = false,
)

enum class EventCategory { WORK, FOCUS, MEETING, HEALTH, PERSONAL }

data class Task(
    val id: String,
    val text: String,
    val completed: Boolean = false,
    /** ISO date (`2026-11-26`) the task is due, if any. */
    val dueOn: String? = null,
    /** ISO instant the task is scheduled at, if any. */
    val scheduledAt: String? = null,
    /** 1 = high, 2 = medium, 3 = low; 0 = no priority. */
    val priority: Int = 0,
    val createdAt: String = "",
)