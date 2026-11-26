package com.orblabs.zaped.data.repository

import com.orblabs.zaped.data.model.Task
import com.orblabs.zaped.network.api.TodoApiService
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import com.orblabs.zaped.network.model.tasks.UpdateTodoRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * The user's todos. Every change is applied locally first and confirmed by the server
 * afterwards; on failure the local change is undone and the error returned.
 */
interface TodoRepository {
    val todos: Flow<List<Task>>
    val isLoading: Flow<Boolean>

    suspend fun refresh(): NetworkResult<Unit>
    suspend fun getTodos(): NetworkResult<List<Task>>
    suspend fun createTodo(request: CreateTodoRequest): NetworkResult<Task>
    suspend fun deleteTodo(id: String): NetworkResult<Unit>
    suspend fun setCompleted(id: String, completed: Boolean): NetworkResult<Unit>
    suspend fun updateTodo(id: String, request: UpdateTodoRequest): NetworkResult<Task>

    /** Forgets cached todos, e.g. on sign-out. */
    fun clear()
}

class TodoRepositoryImpl(
    private val api: TodoApiService,
) : TodoRepository {

    private val _todos = MutableStateFlow<List<Task>>(emptyList())
    override val todos: Flow<List<Task>> = _todos

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: Flow<Boolean> = _isLoading

    override suspend fun refresh(): NetworkResult<Unit> {
        _isLoading.value = true
        try {
            return when (val result = getTodos()) {
                is NetworkResult.Success -> {
                    _todos.value = result.data
                    NetworkResult.Success(Unit)
                }
                is NetworkResult.Error -> result
            }
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun getTodos(): NetworkResult<List<Task>> =
        when (val result = api.getTodos()) {
            is NetworkResult.Success -> try {
                NetworkResult.Success(result.data.map { it.toDomainModel() })
            } catch (e: Exception) {
                NetworkResult.Error(NetworkError.UnknownError(e))
            }
            is NetworkResult.Error -> result
        }

    override suspend fun createTodo(request: CreateTodoRequest): NetworkResult<Task> {
        // Shown straight away under a temporary id, swapped for the server's copy on success.
        val tempId = "$PENDING_ID_PREFIX${System.nanoTime()}"
        _todos.update {
            it + Task(
                id = tempId,
                text = request.text,
                dueOn = request.dueOn,
                scheduledAt = request.scheduledAt,
                priority = request.priority ?: 0,
            )
        }
        return when (val result = api.createTodo(request)) {
            is NetworkResult.Success -> {
                val created = result.data.toDomainModel()
                _todos.update { list -> list.map { if (it.id == tempId) created else it } }
                NetworkResult.Success(created)
            }
            is NetworkResult.Error -> {
                _todos.update { list -> list.filterNot { it.id == tempId } }
                result
            }
        }
    }

    override suspend fun deleteTodo(id: String): NetworkResult<Unit> {
        val before = _todos.value
        val index = before.indexOfFirst { it.id == id }
        if (index < 0) return NetworkResult.Success(Unit)
        val removed = before[index]
        _todos.update { list -> list.filterNot { it.id == id } }
        return when (val result = api.deleteTodo(id)) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            is NetworkResult.Error -> {
                // Put it back where it was.
                _todos.update { list ->
                    if (list.any { it.id == id }) list
                    else list.toMutableList().apply { add(index.coerceAtMost(size), removed) }
                }
                result
            }
        }
    }

    override suspend fun setCompleted(id: String, completed: Boolean): NetworkResult<Unit> {
        _todos.update { list -> list.map { if (it.id == id) it.copy(completed = completed) else it } }
        return when (val result = api.toggleTodo(id, completed)) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            is NetworkResult.Error -> {
                _todos.update { list -> list.map { if (it.id == id) it.copy(completed = !completed) else it } }
                result
            }
        }
    }

    override suspend fun updateTodo(id: String, request: UpdateTodoRequest): NetworkResult<Task> {
        val original = _todos.value.firstOrNull { it.id == id }
        _todos.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        text = request.text,
                        dueOn = request.dueOn,
                        scheduledAt = request.scheduledAt,
                        priority = request.priority ?: 0,
                    )
                } else {
                    it
                }
            }
        }
        return when (val result = api.updateTodo(id, request)) {
            is NetworkResult.Success -> {
                val updated = result.data.toDomainModel()
                _todos.update { list -> list.map { if (it.id == id) updated else it } }
                NetworkResult.Success(updated)
            }
            is NetworkResult.Error -> {
                if (original != null) {
                    _todos.update { list -> list.map { if (it.id == id) original else it } }
                }
                result
            }
        }
    }

    override fun clear() {
        _todos.value = emptyList()
    }

    private fun TodoDto.toDomainModel(): Task = Task(
        id = id,
        text = text,
        completed = completed,
        dueOn = dueOn,
        scheduledAt = scheduledAt,
        priority = priority?.toInt() ?: 0,
        createdAt = createdAt,
    )

    companion object {
        /** Prefix of the temporary id of a todo that is being created. */
        const val PENDING_ID_PREFIX = "pending_"
    }
}
