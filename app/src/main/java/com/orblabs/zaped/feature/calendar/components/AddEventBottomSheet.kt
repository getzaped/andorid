package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedButtonLighter
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTypography
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventBottomSheet(
    draftEvent: CalendarEvent,
    is24HourFormat: Boolean,
    availableCalendars: List<String>,
    onDismissRequest: () -> Unit,
    onSaveEvent: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val zapedColors = LocalZapedColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScope = rememberCoroutineScope()

    var title by remember { mutableStateOf(draftEvent.title) }
    var description by remember { mutableStateOf(draftEvent.description) }
    var location by remember { mutableStateOf(draftEvent.location) }
    var isAllDay by remember { mutableStateOf(draftEvent.isAllDay) }
    var selectedCalendar by remember {
        mutableStateOf(
            draftEvent.calendarName.takeIf { it.isNotBlank() && it in availableCalendars }
                ?: availableCalendars.firstOrNull()
                ?: "Default Calendar"
        )
    }
    var isCalendarDropdownExpanded by remember { mutableStateOf(false) }

    val zone = ZoneId.systemDefault()
    var startDateMillis by remember {
        mutableStateOf(draftEvent.startTime.toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli())
    }
    var startHour by remember { mutableStateOf(draftEvent.startTime.hour) }
    var startMinute by remember { mutableStateOf(draftEvent.startTime.minute) }
    var endHour by remember { mutableStateOf(draftEvent.endTime.hour) }
    var endMinute by remember { mutableStateOf(draftEvent.endTime.minute) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMillis)
    val startTimePickerState = rememberTimePickerState(initialHour = startHour, initialMinute = startMinute, is24Hour = is24HourFormat)
    val endTimePickerState = rememberTimePickerState(initialHour = endHour, initialMinute = endMinute, is24Hour = is24HourFormat)

    val timeFormatter = remember(is24HourFormat) {
        if (is24HourFormat) DateTimeFormatter.ofPattern("HH:mm") else DateTimeFormatter.ofPattern("hh:mm a")
    }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    val selectedDate: LocalDate = java.time.Instant.ofEpochMilli(startDateMillis)
        .atZone(zone).toLocalDate()

    val canSave = title.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = zapedColors.bgWhite0,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "New event",
                style = ZapedTypography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = zapedColors.textSub600,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Add title", color = zapedColors.textSub600) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = zapedColors.primaryBase,
                    unfocusedBorderColor = zapedColors.strokeSoft200,
                    focusedTextColor = zapedColors.textStrong950,
                    unfocusedTextColor = zapedColors.textStrong950,
                ),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Add description", color = zapedColors.textSub600) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = zapedColors.primaryBase,
                    unfocusedBorderColor = zapedColors.strokeSoft200,
                    focusedTextColor = zapedColors.textStrong950,
                    unfocusedTextColor = zapedColors.textStrong950,
                ),
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                placeholder = { Text("Add location", color = zapedColors.textSub600) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = LocationIcon,
                        contentDescription = null,
                        tint = zapedColors.textSub600,
                        modifier = Modifier.size(18.dp),
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = zapedColors.primaryBase,
                    unfocusedBorderColor = zapedColors.strokeSoft200,
                    focusedTextColor = zapedColors.textStrong950,
                    unfocusedTextColor = zapedColors.textStrong950,
                ),
            )

            // Date & Time chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EventChip(
                    icon = CalendarIcon,
                    label = selectedDate.format(dateFormatter),
                    onClick = { showDatePicker = true },
                )
                if (!isAllDay) {
                    EventChip(
                        icon = ClockIcon,
                        label = selectedDate.atTime(startHour, startMinute).format(timeFormatter),
                        onClick = { showStartTimePicker = true },
                    )
                    EventChip(
                        icon = ClockIcon,
                        label = selectedDate.atTime(endHour, endMinute).format(timeFormatter),
                        onClick = { showEndTimePicker = true },
                    )
                }
            }

            // All day toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(RadiusButton))
                    .clickable { isAllDay = !isAllDay }
                    .padding(vertical = 4.dp),
            ) {
                Checkbox(
                    checked = isAllDay,
                    onCheckedChange = { isAllDay = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = zapedColors.primaryBase,
                        uncheckedColor = zapedColors.textSub600,
                        checkmarkColor = zapedColors.textOnAccent,
                    ),
                )
                Text(
                    text = "All day",
                    style = ZapedTypography.bodyMedium,
                    color = zapedColors.textSub600,
                )
            }

            HorizontalDivider(color = zapedColors.strokeSoft200)

            // Calendar selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { isCalendarDropdownExpanded = true },
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(zapedColors.primaryBase),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedCalendar,
                    style = ZapedTypography.bodyMedium,
                    color = zapedColors.textStrong950,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = ChevronDownIcon,
                    contentDescription = "Select calendar",
                    tint = zapedColors.textSub600,
                    modifier = Modifier.size(16.dp),
                )

                DropdownMenu(
                    expanded = isCalendarDropdownExpanded,
                    onDismissRequest = { isCalendarDropdownExpanded = false },
                ) {
                    availableCalendars.forEach { calendarName ->
                        DropdownMenuItem(
                            text = { Text(calendarName) },
                            onClick = {
                                selectedCalendar = calendarName
                                isCalendarDropdownExpanded = false
                            },
                        )
                    }
                }
            }

            HorizontalDivider(color = zapedColors.strokeSoft200)

            ZapedButtonLighter(
                onClick = {
                    if (canSave) {
                        val start = selectedDate.atTime(
                            if (isAllDay) 0 else startHour,
                            if (isAllDay) 0 else startMinute,
                        )
                        val end = selectedDate.atTime(
                            if (isAllDay) 23 else endHour,
                            if (isAllDay) 59 else endMinute,
                        )
                        val event = draftEvent.copy(
                            title = title,
                            description = description,
                            location = location,
                            isAllDay = isAllDay,
                            startTime = start,
                            endTime = when {
                                isAllDay -> end
                                // An end time before the start means it runs past midnight.
                                end.isBefore(start) -> end.plusDays(1)
                                !end.isAfter(start) -> start.plusMinutes(30)
                                else -> end
                            },
                            calendarName = selectedCalendar,
                        )
                        // Let the sheet slide away before it leaves composition.
                        sheetScope.launch { sheetState.hide() }.invokeOnCompletion {
                            onSaveEvent(event)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (canSave) 1f else 0.5f),
            ) {
                Text("Create event")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { startDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStartTimePicker) {
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startHour = startTimePickerState.hour
                    startMinute = startTimePickerState.minute
                    showStartTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("Cancel") }
            },
            text = {
                TimePicker(state = startTimePickerState)
            },
        )
    }

    if (showEndTimePicker) {
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endHour = endTimePickerState.hour
                    endMinute = endTimePickerState.minute
                    showEndTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("Cancel") }
            },
            text = {
                TimePicker(state = endTimePickerState)
            },
        )
    }
}

@Composable
private fun EventChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    Row(
        modifier = modifier
            .clip(shape)
            .background(zapedColors.bgWhite0)
            .border(1.dp, zapedColors.strokeSoft200, shape)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = zapedColors.textSub600,
        )
        Text(
            text = label,
            style = ZapedTypography.bodySmall,
            color = zapedColors.textSub600,
        )
    }
}

// --- Icons ---

private val CalendarIcon: ImageVector = ImageVector.Builder(
    name = "Calendar", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(6f, 5f); lineTo(18f, 5f); quadTo(20f, 5f, 20f, 7f); lineTo(20f, 20f); quadTo(20f, 22f, 18f, 22f); lineTo(6f, 22f); quadTo(4f, 22f, 4f, 20f); lineTo(4f, 7f); quadTo(4f, 5f, 6f, 5f); close()
        moveTo(4f, 10f); lineTo(20f, 10f)
        moveTo(8f, 3f); lineTo(8f, 7f)
        moveTo(16f, 3f); lineTo(16f, 7f)
    }
}.build()

private val ClockIcon: ImageVector = ImageVector.Builder(
    name = "Clock", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round) {
        moveTo(12f, 3f); arcTo(9f, 9f, 0f, false, true, 12f, 21f); arcTo(9f, 9f, 0f, false, true, 12f, 3f)
        moveTo(12f, 7f); lineTo(12f, 12.5f); lineTo(16f, 14.5f)
    }
}.build()

private val LocationIcon: ImageVector = ImageVector.Builder(
    name = "Location", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(12f, 21f); curveTo(12f, 21f, 5f, 14.5f, 5f, 9.5f); arcTo(7f, 7f, 0f, false, true, 19f, 9.5f); curveTo(19f, 14.5f, 12f, 21f, 12f, 21f); close()
        moveTo(12f, 11.5f); arcTo(2f, 2f, 0f, true, false, 12f, 7.5f); arcTo(2f, 2f, 0f, false, true, 12f, 11.5f); close()
    }
}.build()

private val ChevronDownIcon: ImageVector = ImageVector.Builder(
    name = "ChevronDown", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
    }
}.build()