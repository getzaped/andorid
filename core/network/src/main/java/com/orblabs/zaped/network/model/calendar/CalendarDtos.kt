@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.orblabs.zaped.network.model.calendar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttendeeDto(
    @SerialName("email") val email: String = "",
    @SerialName("name") val name: String? = null,
    @SerialName("responseStatus") val responseStatus: String? = null,
    @SerialName("isOrganizer") val isOrganizer: Boolean = false,
    @SerialName("isSelf") val isSelf: Boolean = false,
)

@Serializable
data class CalendarEventTimesDto(
    @SerialName("startsAt") val startsAt: String? = null,
    @SerialName("endsAt") val endsAt: String? = null,
    @SerialName("timeZone") val timeZone: String? = null,
    @SerialName("startDate") val startDate: String? = null,
    @SerialName("endDate") val endDate: String? = null,
)

@Serializable
data class CreateCalendarEventRequest(
    @SerialName("title") val title: String,
    @SerialName("times") val times: CalendarEventTimesDto,
    @SerialName("calendarId") val calendarId: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("location") val location: String? = null,
)

@Serializable
data class UpdateCalendarEventRequest(
    @SerialName("title") val title: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("location") val location: String? = null,
    @SerialName("times") val times: CalendarEventTimesDto? = null,
    @SerialName("responseStatus") val responseStatus: String? = null,
)

/** Body of `POST /v1/calendar/events/{id}/respond`; [response] is `ACCEPTED`, `TENTATIVE` or `DECLINED`. */
@Serializable
data class RespondCalendarEventRequest(
    @SerialName("response") val response: String,
)

@Serializable
data class DeleteCalendarEventResponse(
    @SerialName("id") val id: String,
)

@Serializable
data class CalendarEventDto(
    @SerialName("id") val id: String,
    @SerialName("calendarId") val calendarId: String = "",
    @SerialName("calendarName") val calendarName: String = "",
    @SerialName("calendarColor") val calendarColor: String = "",
    @SerialName("calendarAccessRole") val calendarAccessRole: String = "",
    @SerialName("recurringEventId") val recurringEventId: String? = null,
    @SerialName("status") val status: String = "",
    @SerialName("title") val title: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("location") val location: String? = null,
    @SerialName("conferenceUrl") val conferenceUrl: String? = null,
    @SerialName("htmlLink") val htmlLink: String? = null,
    @SerialName("isAllDay") val isAllDay: Boolean = false,
    @SerialName("startsAt") val startsAt: String? = null,
    @SerialName("endsAt") val endsAt: String? = null,
    @SerialName("startDate") val startDate: String? = null,
    @SerialName("endDate") val endDate: String? = null,
    @SerialName("timeZone") val timeZone: String? = null,
    @SerialName("attendees") val attendees: List<AttendeeDto> = emptyList(),
    @SerialName("responseStatus") val responseStatus: String? = null,
    @SerialName("isBusy") val isBusy: Boolean = false,
    @SerialName("isEditable") val isEditable: Boolean = false,
    @SerialName("canRespond") val canRespond: Boolean = false,
)
