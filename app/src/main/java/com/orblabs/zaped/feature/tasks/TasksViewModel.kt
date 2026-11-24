package com.orblabs.zaped.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orblabs.zaped.network.api.TodoApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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
    }

    private fun groupTodos(todos: List<TodoDto>): List<TaskGroup> {
        val today = LocalDate.now()
        val overdueTasks = mutableListOf<TaskItem>()
        val todayTasks = mutableListOf<TaskItem>()
        val tomorrowTasks = mutableListOf<TaskItem>()
        val unassignedTasks = mutableListOf<TaskItem>()

        for (todo in todos) {
            val dueStr = todo.dueOn
            val schedStr = todo.scheduledAt

            val targetDate: LocalDate? = when {
                !dueStr.isNullOrBlank() -> runCatching { LocalDate.parse(dueStr) }.getOrNull()
                !schedStr.isNullOrBlank() -> runCatching {
                    Instant.parse(schedStr).atZone(ZoneId.systemDefault()).toLocalDate()
                }.getOrNull()
                else -> null
            }

            val isOverdue = targetDate != null && targetDate.isBefore(today) && !todo.completed
            val timeText = when {
                !schedStr.isNullOrBlank() -> {
                    runCatching {
                        val time = Instant.parse(schedStr).atZone(ZoneId.systemDefault()).toLocalTime()
                        time.format(DateTimeFormatter.ofPattern("HH:mm"))
                    }.getOrDefault("scheduled")
                }
                !dueStr.isNullOrBlank() -> {
                    when {
                        isOverdue -> "Overdue"
                        targetDate == today -> "Today"
                        targetDate == today.plusDays(1) -> "Tomorrow"
                        else -> dueStr
                    }
                }
                else -> "unscheduled"
            }

            val taskItem = TaskItem(
                id = todo.id,
                title = todo.text,
                isCompleted = todo.completed,
                timeText = timeText,
                priorityText = "P${todo.priority ?: 1}",
                overdue = isOverdue,
                isUnscheduled = todo.scheduledAt.isNullOrBlank(),
            )

            when {
                isOverdue -> overdueTasks.add(taskItem)
                targetDate == today -> todayTasks.add(taskItem)
                targetDate == today.plusDays(1) -> tomorrowTasks.add(taskItem)
                else -> unassignedTasks.add(taskItem)
            }
        }

        return listOf(
            TaskGroup(title = "Overdue", isOverdue = true, tasks = overdueTasks),
            TaskGroup(title = "Today", isOverdue = false, tasks = todayTasks),
            TaskGroup(title = "Tomorrow", isOverdue = false, tasks = tomorrowTasks),
            TaskGroup(title = "Unassigned", isOverdue = false, tasks = unassignedTasks),
        )
    }
}
