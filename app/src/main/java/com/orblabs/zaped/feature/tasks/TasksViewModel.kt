package com.orblabs.zaped.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.data.model.Task
import com.orblabs.zaped.data.repository.TodoRepository
import com.orblabs.zaped.data.repository.TodoRepositoryImpl
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.UpdateTodoRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Priorities as the API stores them; 0 means none. */
internal object TaskPriority {
    const val NONE = 0
    const val HIGH = 1
    const val MEDIUM = 2
    const val LOW = 3
}

internal data class TasksUiState(
    val groups: List<TaskGroup> = emptyList(),
    /** First load with nothing to show yet. */
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val openCount: Int = 0,
    val todayCount: Int = 0,
    val overdueCount: Int = 0,
)

/** What the add/edit sheet produces. */
internal data class TaskDraft(
    val title: String,
    val date: LocalDate?,
    val time: LocalTime?,
    val priority: Int,
)

internal sealed interface TasksMessage {
    data class Info(val text: String) : TasksMessage
    /** A task was removed and can still be brought back. */
    data class Deleted(val taskId: String, val title: String) : TasksMessage
}

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val hasLoaded = MutableStateFlow(false)

    /** Deleted locally but not yet on the server, so Undo can bring them back. */
    private val pendingDeletes = MutableStateFlow<Set<String>>(emptySet())
    private val deleteJobs = mutableMapOf<String, Job>()

    private val messages = Channel<TasksMessage>(Channel.BUFFERED)
    internal val message: Flow<TasksMessage> = messages.receiveAsFlow()

    internal val uiState: StateFlow<TasksUiState> = combine(
        todoRepository.todos,
        pendingDeletes,
        hasLoaded,
        isRefreshing,
    ) { todos, deleting, loaded, refreshing ->
        val visible = todos.filterNot { it.id in deleting }
        val today = LocalDate.now()
        val entries = visible.map { it.toEntry(today) }
        val open = entries.filterNot { it.item.isCompleted }
        TasksUiState(
            groups = groupEntries(entries, today),
            isLoading = !loaded && visible.isEmpty(),
            isRefreshing = refreshing,
            openCount = open.size,
            todayCount = open.count { it.group == TaskGroupKind.TODAY },
            overdueCount = open.count { it.group == TaskGroupKind.OVERDUE },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    /** Latest todos, for looking up a title when announcing a delete. */
    private var latestTodos: List<Task> = emptyList()

    init {
        viewModelScope.launch { todoRepository.todos.collect { latestTodos = it } }
        loadTodos()
    }

    fun loadTodos() {
        viewModelScope.launch {
            val result = todoRepository.refresh()
            hasLoaded.value = true
            if (result is NetworkResult.Error) {
                messages.send(TasksMessage.Info(result.error.toMessage("Couldn't load your tasks.")))
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            val result = todoRepository.refresh()
            isRefreshing.value = false
            hasLoaded.value = true
            if (result is NetworkResult.Error) {
                messages.send(TasksMessage.Info(result.error.toMessage("Couldn't refresh your tasks.")))
            }
        }
    }

    fun toggleTaskCompletion(taskId: String, isCompleted: Boolean) {
        if (taskId.startsWith(TodoRepositoryImpl.PENDING_ID_PREFIX)) return
        viewModelScope.launch {
            val result = todoRepository.setCompleted(taskId, isCompleted)
            if (result is NetworkResult.Error) {
                messages.send(TasksMessage.Info(result.error.toMessage("Couldn't update the task.")))
            }
        }
    }

    /**
     * Hides the task now and deletes it after the undo window, unless [undoDelete] is called
     * first.
     */
    fun deleteTask(taskId: String) {
        if (taskId.startsWith(TodoRepositoryImpl.PENDING_ID_PREFIX) || taskId in pendingDeletes.value) return
        val title = currentTodo(taskId)?.text.orEmpty()
        pendingDeletes.value = pendingDeletes.value + taskId
        deleteJobs[taskId] = viewModelScope.launch {
            delay(UNDO_WINDOW_MS)
            commitDelete(taskId)
        }
        viewModelScope.launch { messages.send(TasksMessage.Deleted(taskId, title)) }
    }

    fun undoDelete(taskId: String) {
        deleteJobs.remove(taskId)?.cancel()
        pendingDeletes.value = pendingDeletes.value - taskId
    }

    private suspend fun commitDelete(taskId: String) {
        deleteJobs.remove(taskId)
        val result = todoRepository.deleteTodo(taskId)
        pendingDeletes.value = pendingDeletes.value - taskId
        if (result is NetworkResult.Error) {
            messages.send(TasksMessage.Info(result.error.toMessage("Couldn't delete the task.")))
        }
    }

    /** Creates a task, or edits [taskId] when given. */
    internal fun saveTask(taskId: String?, draft: TaskDraft) {
        val zone = ZoneId.systemDefault()
        val dueOn = draft.date?.toString()
        val scheduledAt = if (draft.date != null && draft.time != null) {
            draft.date.atTime(draft.time).atZone(zone).toInstant().toString()
        } else {
            null
        }
        val priority = draft.priority.takeIf { it != TaskPriority.NONE }
        viewModelScope.launch {
            val result = if (taskId == null) {
                todoRepository.createTodo(
                    CreateTodoRequest(
                        text = draft.title.trim(),
                        dueOn = dueOn,
                        scheduledAt = scheduledAt,
                        priority = priority,
                    )
                )
            } else {
                todoRepository.updateTodo(
                    taskId,
                    UpdateTodoRequest(
                        text = draft.title.trim(),
                        dueOn = dueOn,
                        scheduledAt = scheduledAt,
                        priority = priority,
                    ),
                )
            }
            if (result is NetworkResult.Error) {
                val fallback = if (taskId == null) "Couldn't add the task." else "Couldn't save the task."
                messages.send(TasksMessage.Info(result.error.toMessage(fallback)))
            }
        }
    }

    override fun onCleared() {
        // Deletes still inside their undo window are carried out rather than dropped.
        val ids = pendingDeletes.value.toList()
        if (ids.isNotEmpty()) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                ids.forEach { todoRepository.deleteTodo(it) }
            }
        }
        super.onCleared()
    }

    private fun currentTodo(id: String): Task? = latestTodos.firstOrNull { it.id == id }

    private fun groupEntries(entries: List<TaskEntry>, today: LocalDate): List<TaskGroup> {
        val (completed, open) = entries.partition { it.item.isCompleted }
        val byGroup = open.groupBy { it.group }
        val groups = listOf(
            TaskGroupKind.OVERDUE to "Overdue",
            TaskGroupKind.TODAY to "Today",
            TaskGroupKind.TOMORROW to "Tomorrow",
            TaskGroupKind.UPCOMING to "Upcoming",
            TaskGroupKind.NO_DATE to "No date",
        ).mapNotNull { (kind, title) ->
            val tasks = byGroup[kind].orEmpty()
            if (tasks.isEmpty()) null else TaskGroup(kind, title, tasks.sortedForDisplay())
        }
        val done = if (completed.isEmpty()) {
            emptyList()
        } else {
            listOf(
                TaskGroup(
                    kind = TaskGroupKind.COMPLETED,
                    title = "Completed",
                    tasks = completed.sortedByDescending { it.createdAt }.map { it.item },
                )
            )
        }
        return groups + done
    }

    private fun Task.toEntry(today: LocalDate): TaskEntry {
        val zone = ZoneId.systemDefault()
        val dueDate = dueOn?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val scheduled = scheduledAt?.takeIf { it.isNotBlank() }
            ?.let { runCatching { Instant.parse(it).atZone(zone).toLocalDateTime() }.getOrNull() }
        // Same rule as the web planner: scheduled or due today counts as today; otherwise
        // the scheduled day wins over the due day.
        val day = when {
            scheduled?.toLocalDate() == today || dueDate == today -> today
            else -> scheduled?.toLocalDate() ?: dueDate
        }
        val group = when {
            day == null -> TaskGroupKind.NO_DATE
            day.isBefore(today) -> TaskGroupKind.OVERDUE
            day == today -> TaskGroupKind.TODAY
            day == today.plusDays(1) -> TaskGroupKind.TOMORROW
            else -> TaskGroupKind.UPCOMING
        }
        val time = scheduled?.toLocalTime()
        return TaskEntry(
            group = group,
            time = time,
            createdAt = createdAt,
            item = TaskItem(
                id = id,
                title = text,
                isCompleted = completed,
                dateText = day?.let { formatTaskDate(it, today) },
                timeText = time?.format(TaskTimeFormatter),
                priority = priority.takeIf { it in TaskPriority.HIGH..TaskPriority.LOW } ?: TaskPriority.NONE,
                isOverdue = group == TaskGroupKind.OVERDUE && !completed,
                isPending = id.startsWith(TodoRepositoryImpl.PENDING_ID_PREFIX),
                date = scheduled?.toLocalDate() ?: dueDate,
                time = time,
            ),
        )
    }

    private fun formatTaskDate(date: LocalDate, today: LocalDate): String = when (date) {
        today.minusDays(1) -> "Yesterday"
        today -> "Today"
        today.plusDays(1) -> "Tomorrow"
        else -> date.format(if (date.year == today.year) TaskDateFormatter else TaskDateWithYearFormatter)
    }

    /** Timed tasks in time order first, then by priority (none last), then oldest first. */
    private fun List<TaskEntry>.sortedForDisplay(): List<TaskItem> = sortedWith(
        compareBy<TaskEntry> { it.time ?: LocalTime.MAX }
            .thenBy { if (it.item.priority == TaskPriority.NONE) Int.MAX_VALUE else it.item.priority }
            .thenBy { it.createdAt },
    ).map { it.item }

    private fun NetworkError.toMessage(fallback: String): String = when (this) {
        NetworkError.NetworkUnavailable -> "You're offline. Check your connection."
        else -> fallback
    }

    private data class TaskEntry(
        val group: TaskGroupKind,
        val time: LocalTime?,
        val createdAt: String,
        val item: TaskItem,
    )

    private companion object {
        const val UNDO_WINDOW_MS = 4_000L
        val TaskDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
        val TaskDateWithYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
        val TaskTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    }
}
