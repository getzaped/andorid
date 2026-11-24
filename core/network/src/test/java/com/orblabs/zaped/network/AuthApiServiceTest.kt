package com.orblabs.zaped.network

import com.orblabs.zaped.network.api.KtorAuthApiService
import com.orblabs.zaped.network.client.KtorClientFactory
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.auth.LoginRequest
import com.orblabs.zaped.storage.secure.SecureStorage
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthApiServiceTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun loginSuccessReturnsAuthResponse() = runTest {
        val mockEngine = MockEngine { request ->
            assertEquals("/api/auth/sign-in/email", request.url.encodedPath)
            respond(
                content = """{"user":{"id":"u1","email":"test@example.com","name":"","emailVerified":false,"createdAt":"","updatedAt":""}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType to listOf("application/json"),
                    "set-auth-token" to listOf("jwt123")
                )
            )
        }

        val factory = KtorClientFactory(DummySecureStorage(), json)
        val client = factory.create(engine = mockEngine, baseUrl = "https://api.staging.getzaped.com/")
        val apiService = KtorAuthApiService(client)

        val result = apiService.login(LoginRequest("test@example.com", "password"))

        assertTrue(result is NetworkResult.Success)
        val response = (result as NetworkResult.Success).data
        assertEquals("jwt123", response.token)
        assertEquals("test@example.com", response.user?.email)
    }

    @Test
    fun loginWithGoogleSuccessReturnsAuthResponse() = runTest {
        val mockEngine = MockEngine { request ->
            assertEquals("/api/auth/sign-in/social", request.url.encodedPath)
            respond(
                content = """{"token":"raw_session_token","user":{"id":"u2","email":"google@example.com","name":"Google User","emailVerified":true,"createdAt":"","updatedAt":""},"redirect":false}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType to listOf("application/json"),
                    "set-auth-token" to listOf("raw_session_token.signature")
                )
            )
        }

        val factory = KtorClientFactory(DummySecureStorage(), json)
        val client = factory.create(engine = mockEngine, baseUrl = "https://api.staging.getzaped.com/")
        val apiService = KtorAuthApiService(client)

        val result = apiService.loginWithGoogle(
            com.orblabs.zaped.network.model.auth.SocialLoginRequest(
                provider = "google",
                idToken = com.orblabs.zaped.network.model.auth.IdToken(token = "fake_google_id_token")
            )
        )

        assertTrue(result is NetworkResult.Success)
        val response = (result as NetworkResult.Success).data
        assertEquals("raw_session_token.signature", response.token)
        assertEquals("google@example.com", response.user?.email)
        assertEquals("Google User", response.user?.name)
    }

    @Test
    fun loginWithGoogleRejectedReturnsError() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = """{"message":"Invalid token","code":"INVALID_TOKEN"}""",
                status = HttpStatusCode.Unauthorized,
                headers = headersOf(HttpHeaders.ContentType to listOf("application/json"))
            )
        }

        val factory = KtorClientFactory(DummySecureStorage(), json)
        val client = factory.create(engine = mockEngine, baseUrl = "https://api.staging.getzaped.com/")
        val apiService = KtorAuthApiService(client)

        val result = apiService.loginWithGoogle(
            com.orblabs.zaped.network.model.auth.SocialLoginRequest(
                provider = "google",
                idToken = com.orblabs.zaped.network.model.auth.IdToken(token = "wrong_audience_token")
            )
        )

        assertTrue(result is NetworkResult.Error)
    }
}

private class DummySecureStorage : SecureStorage {
    override fun getAuthToken(): String? = null
    override fun saveAuthToken(token: String) {}
    override fun clearTokens() {}
    override fun getString(key: String, defaultValue: String?): String? = null
    override fun saveString(key: String, value: String) {}
    override fun remove(key: String) {}
    override fun clearAll() {}
}
