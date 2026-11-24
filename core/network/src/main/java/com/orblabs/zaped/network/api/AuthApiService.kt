package com.orblabs.zaped.network.api

import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.auth.AuthResponse
import com.orblabs.zaped.network.model.auth.LoginRequest
import com.orblabs.zaped.network.model.auth.SignupRequest
import com.orblabs.zaped.network.util.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import com.orblabs.zaped.network.model.auth.SocialLoginRequest
import com.orblabs.zaped.network.model.auth.SessionResponse
import kotlinx.serialization.json.Json

interface AuthApiService {
    suspend fun login(request: LoginRequest): NetworkResult<AuthResponse>
    suspend fun signup(request: SignupRequest): NetworkResult<AuthResponse>
    suspend fun loginWithGoogle(request: SocialLoginRequest): NetworkResult<AuthResponse>
    suspend fun logout(): NetworkResult<Unit>
    suspend fun getSession(): NetworkResult<SessionResponse?>
}

class KtorAuthApiService(
    private val httpClient: HttpClient,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : AuthApiService {

    private fun processResponseToken(response: io.ktor.client.statement.HttpResponse, body: AuthResponse): AuthResponse {
        if (body.token.isNotBlank()) {
            return body
        }
        val customHeader = response.headers["set-auth-token"] ?: response.headers["Set-Auth-Token"]
        if (!customHeader.isNullOrBlank()) {
            return body.copy(token = customHeader)
        }
        val cookieHeaders = response.headers.getAll("Set-Cookie")
        if (cookieHeaders != null) {
            for (cookieHeader in cookieHeaders) {
                val extracted = cookieHeader.split(";")
                    .firstOrNull { it.contains("session_token=") || it.contains("token=") }
                    ?.substringAfter("=")
                    ?.trim()
                if (!extracted.isNullOrBlank()) {
                    return body.copy(token = extracted)
                }
            }
        }
        val authHeader = response.headers["authorization"] ?: response.headers["Authorization"]
        if (!authHeader.isNullOrBlank()) {
            val bearer = authHeader.removePrefix("Bearer ").removePrefix("bearer ").trim()
            if (bearer.isNotBlank()) {
                return body.copy(token = bearer)
            }
        }
        return body
    }

    override suspend fun login(request: LoginRequest): NetworkResult<AuthResponse> = safeApiCall {
        val response = httpClient.post(ApiEndpoints.SIGN_IN_EMAIL) {
            setBody(request)
        }
        val body = response.body<AuthResponse>()
        processResponseToken(response, body)
    }

    override suspend fun signup(request: SignupRequest): NetworkResult<AuthResponse> = safeApiCall {
        val response = httpClient.post(ApiEndpoints.SIGN_UP_EMAIL) {
            setBody(request)
        }
        val body = response.body<AuthResponse>()
        processResponseToken(response, body)
    }

    override suspend fun loginWithGoogle(request: SocialLoginRequest): NetworkResult<AuthResponse> = safeApiCall {
        val response = httpClient.post(ApiEndpoints.SIGN_IN_SOCIAL) {
            setBody(request)
        }
        val body = response.body<AuthResponse>()
        processResponseToken(response, body)
    }

    override suspend fun logout(): NetworkResult<Unit> = safeApiCall {
        httpClient.post(ApiEndpoints.SIGN_OUT)
        Unit
    }

    override suspend fun getSession(): NetworkResult<SessionResponse?> = safeApiCall {
        val text = httpClient.get(ApiEndpoints.GET_SESSION).bodyAsText()
        if (text.isBlank() || text.trim() == "null") {
            null
        } else {
            json.decodeFromString<SessionResponse>(text)
        }
    }
}
