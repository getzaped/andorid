package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import com.orblabs.zaped.network.model.tasks.ToggleTodoRequest
import com.orblabs.zaped.network.model.tasks.UpdateTodoRequest
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface TodoApiService {
    suspend fun getTodos(): NetworkResult<List<TodoDto>>
    suspend fun createTodo(request: CreateTodoRequest): NetworkResult<TodoDto>
    suspend fun deleteTodo(id: String): NetworkResult<TodoDto>
    suspend fun toggleTodo(id: String, completed: Boolean): NetworkResult<TodoDto>
    suspend fun updateTodo(id: String, request: UpdateTodoRequest): NetworkResult<TodoDto>
}

class KtorTodoApiService(
    private val httpClient: HttpClient,
) : TodoApiService {

    override suspend fun getTodos(): NetworkResult<List<TodoDto>> = safeApiCall {
        httpClient.get(ApiEndpoints.GET_TODOS).body()
    }

    override suspend fun createTodo(request: CreateTodoRequest): NetworkResult<TodoDto> = safeApiCall {
        httpClient.post(ApiEndpoints.GET_TODOS) {
            setBody(request)
        }.body()
    }

    override suspend fun deleteTodo(id: String): NetworkResult<TodoDto> = safeApiCall {
        httpClient.delete("${ApiEndpoints.GET_TODOS}/$id").body()
    }

    override suspend fun toggleTodo(id: String, completed: Boolean): NetworkResult<TodoDto> = safeApiCall {
        httpClient.post("${ApiEndpoints.GET_TODOS}/$id/toggle") {
            setBody(ToggleTodoRequest(completed = completed))
        }.body()
    }

    override suspend fun updateTodo(id: String, request: UpdateTodoRequest): NetworkResult<TodoDto> = safeApiCall {
        // Built by hand so cleared fields go out as JSON nulls (which clear them server side)
        // instead of being dropped by `explicitNulls = false`.
        val body = buildJsonObject {
            put("text", request.text)
            put("dueOn", request.dueOn)
            put("scheduledAt", request.scheduledAt)
            put("priority", request.priority)
        }
        httpClient.patch("${ApiEndpoints.GET_TODOS}/$id") {
            setBody(body)
        }.body()
    }
}
