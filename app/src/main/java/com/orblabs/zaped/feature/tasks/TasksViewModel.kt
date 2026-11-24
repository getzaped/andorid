package com.orblabs.zaped.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.network.api.CalendarApiService
import com.orblabs.zaped.network.api.TodoApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class TasksUiState(
    val taskGroups: List<TaskGroup> = emptyList(),
    val isLoading: Boolean = false,
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val todoApiService: TodoApiService,
    private val calendarApiService: CalendarApiService,
) : ViewModel() {

    private val _rawTodos = MutableStateFlow<List<TodoDto>>(emptyList())
    private val _isLoading = MutableStateFlow(false)

    internal val uiState: StateFlow<TasksUiState> = _rawTodos.map { todos ->
        val groups = groupTodos(todos)
        TasksUiState(
            taskGroups = groups,
            isLoading = _isLoading.value,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    init {
        loadTodos()
    }

    fun loadTodos() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = todoApiService.getTodos()) {
                is NetworkResult.Success -> {
                    _rawTodos.value = result.data
                }
                is NetworkResult.Error -> {
                    // Retain current state on error
                }
            }
            _isLoading.value = false
        }
    }

    fun toggleTaskCompletion(taskId: String, isCompleted: Boolean) {
        _rawTodos.value = _rawTodos.value.map { todo ->
            if (todo.id == taskId) todo.copy(completed = isCompleted) else todo
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            when (val result = todoApiService.deleteTodo(taskId)) {
                is NetworkResult.Success -> {
                    _rawTodos.value = _rawTodos.value.filter { it.id != taskId }
                }
                is NetworkResult.Error -> {
                    // Fallback to local removal if network fails
                    _rawTodos.value = _rawTodos.value.filter { it.id != taskId }
                }
            }
        }
    }

    fun deleteTodo(taskId: String) = deleteTask(taskId)
    fun removeTask(taskId: String) = deleteTask(taskId)
    fun removeTodo(taskId: String) = deleteTask(taskId)

    fun addTask(title: String, dateMillis: Long?, hour: Int?, minute: Int?, priority: Int) {
        val dueOnStr = dateMillis?.let {
            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
        }
        val scheduledAtStr = if (dateMillis != null && hour != null && minute != null) {
            val localDate = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
            localDate.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant().toString()
        } else null

        val request = CreateTodoRequest(
            text = title,
            dueOn = dueOnStr,
            scheduledAt = scheduledAtStr,
            priority = priority,
        )

        viewModelScope.launch {
            when (val result = todoApiService.createTodo(request)) {
                is NetworkResult.Success -> {
                    _rawTodos.value = _rawTodos.value + result.data
                }
                is NetworkResult.Error -> {
                    // Fallback to local task item if network fails
                    val fallbackTodo = TodoDto(
                        id = java.util.UUID.randomUUID().toString(),
                        text = title,
                        completed = false,
                        dueOn = dueOnStr,
                        scheduledAt = scheduledAtStr,
                        priority = priority.toLong(),
                        createdAt = Instant.now().toString(),
                        listId = "",
                    )
                    _rawTodos.value = _rawTodos.value + fallbackTodo
                }
            }
        }

        // Mirror the task as a calendar event when a date is provided.
        if (dateMillis != null) {
            val zone = ZoneId.systemDefault()
            val localDate = Instant.ofEpochMilli(dateMillis).atZone(zone).toLocalDate()
            val times = if (hour != null && minute != null) {
                val startInstant = localDate.atTime(hour, minute).atZone(zone).toInstant()
                val endInstant = startInstant.plusSeconds(3600) // default 1-hour duration
                CalendarEventTimesDto(
                    startsAt = startInstant.toString(),
                    endsAt = endInstant.toString(),
                    timeZone = zone.id,
                )
            } else {
                CalendarEventTimesDto(
                    startDate = localDate.toString(),
                    endDate = localDate.toString(),
                )
            }

            viewModelScope.launch {
                calendarApiService.createEvent(
                    CreateCalendarEventRequest(
                        title = title,
                        times = times,
                    ),
                )
            }
        }
    }

    private fun groupTodos(todos: List<TodoDto>): List<TaskGroup> {
        val today = LocalDate.now()
        val entries = todos.map { todo -> todo.toTaskEntry(today) }

        val overdueTasks = entries
            .filter { it.targetDate != null && it.targetDate.isBefore(today) }
            .sortedForDisplay()
        val todayTasks = entries
            .filter { it.targetDate == today }
            .sortedForDisplay()
        val tomorrowTasks = entries
            .filter { it.targetDate == today.plusDays(1) }
            .sortedForDisplay()
        val laterTasks = entries
            .filter { it.targetDate == null || it.targetDate.isAfter(today.plusDays(1)) }
            .sortedForDisplay()

        return listOf(
            TaskGroup(
                kind = TaskGroupKind.OVERDUE,
                title = "Overdue",
                isOverdue = true,
                tasks = overdueTasks,
            ),
            TaskGroup(
                kind = TaskGroupKind.TODAY,
                title = "Today",
                isOverdue = false,
                tasks = todayTasks,
            ),
            TaskGroup(
                kind = TaskGroupKind.TOMORROW,
                title = "Tomorrow",
                isOverdue = false,
                tasks = tomorrowTasks,
            ),
            TaskGroup(
                kind = TaskGroupKind.LATER,
                title = "Later",
                isOverdue = false,
                tasks = laterTasks,
            ),
        )
    }

    private fun TodoDto.toTaskEntry(today: LocalDate): TaskEntry {
        val dueDate = dueOn
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val scheduledDateTime = scheduledAt
            ?.takeIf { it.isNotBlank() }
            ?.let {
                runCatching {
                    Instant.parse(it).atZone(ZoneId.systemDefault())
                }.getOrNull()
            }
        val targetDate = dueDate ?: scheduledDateTime?.toLocalDate()
        val scheduledTime = scheduledDateTime?.toLocalTime()

        return TaskEntry(
            targetDate = targetDate,
            scheduledTime = scheduledTime,
            item = TaskItem(
                id = id,
                title = text,
                isCompleted = completed,
                dateText = formatTaskDate(targetDate, today),
                timeText = scheduledTime?.format(TaskTimeFormatter),
                priority = (priority ?: 1L).toInt().coerceIn(1, 3),
                isOverdue = targetDate != null && targetDate.isBefore(today),
            ),
        )
    }

    private fun formatTaskDate(date: LocalDate?, today: LocalDate): String = when {
        date == null -> "No date"
        date == today.minusDays(1) -> "Yesterday"
        date == today -> "Today"
        date == today.plusDays(1) -> "Tomorrow"
        else -> date.format(TaskDateFormatter)
    }

    private fun List<TaskEntry>.sortedForDisplay(): List<TaskItem> {
        return sortedWith(
            compareBy<TaskEntry> { it.targetDate ?: LocalDate.MAX }
                .thenBy { it.scheduledTime ?: LocalTime.MAX },
        ).map { it.item }
    }

    private data class TaskEntry(
        val targetDate: LocalDate?,
        val scheduledTime: LocalTime?,
        val item: TaskItem,
    )

    private companion object {
        val TaskDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val TaskTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    }
}
