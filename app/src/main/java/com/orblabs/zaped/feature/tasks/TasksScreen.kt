package com.orblabs.zaped.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.components.ZapedButtonPrimary
import com.orblabs.zaped.components.ZapedButtonStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedTopBar
import com.orblabs.zaped.components.ZapedTaskRow
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTypography

// --- Placeholder Icons ---
private inline fun placeholderIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply(block).build()

private val FlagIcon = placeholderIcon("Flag") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(14.4f, 6f); lineTo(14f, 4f); lineTo(5f, 4f); lineTo(5f, 21f); lineTo(7f, 21f); lineTo(7f, 14f)
        lineTo(12.6f, 14f); lineTo(13f, 16f); lineTo(20f, 16f); lineTo(20f, 6f); close()
    }
}

private val ScheduleIcon = placeholderIcon("Schedule") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 2f); arcTo(10f, 10f, 0f, false, false, 2f, 12f); arcTo(10f, 10f, 0f, false, false, 12f, 22f)
        arcTo(10f, 10f, 0f, false, false, 22f, 12f); arcTo(10f, 10f, 0f, false, false, 12f, 2f); close()
        moveTo(12f, 20f); arcTo(8f, 8f, 0f, false, true, 4f, 12f); arcTo(8f, 8f, 0f, false, true, 12f, 4f)
        arcTo(8f, 8f, 0f, false, true, 20f, 12f); arcTo(8f, 8f, 0f, false, true, 12f, 20f); close()
        moveTo(12.5f, 7f); lineTo(11f, 7f); lineTo(11f, 13f); lineTo(16.2f, 16.2f); lineTo(17f, 15f); lineTo(12.5f, 12.2f); close()
    }
}

private val DateRangeIcon = placeholderIcon("DateRange") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(9f, 11f); lineTo(7f, 11f); lineTo(7f, 13f); lineTo(9f, 13f); close()
        moveTo(13f, 11f); lineTo(11f, 11f); lineTo(11f, 13f); lineTo(13f, 13f); close()
        moveTo(17f, 11f); lineTo(15f, 11f); lineTo(15f, 13f); lineTo(17f, 13f); close()
        moveTo(19f, 4f); lineTo(18f, 4f); lineTo(18f, 2f); lineTo(16f, 2f); lineTo(16f, 4f); lineTo(8f, 4f)
        lineTo(8f, 2f); lineTo(6f, 2f); lineTo(6f, 4f); lineTo(5f, 4f); arcTo(2f, 2f, 0f, false, false, 3f, 6f)
        lineTo(3f, 20f); arcTo(2f, 2f, 0f, false, false, 5f, 22f); lineTo(19f, 22f)
        arcTo(2f, 2f, 0f, false, false, 21f, 20f); lineTo(21f, 6f); arcTo(2f, 2f, 0f, false, false, 19f, 4f); close()
        moveTo(19f, 20f); lineTo(5f, 20f); lineTo(5f, 9f); lineTo(19f, 9f); close()
    }
}

private val PRHubIcon = placeholderIcon("PRHub") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(18f, 15f); arcTo(3f, 3f, 0f, false, false, 15f, 18f); arcTo(3f, 3f, 0f, false, false, 18f, 21f)
        arcTo(3f, 3f, 0f, false, false, 21f, 18f); arcTo(3f, 3f, 0f, false, false, 18f, 15f); close()
        moveTo(6f, 3f); arcTo(3f, 3f, 0f, false, false, 3f, 6f); arcTo(3f, 3f, 0f, false, false, 6f, 9f)
        arcTo(3f, 3f, 0f, false, false, 9f, 6f); arcTo(3f, 3f, 0f, false, false, 6f, 3f); close()
        moveTo(6f, 15f); arcTo(3f, 3f, 0f, false, false, 3f, 18f); arcTo(3f, 3f, 0f, false, false, 6f, 21f)
        arcTo(3f, 3f, 0f, false, false, 9f, 18f); arcTo(3f, 3f, 0f, false, false, 6f, 15f); close()
        moveTo(7f, 9f); lineTo(7f, 15f); lineTo(5f, 15f); lineTo(5f, 9f); close()
        moveTo(16f, 15f); lineTo(16f, 11f); arcTo(4f, 4f, 0f, false, false, 12f, 7f); lineTo(9f, 7f)
        lineTo(9f, 5f); lineTo(12f, 5f); arcTo(6f, 6f, 0f, false, true, 18f, 11f); lineTo(18f, 15f); close()
    }
}

private val RepeatIcon = placeholderIcon("Repeat") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(7f, 7f); lineTo(15f, 7f); lineTo(15f, 10f); lineTo(19f, 6f); lineTo(15f, 2f); lineTo(15f, 5f)
        lineTo(5f, 5f); lineTo(5f, 11f); lineTo(7f, 11f); close()
        moveTo(17f, 17f); lineTo(9f, 17f); lineTo(9f, 14f); lineTo(5f, 18f); lineTo(9f, 22f); lineTo(9f, 19f)
        lineTo(19f, 19f); lineTo(19f, 13f); lineTo(17f, 13f); close()
    }
}

private val AddIcon = placeholderIcon("Add") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(19f, 13f); lineTo(13f, 13f); lineTo(13f, 19f); lineTo(11f, 19f); lineTo(11f, 13f)
        lineTo(5f, 13f); lineTo(5f, 11f); lineTo(11f, 11f); lineTo(11f, 5f); lineTo(13f, 5f)
        lineTo(13f, 11f); lineTo(19f, 11f); lineTo(19f, 13f); close()
    }
}

// --- Data Models ---

data class TaskItem(
    val id: Int,
    val title: String,
    val isCompleted: Boolean,
    val timeText: String,
    val timeIcon: ImageVector,
    val priorityText: String,
    val priorityIcon: ImageVector = FlagIcon,
    val overdue: Boolean = false,
    val isUnscheduled: Boolean = false,
)

data class TaskGroup(
    val title: String,
    val isOverdue: Boolean,
    val tasks: List<TaskItem>
)

// --- Screen ---

@Composable
fun TasksScreen(modifier: Modifier = Modifier) {
    val zapedColors = LocalZapedColors.current

    // Dummy data matching the HTML structure without categories
    var showAddSheet by remember { mutableStateOf(false) }
    var taskGroups by remember {
        mutableStateOf(
            listOf(
                TaskGroup(
                    title = "Overdue",
                    isOverdue = true,
                    tasks = listOf(
                        TaskItem(
                            id = 1,
                            title = "Send invoice to Northwind",
                            isCompleted = false,
                            timeText = "Yesterday",
                            timeIcon = DateRangeIcon,
                            priorityText = "P1",
                            overdue = true
                        )
                    )
                ),
                TaskGroup(
                    title = "Today",
                    isOverdue = false,
                    tasks = listOf(
                        TaskItem(
                            id = 2,
                            title = "Prep slides for design crit",
                            isCompleted = true,
                            timeText = "10:00",
                            timeIcon = ScheduleIcon,
                            priorityText = "P2"
                        ),
                        TaskItem(
                            id = 3,
                            title = "Draft pitch deck",
                            isCompleted = false,
                            timeText = "~2h · unscheduled",
                            timeIcon = ScheduleIcon,
                            priorityText = "P1",
                            isUnscheduled = true
                        ),
                        TaskItem(
                            id = 4,
                            title = "Review Priya's PR #482",
                            isCompleted = false,
                            timeText = "GitHub",
                            timeIcon = PRHubIcon,
                            priorityText = "P2"
                        ),
                        TaskItem(
                            id = 5,
                            title = "Book flights to Lisbon",
                            isCompleted = false,
                            timeText = "Before Fri",
                            timeIcon = RepeatIcon,
                            priorityText = "P3"
                        )
                    )
                ),
                TaskGroup(
                    title = "Tomorrow",
                    isOverdue = false,
                    tasks = listOf() // 2 items in HTML, leaving empty to just show group header
                ),
                TaskGroup(
                    title = "Unassigned",
                    isOverdue = false,
                    tasks = listOf()
                )
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(zapedColors.bgWhite0)
    ) {
        // Header (Title and Subtitle)
        ZapedTopBar(
            title = "Tasks",
            subtitle = "5 open · 1 overdue"
        ) {
            IconButton(onClick = { showAddSheet = true }) {
                Icon(
                    imageVector = AddIcon,
                    contentDescription = "Add Task",
                    tint = zapedColors.textStrong950
                )
            }
        }

        // Task List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            taskGroups.forEach { group ->
                // Group Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.title,
                            style = ZapedTypography.titleSmall,
                            color = if (group.isOverdue) zapedColors.textSub600 else zapedColors.textSub600 // Can adjust style if needed
                        )
                        val count = if (group.title == "Tomorrow") "2" else group.tasks.size.toString()
                        Text(
                            text = count,
                            style = ZapedTypography.bodySmall,
                            color = zapedColors.textSub600
                        )
                    }
                }

                // Group Tasks
                items(group.tasks) { task ->
                    ZapedTaskRow(
                        title = task.title,
                        checked = task.isCompleted,
                        onCheckedChange = { isChecked ->
                            // Simple local toggle logic
                            taskGroups = taskGroups.map { g ->
                                g.copy(tasks = g.tasks.map { t ->
                                    if (t.id == task.id) t.copy(isCompleted = isChecked) else t
                                })
                            }
                        },
                        metaContent = {
                            TaskMetadataRow(task = task)
                        }
                    )
                }
            }

            // Spacer at bottom to account for BottomBar
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (showAddSheet) {
        AddTaskBottomSheet(
            onDismiss = { showAddSheet = false },
            onSaveTask = { title, _, _, _, priority ->
                val newTask = TaskItem(
                    id = (taskGroups.flatMap { it.tasks }.maxOfOrNull { it.id } ?: 0) + 1,
                    title = title,
                    isCompleted = false,
                    timeText = "Just now",
                    timeIcon = ScheduleIcon,
                    priorityText = "P$priority"
                )
                // Defaulting to "Today" for demo purposes
                taskGroups = taskGroups.map { group ->
                    if (group.title == "Today") {
                        group.copy(tasks = group.tasks + newTask)
                    } else group
                }
            }
        )
    }
}

// --- Custom Components ---

@Composable
fun TaskMetadataRow(task: TaskItem) {
    val zc = LocalZapedColors.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        // Time / Status
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = task.timeIcon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = if (task.isUnscheduled) zc.primaryBase else zc.textSub600
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = task.timeText,
                style = ZapedTypography.bodySmall,
                color = if (task.isUnscheduled) zc.primaryBase else zc.textSub600
            )
        }

        // Priority
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = task.priorityIcon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = zc.textSub600
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = task.priorityText,
                style = ZapedTypography.bodySmall,
                color = zc.textSub600
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun TasksScreenPreview() {
    TasksScreen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    onDismiss: () -> Unit,
    onSaveTask: (title: String, dateMillis: Long?, hour: Int?, minute: Int?, priority: Int) -> Unit
) {
    val zapedColors = LocalZapedColors.current
    var title by remember { mutableStateOf("") }
    
    // Priority: 1 (Low), 2 (Medium), 3 (High)
    var priority by remember { mutableStateOf(1) }
    
    // Date & Time
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = zapedColors.bgWhite0,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "New Task",
                style = MaterialTheme.typography.titleLarge,
                color = zapedColors.textStrong950,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("What needs to be done?", color = zapedColors.textSub600) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = zapedColors.primaryBase,
                    unfocusedBorderColor = zapedColors.strokeSoft200,
                    focusedTextColor = zapedColors.textStrong950,
                    unfocusedTextColor = zapedColors.textStrong950
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Date & Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ZapedButtonStroke(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(DateRangeIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (selectedDateMillis != null) "Date Selected" else "Date")
                }
                
                ZapedButtonStroke(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(ScheduleIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (selectedHour != null) String.format(java.util.Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute) else "Time")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Priority
            Text("Priority", style = ZapedTypography.titleSmall, color = zapedColors.textStrong950)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 2, 3).forEach { p ->
                    val isSelected = priority == p
                    val label = when(p) {
                        3 -> "P3 (High)"
                        2 -> "P2 (Medium)"
                        else -> "P1 (Low)"
                    }
                    val bgColor = if (isSelected) zapedColors.textStrong950 else zapedColors.bgWhite0
                    val textColor = if (isSelected) zapedColors.bgWhite0 else zapedColors.textStrong950
                    
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(RadiusButton))
                            .background(bgColor)
                            .clickable { priority = p }
                            .then(
                                if (!isSelected) Modifier.background(zapedColors.bgWhite0).padding(1.dp).background(zapedColors.bgWhite0) 
                                else Modifier
                            )
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(label, color = textColor, style = ZapedTypography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            // Save
            ZapedButtonPrimary(
                onClick = { 
                    onSaveTask(title, selectedDateMillis, selectedHour, selectedMinute, priority)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Task")
            }
        }
    }
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            title = { Text("Select Time") },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}