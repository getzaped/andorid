package com.orblabs.zaped.feature.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.R
import com.orblabs.zaped.components.ZapedTopBar
import com.orblabs.zaped.feature.calendar.components.EventTimePickerDialog
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTheme
import com.orblabs.zaped.theme.ZapedTypography
import com.orblabs.zaped.theme.zapedShadow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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

private val ChevronDownIcon = placeholderIcon("ChevronDown") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6f, 9f)
        lineTo(12f, 15f)
        lineTo(18f, 9f)
    }
}

private val CloseIcon = placeholderIcon("Close") {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
    ) {
        moveTo(6f, 6f)
        lineTo(18f, 18f)
        moveTo(18f, 6f)
        lineTo(6f, 18f)
    }
}

// --- Data Models ---

internal enum class TaskGroupKind {
    OVERDUE,
    TODAY,
    TOMORROW,
    UPCOMING,
    NO_DATE,
    COMPLETED,
}

data class TaskItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    /** "Today", "Tomorrow", "Mon, Dec 1"…; null when the task has no date. */
    val dateText: String?,
    val timeText: String?,
    /** 1 = high, 2 = medium, 3 = low, 0 = none. */
    val priority: Int,
    val isOverdue: Boolean,
    /** Created locally, not yet confirmed by the server. */
    val isPending: Boolean = false,
    val date: LocalDate? = null,
    val time: LocalTime? = null,
)

internal data class TaskGroup(
    val kind: TaskGroupKind,
    val title: String,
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

private data class PriorityOption(val value: Int, val label: String)

private val PriorityOptions = listOf(
    PriorityOption(TaskPriority.NONE, "None"),
    PriorityOption(TaskPriority.HIGH, "P1 High"),
    PriorityOption(TaskPriority.MEDIUM, "P2 Medium"),
    PriorityOption(TaskPriority.LOW, "P3 Low"),
)

@Composable
private fun priorityColor(priority: Int): Color {
    val zapedColors = LocalZapedColors.current
    return when (priority) {
        TaskPriority.HIGH -> zapedColors.priorityHigh
        TaskPriority.MEDIUM -> zapedColors.priorityMedium
        TaskPriority.LOW -> zapedColors.priorityLow
        else -> zapedColors.textSub600
    }
}

// --- Screen ---

@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.message.collect { message ->
            when (message) {
                is TasksMessage.Info -> snackbarHostState.showSnackbar(message.text)
                is TasksMessage.Deleted -> {
                    // Only one undo at a time: a newer delete replaces the older prompt.
                    snackbarHostState.currentSnackbarData?.dismiss()
                    launch {
                        val result = snackbarHostState.showSnackbar(
                            message = if (message.title.isBlank()) "Task deleted" else "Deleted “${message.title}”",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(message.taskId)
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        TasksContent(
            uiState = uiState,
            onTaskCheckedChange = viewModel::toggleTaskCompletion,
            onSaveTask = viewModel::saveTask,
            onDeleteTask = viewModel::deleteTask,
            onRefresh = viewModel::refresh,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                // Clear the floating bottom bar.
                .padding(bottom = 88.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasksContent(
    uiState: TasksUiState,
    onTaskCheckedChange: (taskId: String, isChecked: Boolean) -> Unit,
    onSaveTask: (taskId: String?, draft: TaskDraft) -> Unit,
    onDeleteTask: (taskId: String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }
    var showCompleted by rememberSaveable { mutableStateOf(false) }

    val subtitleText = when {
        uiState.isLoading -> " "
        uiState.openCount == 0 -> "All clear"
        uiState.overdueCount > 0 -> "${uiState.openCount} open · ${uiState.overdueCount} overdue"
        else -> "${uiState.openCount} open"
    }

    val visibleGroups = remember(uiState.groups, selectedFilter) {
        when (selectedFilter) {
            TaskFilter.ALL -> uiState.groups
            TaskFilter.TODAY -> uiState.groups.filter { it.kind == TaskGroupKind.TODAY }
            TaskFilter.OVERDUE -> uiState.groups.filter { it.kind == TaskGroupKind.OVERDUE }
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
            todayCount = uiState.todayCount,
            overdueCount = uiState.overdueCount,
            onFilterSelected = { selectedFilter = it },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
        )

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            when {
                uiState.isLoading -> TasksSkeleton()
                visibleGroups.none { it.kind != TaskGroupKind.COMPLETED } &&
                    (selectedFilter != TaskFilter.ALL || visibleGroups.isEmpty()) -> EmptyTasksState(
                    filter = selectedFilter,
                    onAddTask = { showAddSheet = true },
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 120.dp),
                ) {
                    visibleGroups.forEach { group ->
                        val isCompletedGroup = group.kind == TaskGroupKind.COMPLETED
                        item(key = "header_${group.kind}") {
                            TaskGroupHeader(
                                group = group,
                                expanded = !isCompletedGroup || showCompleted,
                                onToggle = if (isCompletedGroup) {
                                    { showCompleted = !showCompleted }
                                } else {
                                    null
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }
                        if (!isCompletedGroup || showCompleted) {
                            group.tasks.forEach { task ->
                                item(key = task.id) {
                                    SwipeableTaskRow(
                                        task = task,
                                        onToggle = { checked -> onTaskCheckedChange(task.id, checked) },
                                        onDelete = { onDeleteTask(task.id) },
                                        onClick = { editingTask = task },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        TaskSheet(
            task = null,
            onDismiss = { showAddSheet = false },
            onSave = { draft -> onSaveTask(null, draft) },
        )
    }
    editingTask?.let { task ->
        TaskSheet(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { draft -> onSaveTask(task.id, draft) },
            onDelete = { onDeleteTask(task.id) },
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
    todayCount: Int,
    overdueCount: Int,
    onFilterSelected: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(percent = 50)
    val overdueRed = MaterialTheme.colorScheme.error

    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TaskFilter.entries.forEach { filter ->
            val selected = filter == selectedFilter
            val isOverdueFilter = filter == TaskFilter.OVERDUE
            val count = when (filter) {
                TaskFilter.TODAY -> todayCount
                TaskFilter.OVERDUE -> overdueCount
                TaskFilter.ALL -> 0
            }

            val contentColor by animateColorAsState(
                when {
                    isOverdueFilter && (selected || count > 0) -> overdueRed
                    selected -> zapedColors.bgWhite0
                    else -> zapedColors.textSub600
                },
                label = "filterContent",
            )
            val backgroundColor by animateColorAsState(
                when {
                    selected && isOverdueFilter -> overdueRed.copy(alpha = 0.1f)
                    selected -> zapedColors.bgStrong950
                    else -> zapedColors.bgWhite0
                },
                label = "filterBackground",
            )
            val borderColor = when {
                selected && isOverdueFilter -> overdueRed.copy(alpha = 0.5f)
                selected -> Color.Transparent
                else -> zapedColors.strokeSoft200
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(shape)
                    .background(backgroundColor)
                    .border(1.dp, borderColor, shape)
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onFilterSelected(filter) },
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                if (count > 0) {
                    Text(
                        text = count.toString(),
                        style = ZapedTypography.labelMedium,
                        color = contentColor.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskGroupHeader(
    group: TaskGroup,
    expanded: Boolean,
    onToggle: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val color = if (group.kind == TaskGroupKind.OVERDUE) MaterialTheme.colorScheme.error else zapedColors.textSub600
    val chevronRotation by animateFloatAsState(if (expanded) 0f else -90f, label = "groupChevron")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onToggle != null) Modifier.clickable(role = Role.Button, onClick = onToggle) else Modifier)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = group.title,
            style = ZapedTypography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
        Text(
            text = group.tasks.size.toString(),
            style = ZapedTypography.labelMedium,
            color = zapedColors.textSoft400,
        )
        if (onToggle != null) {
            Icon(
                imageVector = ChevronDownIcon,
                contentDescription = if (expanded) "Hide completed" else "Show completed",
                tint = zapedColors.textSoft400,
                modifier = Modifier.size(14.dp).rotate(chevronRotation),
            )
        }
    }
}

/**
 * Swipe right to delete (undoable), swipe left to complete or reopen. Completing snaps the
 * row back; the list then moves it to Completed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskRow(
    task: TaskItem,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val haptics = LocalHapticFeedback.current
    // The swipe state outlives recompositions, so read the latest task and callbacks.
    val currentTask by rememberUpdatedState(task)
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnDelete by rememberUpdatedState(onDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    currentOnDelete()
                    true
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentOnToggle(!currentTask.isCompleted)
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = !task.isPending,
        enableDismissFromEndToStart = !task.isPending,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isDelete = direction == SwipeToDismissBoxValue.StartToEnd
            val background = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.error
                SwipeToDismissBoxValue.EndToStart -> Color(0xFF1DAF61)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background)
                    .padding(horizontal = 24.dp),
                contentAlignment = if (isDelete) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Text(
                        text = when {
                            isDelete -> "Delete"
                            task.isCompleted -> "Reopen"
                            else -> "Done"
                        },
                        color = zapedColors.textWhite0,
                        style = ZapedTypography.labelLarge,
                    )
                }
            }
        },
    ) {
        TaskRow(task = task, onToggle = onToggle, onClick = onClick)
    }
}

@Composable
private fun TaskRow(
    task: TaskItem,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val haptics = LocalHapticFeedback.current
    val contentAlpha by animateFloatAsState(
        targetValue = when {
            task.isPending -> 0.6f
            task.isCompleted -> 0.5f
            else -> 1f
        },
        label = "taskAlpha",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(zapedColors.bgWhite0)
            .clickable(enabled = !task.isPending, onClick = onClick)
            .padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Its own 48dp target, so tapping the row edits and tapping the circle completes.
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = !task.isPending,
                    role = Role.Checkbox,
                    onClickLabel = if (task.isCompleted) "Mark not done" else "Mark done",
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle(!task.isCompleted)
                },
            contentAlignment = Alignment.Center,
        ) {
            TaskCheckCircle(checked = task.isCompleted, priority = task.priority)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .alpha(contentAlpha)
                .padding(vertical = 8.dp),
        ) {
            Text(
                text = task.title,
                style = ZapedTypography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = zapedColors.textStrong950,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (task.dateText != null || task.priority != TaskPriority.NONE) {
                Spacer(modifier = Modifier.height(3.dp))
                TaskMetaRow(task = task)
            }
        }
    }
}

/** Check circle; its ring takes the priority colour, like the web planner. */
@Composable
private fun TaskCheckCircle(
    checked: Boolean,
    priority: Int,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val ringColor = if (priority == TaskPriority.NONE) zapedColors.strokeSub300 else priorityColor(priority)
    val fill by animateColorAsState(
        if (checked) zapedColors.bgStrong950 else Color.Transparent,
        label = "checkFill",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "checkScale",
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(fill)
            .border(1.5.dp, if (checked) zapedColors.bgStrong950 else ringColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CheckIcon,
            contentDescription = null,
            modifier = Modifier.size(14.dp).scale(checkScale),
            tint = zapedColors.bgWhite0,
        )
    }
}

@Composable
private fun TaskMetaRow(
    task: TaskItem,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val dateColor = if (task.isOverdue) MaterialTheme.colorScheme.error else zapedColors.textSub600
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        task.dateText?.let { date ->
            TaskMetaItem(
                icon = CalendarIcon,
                text = task.timeText?.let { "$date · $it" } ?: date,
                color = dateColor,
            )
        }
        if (task.priority != TaskPriority.NONE) {
            TaskMetaItem(icon = FlagIcon, text = "P${task.priority}", color = priorityColor(task.priority))
        }
    }
}

@Composable
private fun TaskMetaItem(
    icon: ImageVector,
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = color,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, style = ZapedTypography.bodySmall, color = color)
    }
}

@Composable
private fun EmptyTasksState(
    filter: TaskFilter,
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    val message = when (filter) {
        TaskFilter.ALL -> "No tasks yet"
        TaskFilter.TODAY -> "Nothing due today"
        TaskFilter.OVERDUE -> "Nothing overdue"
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
        if (filter != TaskFilter.OVERDUE) {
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
}

@Composable
private fun TasksSkeleton() {
    val zapedColors = LocalZapedColors.current
    val transition = rememberInfiniteTransition(label = "tasksSkeleton")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "tasksSkeletonPulse",
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp).alpha(pulse),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        repeat(5) { index ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(zapedColors.bgSoft200))
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .width(if (index % 2 == 0) 200.dp else 150.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(zapedColors.bgSoft200)
                    )
                    Box(
                        Modifier
                            .width(90.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(zapedColors.bgWeak50)
                    )
                }
            }
        }
    }
}

// --- Add / edit sheet ---

/**
 * Adds a task, or edits [task] when given. The date has quick Today/Tomorrow choices; a
 * time can only be set once there is a date.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskSheet(
    task: TaskItem?,
    onDismiss: () -> Unit,
    onSave: (TaskDraft) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val zapedColors = LocalZapedColors.current
    val isEditing = task != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val titleFocus = remember { FocusRequester() }
    val today = LocalDate.now()

    var title by remember { mutableStateOf(task?.title.orEmpty()) }
    var date by remember { mutableStateOf(task?.date) }
    var time by remember { mutableStateOf(task?.time) }
    var priority by remember { mutableIntStateOf(task?.priority ?: TaskPriority.NONE) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }
    val canSave = title.isNotBlank() && !isClosing

    fun closeThen(action: () -> Unit) {
        isClosing = true
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            action()
            onDismiss()
        }
    }

    fun save() {
        if (!canSave) return
        val draft = TaskDraft(title = title, date = date, time = if (date != null) time else null, priority = priority)
        closeThen { onSave(draft) }
    }

    LaunchedEffect(Unit) {
        if (isEditing) return@LaunchedEffect
        snapshotFlow { sheetState.isVisible }.first { it }
        titleFocus.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = zapedColors.bgWhite0,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (isEditing) "Edit task" else "New task",
                style = ZapedTypography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = zapedColors.textStrong950,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("What needs to be done?", color = zapedColors.textSoft400) },
                modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                textStyle = ZapedTypography.bodyLarge,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { save() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = zapedColors.primaryBase,
                    unfocusedBorderColor = zapedColors.strokeSoft200,
                    focusedTextColor = zapedColors.textStrong950,
                    unfocusedTextColor = zapedColors.textStrong950,
                    cursorColor = zapedColors.primaryBase,
                ),
            )

            SheetSection(label = "Date") {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SelectChip(
                        label = "Today",
                        icon = SunriseIcon,
                        selected = date == today,
                        onClick = { date = if (date == today) null else today },
                    )
                    SelectChip(
                        label = "Tomorrow",
                        icon = CalendarIcon,
                        selected = date == today.plusDays(1),
                        onClick = { date = if (date == today.plusDays(1)) null else today.plusDays(1) },
                    )
                    val customDate = date?.takeIf { it != today && it != today.plusDays(1) }
                    SelectChip(
                        label = customDate?.format(SheetDateFormatter) ?: "Pick date",
                        icon = CalendarIcon,
                        selected = customDate != null,
                        onClick = { showDatePicker = true },
                    )
                }
            }

            SheetSection(label = "Time") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SelectChip(
                        label = time?.format(SheetTimeFormatter) ?: if (date == null) "Pick a date first" else "Add time",
                        icon = ClockIcon,
                        selected = time != null && date != null,
                        enabled = date != null,
                        onClick = { showTimePicker = true },
                    )
                    if (time != null && date != null) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClickLabel = "Remove time") { time = null },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = CloseIcon,
                                contentDescription = "Remove time",
                                tint = zapedColors.textSub600,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            SheetSection(label = "Priority") {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PriorityOptions.forEach { option ->
                        SelectChip(
                            label = option.label,
                            icon = if (option.value == TaskPriority.NONE) null else FlagIcon,
                            selected = priority == option.value,
                            accent = if (option.value == TaskPriority.NONE) null else priorityColor(option.value),
                            onClick = { priority = option.value },
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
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
                    Text(if (isEditing) "Save" else "Add task", style = ZapedTypography.labelLarge)
                }
                if (onDelete != null) {
                    TextButton(
                        onClick = { closeThen(onDelete) },
                        enabled = !isClosing,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Delete task", color = MaterialTheme.colorScheme.error, style = ZapedTypography.labelLarge)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        // The Material date picker works in UTC midnights; converting with the device zone
        // would show and save the wrong day.
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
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

    if (showTimePicker) {
        EventTimePickerDialog(
            title = "Time",
            initialTime = time ?: LocalTime.now().withMinute(0).withSecond(0).withNano(0).plusHours(1),
            is24Hour = false,
            onDismiss = { showTimePicker = false },
            onConfirm = {
                time = it
                showTimePicker = false
            },
        )
    }
}

private val SheetDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
private val SheetTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

@Composable
private fun SheetSection(label: String, content: @Composable () -> Unit) {
    val zapedColors = LocalZapedColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = ZapedTypography.labelMedium, color = zapedColors.textSoft400)
        content()
    }
}

@Composable
private fun SelectChip(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    accent: Color? = null,
) {
    val zapedColors = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    val tint = accent ?: zapedColors.primaryBase
    val background by animateColorAsState(
        if (selected) tint.copy(alpha = 0.12f) else zapedColors.bgWhite0,
        label = "chipBackground",
    )
    val borderColor by animateColorAsState(
        if (selected) tint.copy(alpha = 0.6f) else zapedColors.strokeSoft200,
        label = "chipBorder",
    )
    val contentColor = when {
        !enabled -> zapedColors.textDisabled300
        selected -> tint
        else -> zapedColors.textSub600
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (accent != null && enabled) accent else contentColor,
            )
        }
        Text(text = label, style = ZapedTypography.bodyMedium, color = contentColor, maxLines = 1)
    }
}

// --- Preview ---

private val previewState = TasksUiState(
    isLoading = false,
    openCount = 3,
    todayCount = 2,
    overdueCount = 1,
    groups = listOf(
        TaskGroup(
            kind = TaskGroupKind.OVERDUE,
            title = "Overdue",
            tasks = listOf(
                TaskItem("preview-1", "Draft pitch deck", false, "Yesterday", "12:00 PM", 1, true),
            ),
        ),
        TaskGroup(
            kind = TaskGroupKind.TODAY,
            title = "Today",
            tasks = listOf(
                TaskItem("preview-2", "Book dinner", false, "Today", "3:00 PM", 2, false),
                TaskItem("preview-3", "Driving lesson", false, "Today", null, 0, false),
            ),
        ),
    ),
)

@Preview(showBackground = true, widthDp = 390, heightDp = 721)
@Composable
private fun TasksContentPreview() {
    ZapedTheme {
        TasksContent(
            uiState = previewState,
            onTaskCheckedChange = { _, _ -> },
            onSaveTask = { _, _ -> },
            onDeleteTask = {},
            onRefresh = {},
        )
    }
}
