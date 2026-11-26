package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.orblabs.zaped.data.model.CalendarEvent
import com.orblabs.zaped.data.model.parseCalendarColor
import com.orblabs.zaped.feature.calendar.CalendarChoice
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTypography
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** One-tap lengths offered under the time chips. */
private val DURATION_PRESETS = listOf(15L, 30L, 45L, 60L, 90L, 120L)
private const val MINUTES_PER_DAY = 24 * 60L

private fun durationLabel(minutes: Long): String = when {
    minutes < 60 -> "${minutes}m"
    minutes % 60 == 0L -> "${minutes / 60}h"
    else -> "${minutes / 60}h ${minutes % 60}m"
}

/**
 * New-event sheet, also used to edit an existing event ([isEditing]). Every edit to the
 * time is reported through [onDraftChange] so the block on the grid follows along while
 * the sheet is open.
 *
 * When editing, the calendar can't be changed (the API doesn't move events between
 * calendars), so it is shown but not selectable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventBottomSheet(
    draftEvent: CalendarEvent,
    is24HourFormat: Boolean,
    availableCalendars: List<CalendarChoice>,
    onDismissRequest: () -> Unit,
    onSaveEvent: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier,
    onDraftChange: (CalendarEvent) -> Unit = {},
    isEditing: Boolean = false,
) {
    val zapedColors = LocalZapedColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScope = rememberCoroutineScope()
    val titleFocus = remember { FocusRequester() }

    var title by remember { mutableStateOf(draftEvent.title) }
    var description by remember { mutableStateOf(draftEvent.description) }
    var location by remember { mutableStateOf(draftEvent.location) }
    var isAllDay by remember { mutableStateOf(draftEvent.isAllDay) }
    var date by remember { mutableStateOf(draftEvent.startTime.toLocalDate()) }
    // An all-day event has no meaningful time; if it is switched to timed, start at 9.
    var startTime by remember {
        mutableStateOf(
            if (draftEvent.isAllDay) LocalTime.of(9, 0)
            else draftEvent.startTime.toLocalTime().withSecond(0).withNano(0)
        )
    }
    // The end is kept as a length, so moving the start carries the end along with it.
    var durationMinutes by remember {
        mutableLongStateOf(
            if (draftEvent.isAllDay) 60L
            else Duration.between(draftEvent.startTime, draftEvent.endTime).toMinutes().takeIf { it > 0 } ?: 60L
        )
    }
    // Editing a multi-day all-day event keeps its span instead of shrinking it to one day.
    val allDaySpanDays = remember {
        if (draftEvent.isAllDay) {
            ChronoUnit.DAYS.between(draftEvent.startTime.toLocalDate(), draftEvent.endTime.toLocalDate())
                .coerceAtLeast(1L)
        } else {
            1L
        }
    }
    var selectedCalendar by remember {
        mutableStateOf(
            availableCalendars.firstOrNull { it.name == draftEvent.calendarName }
                ?: availableCalendars.firstOrNull()
        )
    }
    var isCalendarDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "h:mm a")
    }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }

    val start = date.atTime(startTime)
    val end = start.plusMinutes(durationMinutes)
    val endsNextDay = end.toLocalDate().isAfter(date)
    val canSave = title.isNotBlank() && !isSaving

    fun buildEvent(): CalendarEvent = draftEvent.copy(
        title = title.trim(),
        description = description.trim(),
        location = location.trim(),
        isAllDay = isAllDay,
        startTime = if (isAllDay) date.atStartOfDay() else start,
        endTime = if (isAllDay) date.plusDays(allDaySpanDays).atStartOfDay() else end,
        calendarId = if (isEditing) draftEvent.calendarId else selectedCalendar?.id.orEmpty(),
        calendarName = if (isEditing) draftEvent.calendarName else selectedCalendar?.name.orEmpty(),
        colorHex = if (isEditing) draftEvent.colorHex else selectedCalendar?.colorHex ?: draftEvent.colorHex,
    )

    val onDraftChangeState by rememberUpdatedState(onDraftChange)
    LaunchedEffect(date, startTime, durationMinutes, isAllDay, title, selectedCalendar) {
        onDraftChangeState(buildEvent())
    }

    // Focus the title once the sheet has finished opening, so the keyboard doesn't fight
    // the slide-in animation. Not when editing: there the user usually changes the time.
    LaunchedEffect(Unit) {
        if (isEditing) return@LaunchedEffect
        snapshotFlow { sheetState.isVisible }.first { it }
        titleFocus.requestFocus()
    }

    fun save() {
        if (!canSave) return
        isSaving = true
        val event = buildEvent()
        // Let the sheet slide away before it leaves composition.
        sheetScope.launch { sheetState.hide() }.invokeOnCompletion { onSaveEvent(event) }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = zapedColors.primaryBase,
        unfocusedBorderColor = zapedColors.strokeSoft200,
        focusedTextColor = zapedColors.textStrong950,
        unfocusedTextColor = zapedColors.textStrong950,
        cursorColor = zapedColors.primaryBase,
    )
    val fieldShape = RoundedCornerShape(10.dp)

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
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isEditing) "Edit event" else "New event",
                style = ZapedTypography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = zapedColors.textStrong950,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Add title", color = zapedColors.textSoft400) },
                modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                singleLine = true,
                shape = fieldShape,
                textStyle = ZapedTypography.bodyLarge,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                colors = fieldColors,
            )

            // When
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EventChip(
                        icon = CalendarIcon,
                        label = date.format(dateFormatter),
                        onClick = { showDatePicker = true },
                    )
                    AnimatedVisibility(
                        visible = !isAllDay,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EventChip(
                                icon = ClockIcon,
                                label = start.format(timeFormatter),
                                onClick = { showStartTimePicker = true },
                            )
                            Text("–", style = ZapedTypography.bodySmall, color = zapedColors.textSoft400)
                            EventChip(
                                icon = ClockIcon,
                                label = end.format(timeFormatter),
                                badge = if (endsNextDay) "+1 day" else null,
                                onClick = { showEndTimePicker = true },
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !isAllDay,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DURATION_PRESETS.forEach { minutes ->
                            DurationPill(
                                label = durationLabel(minutes),
                                selected = durationMinutes == minutes,
                                onClick = { durationMinutes = minutes },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RadiusButton))
                        .clickable(role = Role.Switch) { isAllDay = !isAllDay }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "All day",
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textStrong950,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = isAllDay,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = zapedColors.primaryBase,
                            checkedThumbColor = zapedColors.textOnAccent,
                        ),
                    )
                }
            }

            HorizontalDivider(color = zapedColors.strokeSoft200)

            if (isEditing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    CalendarDot(draftEvent.colorHex)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = draftEvent.calendarName.ifBlank { "Calendar" },
                        style = ZapedTypography.bodyMedium,
                        color = zapedColors.textStrong950,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Calendar selector
            if (!isEditing && availableCalendars.isNotEmpty()) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(RadiusButton))
                            .clickable(
                                enabled = availableCalendars.size > 1,
                                role = Role.DropdownList,
                            ) { isCalendarDropdownExpanded = true }
                            .padding(vertical = 8.dp),
                    ) {
                        CalendarDot(selectedCalendar?.colorHex)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = selectedCalendar?.name ?: "Default calendar",
                            style = ZapedTypography.bodyMedium,
                            color = zapedColors.textStrong950,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (availableCalendars.size > 1) {
                            Icon(
                                imageVector = ChevronDownIcon,
                                contentDescription = "Choose calendar",
                                tint = zapedColors.textSub600,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = isCalendarDropdownExpanded,
                        onDismissRequest = { isCalendarDropdownExpanded = false },
                        containerColor = zapedColors.bgWhite0,
                    ) {
                        availableCalendars.forEach { calendar ->
                            DropdownMenuItem(
                                text = { Text(calendar.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { CalendarDot(calendar.colorHex) },
                                onClick = {
                                    selectedCalendar = calendar
                                    isCalendarDropdownExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                placeholder = { Text("Add location", color = zapedColors.textSoft400) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = fieldShape,
                leadingIcon = {
                    Icon(
                        imageVector = LocationIcon,
                        contentDescription = null,
                        tint = zapedColors.textSub600,
                        modifier = Modifier.size(18.dp),
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Add description", color = zapedColors.textSoft400) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5,
                shape = fieldShape,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = fieldColors,
            )

            Button(
                onClick = ::save,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(RadiusButton),
                colors = ButtonDefaults.buttonColors(
                    containerColor = zapedColors.primaryBase,
                    contentColor = zapedColors.textOnAccent,
                    disabledContainerColor = zapedColors.bgWeak50,
                    disabledContentColor = zapedColors.textDisabled300,
                ),
            ) {
                Text(if (isEditing) "Save changes" else "Create event", style = ZapedTypography.labelLarge)
            }
        }
    }

    if (showDatePicker) {
        // The Material date picker works in UTC midnights, not local ones; converting with
        // the device zone shows (and saves) the wrong day east or west of UTC.
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK", color = zapedColors.primaryBase) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = zapedColors.textSub600)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = zapedColors.bgWhite0),
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = zapedColors.bgWhite0,
                    selectedDayContainerColor = zapedColors.primaryBase,
                    selectedDayContentColor = zapedColors.textOnAccent,
                    todayDateBorderColor = zapedColors.primaryBase,
                    todayContentColor = zapedColors.primaryBase,
                ),
            )
        }
    }

    if (showStartTimePicker) {
        EventTimePickerDialog(
            title = "Starts",
            initialTime = startTime,
            is24Hour = is24HourFormat,
            onDismiss = { showStartTimePicker = false },
            onConfirm = {
                startTime = it
                showStartTimePicker = false
            },
        )
    }

    if (showEndTimePicker) {
        EventTimePickerDialog(
            title = "Ends",
            initialTime = end.toLocalTime(),
            is24Hour = is24HourFormat,
            onDismiss = { showEndTimePicker = false },
            onConfirm = { picked ->
                // An end at or before the start runs into the next day.
                val minutes = Duration.between(startTime, picked).toMinutes()
                durationMinutes = if (minutes > 0) minutes else minutes + MINUTES_PER_DAY
                showEndTimePicker = false
            },
        )
    }
}

/** Clock dial (or keyboard entry) in a dialog sized to the picker, with a title. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EventTimePickerDialog(
    title: String,
    initialTime: LocalTime,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val zapedColors = LocalZapedColors.current
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = is24Hour,
    )
    var useKeyboard by remember { mutableStateOf(false) }
    val colors = TimePickerDefaults.colors(
        clockDialColor = zapedColors.bgWeak50,
        selectorColor = zapedColors.primaryBase,
        timeSelectorSelectedContainerColor = zapedColors.primaryAlpha16,
        timeSelectorSelectedContentColor = zapedColors.primaryBase,
        timeSelectorUnselectedContainerColor = zapedColors.bgWeak50,
        periodSelectorSelectedContainerColor = zapedColors.primaryAlpha16,
        periodSelectorSelectedContentColor = zapedColors.primaryBase,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = zapedColors.bgWhite0,
            tonalElevation = 6.dp,
            modifier = Modifier.width(IntrinsicSize.Min),
        ) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
            ) {
                Text(
                    text = title,
                    style = ZapedTypography.labelLarge,
                    color = zapedColors.textSub600,
                    modifier = Modifier.padding(bottom = 20.dp),
                )
                if (useKeyboard) {
                    TimeInput(state = state, colors = colors)
                } else {
                    TimePicker(state = state, colors = colors)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { useKeyboard = !useKeyboard }) {
                        Text(if (useKeyboard) "Dial" else "Type", color = zapedColors.textSub600)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = zapedColors.textSub600)
                    }
                    TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                        Text("OK", color = zapedColors.primaryBase)
                    }
                }
            }
        }
    }
}

@Composable
private fun DurationPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(50)
    val background by animateColorAsState(
        if (selected) zapedColors.primaryAlpha16 else Color.Transparent,
        label = "durationPillBackground",
    )
    val content by animateColorAsState(
        if (selected) zapedColors.primaryBase else zapedColors.textSub600,
        label = "durationPillContent",
    )
    Box(
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(1.dp, if (selected) Color.Transparent else zapedColors.strokeSoft200, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(text = label, style = ZapedTypography.bodySmall, color = content)
    }
}

@Composable
private fun CalendarDot(colorHex: String?) {
    val zapedColors = LocalZapedColors.current
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(parseCalendarColor(colorHex) ?: zapedColors.primaryBase),
    )
}

@Composable
private fun EventChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    Row(
        modifier = modifier
            .clip(shape)
            .background(zapedColors.bgWhite0)
            .border(1.dp, zapedColors.strokeSoft200, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
            style = ZapedTypography.bodyMedium,
            color = zapedColors.textStrong950,
            maxLines = 1,
        )
        if (badge != null) {
            Text(
                text = badge,
                style = ZapedTypography.labelSmall,
                color = zapedColors.primaryBase,
                maxLines = 1,
            )
        }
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
