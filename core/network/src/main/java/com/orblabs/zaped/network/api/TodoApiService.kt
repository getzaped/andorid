package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

interface TodoApiService {
    suspend fun getTodos(): NetworkResult<List<TodoDto>>
    suspend fun createTodo(request: CreateTodoRequest): NetworkResult<TodoDto>
    suspend fun deleteTodo(id: String): NetworkResult<TodoDto>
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
}
