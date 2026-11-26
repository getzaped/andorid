package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.data.model.Attendee
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTypography
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsDialog(
    event: CalendarEvent,
    onDismiss: () -> Unit,
    onRsvp: (String) -> Unit,
) {
    val zapedColors = LocalZapedColors.current

    val eventColor = rememberColor(event.colorHex) ?: zapedColors.primaryBase

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = zapedColors.bgWhite0,
        contentColor = zapedColors.textStrong950,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: colored bar, Title, Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(4.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(eventColor)
                )
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = ZapedTypography.titleLarge,
                        color = zapedColors.textStrong950,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val dateFormatter = DateTimeFormatter.ofPattern("EEE dd MMM")
                    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")
                    val dateText = event.startTime.format(dateFormatter)
                    val startText = event.startTime.format(timeFormatter)
                    val endText = event.endTime.format(timeFormatter)

                    val timeString = if (event.isAllDay) {
                        dateText
                    } else {
                        "$dateText · $startText – $endText"
                    }

                    Text(
                        text = timeString,
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600
                    )
                }
            }

            // Attendees section
            if (event.attendees.isNotEmpty()) {
                val acceptedCount = event.attendees.count { it.responseStatus == "accepted" }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = GroupsIcon,
                        contentDescription = null,
                        tint = zapedColors.textSub600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "${event.attendees.size} guests · $acceptedCount yes",
                        style = ZapedTypography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = zapedColors.textStrong950
                    )
                }

                Column(
                    modifier = Modifier.padding(start = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    event.attendees.forEach { attendee ->
                        AttendeeRow(attendee = attendee)
                    }
                }
            }

            // Description
            if (event.description.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = NotesIcon,
                        contentDescription = null,
                        tint = zapedColors.textSub600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = event.description,
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600
                    )
                }
            }

            // Calendar Name / Owner
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = EventIcon,
                    contentDescription = null,
                    tint = zapedColors.textSub600,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(eventColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.calendarName.ifBlank { "Unknown calendar" },
                    style = ZapedTypography.bodyMedium,
                    color = zapedColors.textStrong950
                )
            }

            val showActions = !event.isAllDay || event.conferenceUrl != null
            if (showActions) {
                HorizontalDivider(color = zapedColors.strokeSoft200, thickness = 1.dp)

                // Bottom actions (RSVP + Link)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!event.isAllDay) {
                        Text(
                            text = "Going?",
                            style = ZapedTypography.bodyMedium,
                            color = zapedColors.textSub600
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!event.isAllDay) {
                            RsvpButton("Yes", event.responseStatus == "accepted") { onRsvp("accepted") }
                            RsvpButton("No", event.responseStatus == "declined") { onRsvp("declined") }
                            RsvpButton("Maybe", event.responseStatus == "tentative") { onRsvp("tentative") }
                        }

                        if (event.conferenceUrl != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = OpenInNewIcon,
                                contentDescription = "Open video call",
                                tint = zapedColors.textSub600,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendeeRow(attendee: Attendee) {
    val zapedColors = LocalZapedColors.current
    val initials = attendee.name?.split(" ")
        ?.take(2)
        ?.mapNotNull { it.firstOrNull()?.uppercase() }
        ?.joinToString("")
        ?: attendee.email.take(2).uppercase()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(zapedColors.textStrong950.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = ZapedTypography.labelSmall,
                color = zapedColors.textSub600
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        val displayText = buildString {
            append(attendee.email)
            if (attendee.isOrganizer) {
                append(" · Organizer")
            }
        }

        Text(
            text = displayText,
            style = ZapedTypography.bodyMedium,
            color = zapedColors.textSub600,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (attendee.responseStatus == "accepted") {
            Icon(
                imageVector = CheckCircleIcon,
                contentDescription = "Accepted",
                tint = Color(0xFF00C853), // Green
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RsvpButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val zapedColors = LocalZapedColors.current
    val bgColor = if (selected) zapedColors.textStrong950.copy(alpha = 0.15f) else Color.Transparent
    val textColor = if (selected) zapedColors.textStrong950 else zapedColors.textSub600

    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            containerColor = bgColor,
            contentColor = textColor
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(text)
    }
}

@Composable
private fun rememberColor(colorHex: String?): Color? {
    if (colorHex.isNullOrBlank()) return null
    return try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (_: Exception) {
        null
    }
}

// Simple vector icons
private val GroupsIcon: ImageVector by lazy {
    ImageVector.Builder("Groups", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f, 9f); arcTo(3f, 3f, 0f, true, false, 12f, 3f); arcTo(3f, 3f, 0f, true, false, 12f, 9f)
            moveTo(18f, 9f); arcTo(2f, 2f, 0f, true, false, 18f, 5f); arcTo(2f, 2f, 0f, true, false, 18f, 9f)
            moveTo(6f, 9f); arcTo(2f, 2f, 0f, true, false, 6f, 5f); arcTo(2f, 2f, 0f, true, false, 6f, 9f)
            moveTo(12f, 12f); arcTo(5f, 5f, 0f, false, false, 7f, 17f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(17f, 17f); arcTo(5f, 5f, 0f, false, false, 12f, 12f)
        }
    }.build()
}

private val NotesIcon: ImageVector by lazy {
    ImageVector.Builder("Notes", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
            moveTo(4f, 6f); lineTo(20f, 6f)
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(4f, 18f); lineTo(14f, 18f)
        }
    }.build()
}

private val EventIcon: ImageVector by lazy {
    ImageVector.Builder("Event", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(19f, 4f); lineTo(5f, 4f); arcTo(2f, 2f, 0f, false, false, 3f, 6f); lineTo(3f, 20f); arcTo(2f, 2f, 0f, false, false, 5f, 22f); lineTo(19f, 22f); arcTo(2f, 2f, 0f, false, false, 21f, 20f); lineTo(21f, 6f); arcTo(2f, 2f, 0f, false, false, 19f, 4f)
            moveTo(16f, 2f); lineTo(16f, 6f)
            moveTo(8f, 2f); lineTo(8f, 6f)
            moveTo(3f, 10f); lineTo(21f, 10f)
        }
    }.build()
}

private val OpenInNewIcon: ImageVector by lazy {
    ImageVector.Builder("OpenInNew", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(14f, 3f); lineTo(21f, 3f); lineTo(21f, 10f)
            moveTo(10f, 14f); lineTo(21f, 3f)
            moveTo(18f, 14f); lineTo(18f, 19f); arcTo(2f, 2f, 0f, false, true, 16f, 21f); lineTo(5f, 21f); arcTo(2f, 2f, 0f, false, true, 3f, 19f); lineTo(3f, 8f); arcTo(2f, 2f, 0f, false, true, 5f, 6f); lineTo(10f, 6f)
        }
    }.build()
}

private val CheckCircleIcon: ImageVector by lazy {
    ImageVector.Builder("CheckCircle", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.White), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(22f, 11.08f); lineTo(22f, 12f); arcTo(10f, 10f, 0f, true, true, 16.07f, 3.25f)
            moveTo(8f, 12.5f); lineTo(11f, 15.5f); lineTo(22f, 4f)
        }
    }.build()
}
