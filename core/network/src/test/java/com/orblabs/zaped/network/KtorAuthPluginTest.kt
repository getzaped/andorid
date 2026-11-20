package com.orblabs.zaped.network

import com.orblabs.zaped.network.client.KtorClientFactory
import com.orblabs.zaped.storage.secure.SecureStorage
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class KtorAuthPluginTest {

    private lateinit var fakeSecureStorage: FakeSecureStorage
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        fakeSecureStorage = FakeSecureStorage()
    }

    @Test
    fun bearerTokenAttachedToRequest() = runTest {
        fakeSecureStorage.saveAuthToken("initial_access_token")

        var capturedAuthHeader: String? = null
        val mockEngine = MockEngine { request ->
            capturedAuthHeader = request.headers[HttpHeaders.Authorization]
            respond("OK", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }

        val factory = KtorClientFactory(fakeSecureStorage, json)
        val client = factory.create(engine = mockEngine)

        client.get("https://api.zaped.com/user/profile")

        assertEquals("Bearer initial_access_token", capturedAuthHeader)
    }

    @Test
    fun unauthenticatedRequest_noHeaderAttached() = runTest {
        fakeSecureStorage.clearTokens()

        var capturedAuthHeader: String? = null
        val mockEngine = MockEngine { request ->
            capturedAuthHeader = request.headers[HttpHeaders.Authorization]
            respond("OK", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }

        val factory = KtorClientFactory(fakeSecureStorage, json)
        val client = factory.create(engine = mockEngine)

        client.get("https://api.zaped.com/public/ping")

        assertNull(capturedAuthHeader)
    }

    @Test
    fun tokenRefreshTriggeredOn401() = runTest {
        fakeSecureStorage.saveAuthToken("expired_access_token")
        fakeSecureStorage.saveRefreshToken("valid_refresh_token")

        var requestCount = 0
        val capturedHeaders = mutableListOf<String?>()

        val mockEngine = MockEngine { request ->
            requestCount++
            capturedHeaders.add(request.headers[HttpHeaders.Authorization])
            if (requestCount == 1) {
                fakeSecureStorage.saveAuthToken("new_refreshed_access_token")
                respond("Unauthorized", HttpStatusCode.Unauthorized, headersOf(HttpHeaders.WWWAuthenticate, "Bearer"))
            } else {
                respond("OK", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        }

        val factory = KtorClientFactory(fakeSecureStorage, json)
        val client = factory.create(engine = mockEngine)

        val response = client.get("https://api.zaped.com/user/protected")

        assertEquals(2, requestCount)
        assertEquals("Bearer expired_access_token", capturedHeaders[0])
        assertEquals("Bearer new_refreshed_access_token", capturedHeaders[1])
        assertEquals(HttpStatusCode.OK, response.status)
    }
}

private class FakeSecureStorage : SecureStorage {
    private var token: String? = null
    private var refreshToken: String? = null
    private val extra = mutableMapOf<String, String>()

    override fun getAuthToken(): String? = token
    override fun saveAuthToken(token: String) { this.token = token }

    override fun getRefreshToken(): String? = refreshToken
    override fun saveRefreshToken(token: String) { this.refreshToken = token }

    override fun clearTokens() {
        token = null
        refreshToken = null
    }

    override fun getString(key: String, defaultValue: String?): String? = extra[key] ?: defaultValue
    override fun saveString(key: String, value: String) { extra[key] = value }
    override fun remove(key: String) { extra.remove(key) }
    override fun clearAll() {
        clearTokens()
        extra.clear()
    }
}
