package com.orblabs.zaped.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.orblabs.zaped.R
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.components.ZapedButtonLighter
import com.orblabs.zaped.components.ZapedButtonPrimary
import com.orblabs.zaped.components.ZapedButtonStroke
import com.orblabs.zaped.components.ZapedTopBar
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTheme
import com.orblabs.zaped.theme.ZapedTypography
import com.orblabs.zaped.theme.zapedShadow

// --- Icons ---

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

private val PlusIcon = placeholderIcon("Plus") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
    ) {
        moveTo(12f, 4.5f)
        lineTo(12f, 19.5f)
        moveTo(4.5f, 12f)
        lineTo(19.5f, 12f)
    }
}

private val FlagIcon = placeholderIcon("Flag") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(5f, 2f)
        lineTo(20f, 2f)
        lineTo(17.5f, 9f)
        lineTo(20f, 16f)
        lineTo(6.5f, 16f)
        lineTo(6.5f, 21f)
        lineTo(5f, 21f)
        close()
    }
}

private val CalendarIcon = placeholderIcon("Calendar") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.6f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6f, 5f)
        lineTo(18f, 5f)
        quadTo(20f, 5f, 20f, 7f)
        lineTo(20f, 20f)
        quadTo(20f, 22f, 18f, 22f)
        lineTo(6f, 22f)
        quadTo(4f, 22f, 4f, 20f)
        lineTo(4f, 7f)
        quadTo(4f, 5f, 6f, 5f)
        close()
        moveTo(4f, 10f)
        lineTo(20f, 10f)
        moveTo(8f, 3f)
        lineTo(8f, 7f)
        moveTo(16f, 3f)
        lineTo(16f, 7f)
    }
}

private val ClockIcon = placeholderIcon("Clock") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.6f,
        strokeLineCap = StrokeCap.Round,
    ) {
        moveTo(12f, 3f)
        arcTo(9f, 9f, 0f, false, true, 12f, 21f)
        arcTo(9f, 9f, 0f, false, true, 12f, 3f)
        moveTo(12f, 7f)
        lineTo(12f, 12.5f)
        lineTo(16f, 14.5f)
    }
}

private val SunriseIcon = placeholderIcon("Sunrise") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.7f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(3.5f, 20f)
        lineTo(20.5f, 20f)
        moveTo(9f, 17f)
        arcTo(3f, 3f, 0f, false, true, 15f, 17f)
        moveTo(4f, 17f)
        lineTo(5.75f, 17f)
        moveTo(18.25f, 17f)
        lineTo(20f, 17f)
        moveTo(6.5f, 14.5f)
        lineTo(5.25f, 13.25f)
        moveTo(17.5f, 14.5f)
        lineTo(18.75f, 13.25f)
        moveTo(12f, 8f)
        lineTo(12f, 3.5f)
        moveTo(9.5f, 6f)
        lineTo(12f, 3.5f)
        lineTo(14.5f, 6f)
    }
}

private val CheckIcon = placeholderIcon("Check") {
    path(fill = SolidColor(Color.Black)) {
        moveTo(9f, 16.2f)
        lineTo(4.8f, 12f)
        lineTo(3.4f, 13.4f)
        lineTo(9f, 19f)
        lineTo(20.6f, 7.4f)
        lineTo(19.2f, 6f)
        close()
    }
}

// --- Data Models ---

internal enum class TaskGroupKind {
    OVERDUE,
    TODAY,
    TOMORROW,
    LATER,
}

data class TaskItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val dateText: String,
    val timeText: String?,
    val priority: Int,
    val isOverdue: Boolean,
)

internal data class TaskGroup(
    val kind: TaskGroupKind,
    val title: String,
    val isOverdue: Boolean,
    val tasks: List<TaskItem>,
)

private enum class TaskFilter(
    val label: String,
    val icon: ImageVector?,
) {
    ALL("All", null),
    TODAY("Today", SunriseIcon),
    OVERDUE("Overdue", ClockIcon),
}

// --- Screen ---

@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TasksContent(
        taskGroups = uiState.taskGroups,
        onTaskCheckedChange = viewModel::toggleTaskCompletion,
        onSaveTask = viewModel::addTask,
        onDeleteTask = viewModel::deleteTask,
        modifier = modifier,
    )
}

@Composable
private fun TasksContent(
    taskGroups: List<TaskGroup>,
    onTaskCheckedChange: (taskId: String, isChecked: Boolean) -> Unit,
    onSaveTask: (title: String, dateMillis: Long?, hour: Int?, minute: Int?, priority: Int) -> Unit,
    onDeleteTask: (taskId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }

    val allTasks = taskGroups.flatMap { group -> group.tasks }
    val openCount = allTasks.count { !it.isCompleted }
    val overdueCount = allTasks.count { it.isOverdue && !it.isCompleted }
    val subtitleText = when {
        openCount == 0 -> "No open tasks"
        overdueCount > 0 -> "$openCount open · $overdueCount overdue"
        else -> "$openCount open"
    }

    val visibleTasks = remember(taskGroups, selectedFilter) {
        when (selectedFilter) {
            TaskFilter.ALL -> taskGroups.flatMap { group -> group.tasks }
            TaskFilter.TODAY -> taskGroups
                .firstOrNull { group -> group.kind == TaskGroupKind.TODAY }
                ?.tasks
                .orEmpty()
            TaskFilter.OVERDUE -> taskGroups
                .firstOrNull { group -> group.kind == TaskGroupKind.OVERDUE }
                ?.tasks
                .orEmpty()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(zapedColors.bgWhite0),
    ) {
        ZapedTopBar(
            title = "Tasks",
            subtitle = subtitleText,
            modifier = Modifier.statusBarsPadding().padding(horizontal = 4.dp),
        ) {
            AddTaskButton(onClick = { showAddSheet = true })
        }

        TaskFilterRow(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
        )

        if (visibleTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                EmptyTasksState(
                    filter = selectedFilter,
                    onAddTask = { showAddSheet = true },
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 100.dp),
            ) {
                items(visibleTasks, key = { task -> task.id }) { task ->
                    var hasDeleted by remember { mutableStateOf(false) }
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.StartToEnd && !hasDeleted) {
                                hasDeleted = true
                                onDeleteTask(task.id)
                                true
                            } else {
                                false
                            }
                        },
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val zapedColors = LocalZapedColors.current
                            val isDeleting = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                            val color = if (isDeleting) zapedColors.priorityHigh else zapedColors.bgWhite0
                            val textColor = if (isDeleting) zapedColors.textOnAccent else zapedColors.bgWhite0
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(color)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = "Delete",
                                    color = textColor,
                                    style = ZapedTypography.labelLarge,
                                )
                            }
                        },
                        content = {
                            TaskRow(
                                task = task,
                                onCheckedChange = { isChecked ->
                                    onTaskCheckedChange(task.id, isChecked)
                                },
                            )
                        },
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddTaskBottomSheet(
            onDismiss = { showAddSheet = false },
            onSaveTask = onSaveTask,
        )
    }
}

// --- Task Screen Components ---

@Composable
private fun AddTaskButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .size(32.dp)
            .zapedShadow(zapedColors.shadowXs, shape)
            .clip(shape)
            .background(zapedColors.bgWhite0)
            .border(1.dp, zapedColors.strokeSoft200, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = PlusIcon,
            contentDescription = "Add task",
            modifier = Modifier.size(14.dp),
            tint = zapedColors.textSub600,
        )
    }
}

@Composable
private fun TaskFilterRow(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(percent = 50)

    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TaskFilter.entries.forEach { filter ->
            val selected = filter == selectedFilter
            val isOverdueFilter = filter == TaskFilter.OVERDUE
            val overdueRed = Color(0xFFFB3748)
            val overdueBorder = Color(0xFFFF383C)
            val overdueFill = Color(0xFFFFEBEC)

            val contentColor = when {
                selected && isOverdueFilter -> overdueRed
                selected -> zapedColors.bgWhite0
                isOverdueFilter -> overdueRed
                else -> zapedColors.textSub600
            }
            val backgroundColor = when {
                selected && isOverdueFilter -> overdueFill
                selected -> zapedColors.bgStrong950
                else -> zapedColors.bgWhite0
            }
            val borderColor = when {
                selected && isOverdueFilter -> overdueBorder
                selected -> null
                else -> zapedColors.strokeSoft200
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(shape)
                    .background(backgroundColor)
                    .then(
                        if (borderColor == null) {
                            Modifier
                        } else {
                            Modifier.border(1.dp, borderColor, shape)
                        },
                    )
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onFilterSelected(filter) },
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                filter.icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = contentColor,
                    )
                }
                Text(
                    text = filter.label,
                    style = ZapedTypography.labelLarge,
                    color = contentColor,
                )
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: TaskItem,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val highlightOverdue = task.isOverdue && !task.isCompleted

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (highlightOverdue) zapedColors.bgWeak50 else zapedColors.bgWhite0)
            .toggleable(
                value = task.isCompleted,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.Top,
    ) {
        TaskCheckCircle(checked = task.isCompleted)

        Spacer(modifier = Modifier.width(17.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = task.title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = ZapedTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (task.isCompleted) zapedColors.textSoft400 else zapedColors.textStrong950,
                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.width(14.dp))

                PriorityTag(priority = task.priority)

                if (highlightOverdue) {
                    Spacer(modifier = Modifier.width(10.dp))
                    OverdueTag()
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            TaskMetaRow(
                task = task,
                modifier = Modifier.alpha(if (task.isCompleted) 0.5f else 1f),
            )
        }
    }
}

@Composable
private fun TaskCheckCircle(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (checked) zapedColors.bgStrong950 else zapedColors.bgSub300),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = CheckIcon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = zapedColors.bgWhite0,
            )
        }
    }
}

@Composable
private fun PriorityTag(
    priority: Int,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val color = when (priority) {
        3 -> zapedColors.priorityHigh
        2 -> zapedColors.priorityMedium
        else -> zapedColors.priorityLow
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = FlagIcon,
            contentDescription = "Priority $priority",
            modifier = Modifier.size(12.dp),
            tint = color,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "P$priority",
            style = ZapedTypography.labelLarge,
            color = color,
        )
    }
}

@Composable
private fun OverdueTag(
    modifier: Modifier = Modifier,
) {
    val errorColor = MaterialTheme.colorScheme.error

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = ClockIcon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = errorColor,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Overdue",
            style = ZapedTypography.bodyMedium,
            color = errorColor,
        )
    }
}

@Composable
private fun TaskMetaRow(
    task: TaskItem,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TaskMetaItem(icon = CalendarIcon, text = task.dateText)
        task.timeText?.let { time ->
            TaskMetaItem(icon = ClockIcon, text = time)
        }
    }
}

@Composable
private fun TaskMetaItem(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = zapedColors.textSub600,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = ZapedTypography.bodySmall,
            color = zapedColors.textSub600,
        )
    }
}

@Composable
private fun EmptyTasksState(
    filter: TaskFilter,
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    if (filter == TaskFilter.OVERDUE) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Nothing overdue",
                style = ZapedTypography.bodyMedium,
                color = zapedColors.textSub600,
            )
        }
        return
    }

    val message = when (filter) {
        TaskFilter.ALL -> "No tasks yet"
        TaskFilter.TODAY -> "Nothing due today"
        TaskFilter.OVERDUE -> ""
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.empty_tasks_illustration),
            contentDescription = null,
            modifier = Modifier.size(88.dp),
        )

        Text(
            text = message,
            style = ZapedTypography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = zapedColors.textSub600,
        )

        val buttonShape = RoundedCornerShape(8.dp)
        Row(
            modifier = Modifier
                .clip(buttonShape)
                .background(zapedColors.bgWhite0)
                .border(1.dp, zapedColors.strokeSoft200, buttonShape)
                .clickable(role = Role.Button, onClick = onAddTask)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = PlusIcon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = zapedColors.textSub600,
            )
            Text(
                text = "New task",
                style = ZapedTypography.bodyMedium,
                color = zapedColors.textSub600,
            )
        }
    }
}

// --- Preview ---

private val previewTaskGroups = listOf(
    TaskGroup(
        kind = TaskGroupKind.OVERDUE,
        title = "Overdue",
        isOverdue = true,
        tasks = listOf(
            TaskItem(
                id = "preview-1",
                title = "Draft pitch deck",
                isCompleted = false,
                dateText = "Yesterday",
                timeText = "12:00 PM",
                priority = 1,
                isOverdue = true,
            ),
        ),
    ),
    TaskGroup(
        kind = TaskGroupKind.TODAY,
        title = "Today",
        isOverdue = false,
        tasks = listOf(
            TaskItem(
                id = "preview-2",
                title = "Date",
                isCompleted = false,
                dateText = "12/09/2026",
                timeText = "3:00 PM",
                priority = 3,
                isOverdue = false,
            ),
            TaskItem(
                id = "preview-3",
                title = "Driving",
                isCompleted = false,
                dateText = "13/09/2026",
                timeText = "6:00 PM",
                priority = 2,
                isOverdue = false,
            ),
        ),
    ),
)

@Preview(showBackground = true, widthDp = 390, heightDp = 721)
@Composable
private fun TasksContentPreview() {
    ZapedTheme {
        TasksContent(
            taskGroups = previewTaskGroups,
            onTaskCheckedChange = { _, _ -> },
            onSaveTask = { _, _, _, _, _ -> },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    onDismiss: () -> Unit,
    onSaveTask: (title: String, dateMillis: Long?, hour: Int?, minute: Int?, priority: Int) -> Unit,
) {
    val zapedColors = LocalZapedColors.current
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(1) }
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "New task",
                style = ZapedTypography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFF5C5C5C),
                modifier = Modifier.padding(bottom = 12.dp),
            )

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
                    unfocusedTextColor = zapedColors.textStrong950,
                ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Date + Time + Priority label row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChipButton(
                    icon = CalendarIcon,
                    label = selectedDateMillis?.let {
                        java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
                    } ?: "Date",
                    onClick = { showDatePicker = true },
                )
                ChipButton(
                    icon = ClockIcon,
                    label = if (selectedHour != null) String.format(java.util.Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute) else "Time",
                    onClick = { showTimePicker = true },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Priority",
                style = ZapedTypography.bodySmall,
                color = zapedColors.textSoft400,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Priority chips row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(1, 2, 3).forEach { option ->
                    val isSelected = priority == option
                    val label = when (option) {
                        1 -> "P1 (Low)"
                        2 -> "P2 (Medium)"
                        else -> "P3 (High)"
                    }
                    val color = when (option) {
                        3 -> zapedColors.priorityHigh
                        2 -> zapedColors.priorityMedium
                        else -> zapedColors.priorityLow
                    }
                    val chipShape = RoundedCornerShape(8.dp)
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(if (isSelected) zapedColors.bgWhite0 else Color(0x00FFFFFF))
                            .then(
                                if (isSelected) {
                                    Modifier.border(1.dp, color, chipShape)
                                } else {
                                    Modifier.border(1.dp, zapedColors.strokeSoft200, chipShape)
                                },
                            )
                            .clickable { priority = option }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = FlagIcon,
                            contentDescription = null,
                            modifier = Modifier.size(11.5.dp),
                            tint = color,
                        )
                        Text(
                            text = label,
                            style = ZapedTypography.bodySmall,
                            color = if (isSelected) color else zapedColors.textSub600,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Task button
            val canSave = title.isNotBlank()
            ZapedButtonLighter(
                onClick = {
                    if (canSave) {
                        onSaveTask(title, selectedDateMillis, selectedHour, selectedMinute, priority)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (canSave) 1f else 0.5f),
            ) {
                Text("Add Task")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePicker = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            title = { Text("Select Time") },
            text = {
                TimePicker(state = timePickerState)
            },
        )
    }
}

@Composable
private fun ChipButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = LocalZapedColors.current.textSub600,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(zapedColors.bgWhite0)
            .border(1.dp, zapedColors.strokeSoft200, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = tint,
        )
        Text(
            text = label,
            style = ZapedTypography.bodySmall,
            color = zapedColors.textSub600,
        )
    }
}
