package com.orblabs.zaped.data.repository

import com.orblabs.zaped.data.model.Task
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    val todos: Flow<List<Task>>
    val isLoading: Flow<Boolean>

    suspend fun refresh(): NetworkResult<Unit>
    suspend fun getTodos(): NetworkResult<List<Task>>
    suspend fun createTodo(request: CreateTodoRequest): NetworkResult<Task>
    suspend fun deleteTodo(id: String): NetworkResult<Unit>
    fun toggleComplete(id: String, completed: Boolean)
}

class TodoRepositoryImpl(
    private val api: com.orblabs.zaped.network.api.TodoApiService,
) : TodoRepository {

    private val _todos = kotlinx.coroutines.flow.MutableStateFlow<List<Task>>(emptyList())
    override val todos: Flow<List<Task>> = _todos

    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(false)
    override val isLoading: Flow<Boolean> = _isLoading

    override suspend fun refresh(): NetworkResult<Unit> {
        _isLoading.value = true
        val result = api.getTodos()
        _isLoading.value = false
        return when (result) {
            is NetworkResult.Success -> {
                try {
                    _todos.value = result.data.map { it.toDomainModel() }
                    NetworkResult.Success(Unit)
                } catch (e: Exception) {
                    NetworkResult.Error(com.orblabs.zaped.network.model.NetworkError.UnknownError(e))
                }
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun getTodos(): NetworkResult<List<Task>> {
        val result = api.getTodos()
        return when (result) {
            is NetworkResult.Success -> {
                try {
                    NetworkResult.Success(result.data.map { it.toDomainModel() })
                } catch (e: Exception) {
                    NetworkResult.Error(com.orblabs.zaped.network.model.NetworkError.UnknownError(e))
                }
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun createTodo(request: CreateTodoRequest): NetworkResult<Task> {
        val result = api.createTodo(request)
        return when (result) {
            is NetworkResult.Success -> {
                val domain = result.data.toDomainModel()
                _todos.value = _todos.value + domain
                NetworkResult.Success(domain)
            }
            is NetworkResult.Error -> NetworkResult.Error(result.error)
        }
    }

    override suspend fun deleteTodo(id: String): NetworkResult<Unit> {
        val result = api.deleteTodo(id)
        return when (result) {
            is NetworkResult.Success -> {
                _todos.value = _todos.value.filter { it.id != id }
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> {
                // Keep local removal behavior parity with previous ViewModel
                _todos.value = _todos.value.filter { it.id != id }
                result
            }
        }
    }

    override fun toggleComplete(id: String, completed: Boolean) {
        _todos.value = _todos.value.map { if (it.id == id) it.copy(completed = completed) else it }
    }

    private fun TodoDto.toDomainModel(): Task = Task(
        id = id,
        text = text,
        completed = completed,
        dueOn = dueOn,
        scheduledAt = scheduledAt,
        priority = priority?.toInt() ?: 0,
    )
}