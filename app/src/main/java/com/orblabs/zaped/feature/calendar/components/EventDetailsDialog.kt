package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.data.model.Attendee
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.parseCalendarColor
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTypography
import androidx.compose.foundation.border
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

/** RSVP values as the API stores and accepts them. */
object RsvpStatus {
    const val ACCEPTED = "ACCEPTED"
    const val TENTATIVE = "TENTATIVE"
    const val DECLINED = "DECLINED"
}

/**
 * Event details. RSVP is only offered when the user is a guest; the chosen answer shows
 * straight away and the sheet stays open, so it's clear the tap registered. Edit and
 * delete are offered when the server says the user may change the event.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsDialog(
    event: CalendarEvent,
    onDismiss: () -> Unit,
    onRsvp: (String) -> Unit,
    is24HourFormat: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
) {
    val zapedColors = LocalZapedColors.current
    val uriHandler = LocalUriHandler.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val eventColor = parseCalendarColor(event.colorHex) ?: zapedColors.primaryBase
    var chosenResponse by remember(event.id) { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val sheetScope = rememberCoroutineScope()

    // Slide the sheet away before handing over, so it doesn't vanish abruptly.
    fun closeThen(action: () -> Unit) {
        sheetScope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }
    val response = chosenResponse ?: event.responseStatus

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = zapedColors.bgWhite0,
        contentColor = zapedColors.textStrong950,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header: coloured bar, title, when
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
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
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = whenLabel(event, is24HourFormat),
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600
                    )
                }
            }

            event.conferenceUrl?.takeIf { it.isNotBlank() }?.let { url ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RadiusButton))
                        .background(zapedColors.primaryAlpha10)
                        .clickable(role = Role.Button) { runCatching { uriHandler.openUri(url) } }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Join video call",
                        style = ZapedTypography.labelLarge,
                        color = zapedColors.primaryBase,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = OpenInNewIcon,
                        contentDescription = null,
                        tint = zapedColors.primaryBase,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (event.location.isNotBlank()) {
                DetailRow(icon = LocationPinIcon) {
                    Text(
                        text = event.location,
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textStrong950,
                    )
                }
            }

            if (event.attendees.isNotEmpty()) {
                val yesCount = event.attendees.count { it.responseStatus == RsvpStatus.ACCEPTED }
                DetailRow(icon = GroupsIcon) {
                    Text(
                        text = "${event.attendees.size} guests · $yesCount yes",
                        style = ZapedTypography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = zapedColors.textStrong950
                    )
                }
                Column(
                    modifier = Modifier.padding(start = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    event.attendees
                        .sortedWith(compareByDescending<Attendee> { it.isOrganizer }.thenByDescending { it.isSelf })
                        .forEach { attendee -> AttendeeRow(attendee = attendee) }
                }
            }

            if (event.description.isNotBlank()) {
                DetailRow(icon = NotesIcon) {
                    Text(
                        text = event.description,
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600
                    )
                }
            }

            DetailRow(icon = EventIcon) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(eventColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.calendarName.ifBlank { "Calendar" },
                    style = ZapedTypography.bodyMedium,
                    color = zapedColors.textStrong950
                )
            }

            if (event.canRespond) {
                HorizontalDivider(color = zapedColors.strokeSoft200, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Going?",
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textSub600,
                        modifier = Modifier.weight(1f),
                    )
                    listOf(
                        "Yes" to RsvpStatus.ACCEPTED,
                        "No" to RsvpStatus.DECLINED,
                        "Maybe" to RsvpStatus.TENTATIVE,
                    ).forEach { (label, status) ->
                        RsvpButton(label, selected = response == status) {
                            if (response != status) {
                                chosenResponse = status
                                onRsvp(status)
                            }
                        }
                    }
                }
            }

            if (event.isEditable) {
                HorizontalDivider(color = zapedColors.strokeSoft200, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SheetAction(
                        text = "Edit",
                        color = zapedColors.textStrong950,
                        modifier = Modifier.weight(1f),
                        onClick = { closeThen(onEdit) },
                    )
                    SheetAction(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                        onClick = { confirmDelete = true },
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        DeleteConfirmDialog(
            event = event,
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                closeThen(onDelete)
            },
        )
    }
}


@Composable
private fun DeleteConfirmDialog(
    event: CalendarEvent,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val zapedColors = LocalZapedColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = zapedColors.bgWhite0,
        title = { Text("Delete this event?", style = ZapedTypography.titleMedium) },
        text = {
            Text(
                text = if (event.attendees.any { !it.isSelf }) {
                    "It will be removed from Google Calendar and guests will be notified."
                } else {
                    "It will be removed from Google Calendar."
                },
                style = ZapedTypography.bodyMedium,
                color = zapedColors.textSub600,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = zapedColors.textSub600)
            }
        },
    )
}

@Composable
private fun SheetAction(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, zapedColors.strokeSoft200, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = ZapedTypography.labelLarge, color = color)
    }
}

private fun whenLabel(event: CalendarEvent, is24HourFormat: Boolean): String {
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
    val timeFormatter = DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm a")
    val startDay = event.startTime.toLocalDate()
    if (event.isAllDay) {
        // All-day ends are exclusive: an event ending on the 27th covers the 26th.
        val lastDay = event.endTime.toLocalDate().minusDays(1)
        return if (!lastDay.isAfter(startDay)) {
            "${startDay.format(dateFormatter)} · All day"
        } else {
            "${startDay.format(dateFormatter)} – ${lastDay.format(dateFormatter)}"
        }
    }
    val endDay = event.endTime.toLocalDate()
    return if (endDay == startDay) {
        "${startDay.format(dateFormatter)} · ${event.startTime.format(timeFormatter)} – ${event.endTime.format(timeFormatter)}"
    } else {
        "${event.startTime.format(dateFormatter)}, ${event.startTime.format(timeFormatter)} – " +
            "${event.endTime.format(dateFormatter)}, ${event.endTime.format(timeFormatter)}"
    }
}

@Composable
private fun DetailRow(icon: ImageVector, content: @Composable () -> Unit) {
    val zapedColors = LocalZapedColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = zapedColors.textSub600,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        content()
    }
}

@Composable
private fun AttendeeRow(attendee: Attendee) {
    val zapedColors = LocalZapedColors.current
    val displayName = attendee.name?.takeIf { it.isNotBlank() } ?: attendee.email
    val initials = displayName.split(" ", ".", "@")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
    val declined = attendee.responseStatus == RsvpStatus.DECLINED

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.alpha(if (declined) 0.5f else 1f),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(zapedColors.textStrong950.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = initials, style = ZapedTypography.labelSmall, color = zapedColors.textSub600)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = buildString {
                append(displayName)
                if (attendee.isSelf) append(" (you)")
                if (attendee.isOrganizer) append(" · Organizer")
            },
            style = ZapedTypography.bodyMedium,
            color = zapedColors.textSub600,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (attendee.responseStatus == RsvpStatus.ACCEPTED) {
            Icon(
                imageVector = CheckCircleIcon,
                contentDescription = "Going",
                tint = Color(0xFF1DAF61),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RsvpButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    val background by animateColorAsState(
        if (selected) zapedColors.primaryAlpha16 else Color.Transparent,
        label = "rsvpBackground",
    )
    val content by animateColorAsState(
        if (selected) zapedColors.primaryBase else zapedColors.textSub600,
        label = "rsvpContent",
    )
    Box(
        modifier = Modifier
            .clip(shape)
            .background(background)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = ZapedTypography.labelLarge,
            color = content,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

private val LocationPinIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "LocationPin", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f, 21f); curveTo(12f, 21f, 5f, 14.5f, 5f, 9.5f); arcTo(7f, 7f, 0f, false, true, 19f, 9.5f); curveTo(19f, 14.5f, 12f, 21f, 12f, 21f); close()
            moveTo(12f, 11.5f); arcTo(2f, 2f, 0f, true, false, 12f, 7.5f); arcTo(2f, 2f, 0f, false, true, 12f, 11.5f); close()
        }
    }.build()
}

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
