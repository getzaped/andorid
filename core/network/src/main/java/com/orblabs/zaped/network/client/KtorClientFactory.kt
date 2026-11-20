package com.orblabs.zaped.network.client

import com.orblabs.zaped.storage.secure.SecureStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KtorClientFactory @Inject constructor(
    private val secureStorage: SecureStorage,
    private val json: Json,
) {
    fun create(
        engine: HttpClientEngine = OkHttp.create(),
        baseUrl: String? = null,
    ): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(json)
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val token = secureStorage.getAuthToken()
                        val refreshToken = secureStorage.getRefreshToken()
                        if (!token.isNullOrBlank()) {
                            BearerTokens(token, refreshToken ?: "")
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        val refreshToken = secureStorage.getRefreshToken()
                        if (refreshToken.isNullOrBlank()) {
                            secureStorage.clearTokens()
                            return@refreshTokens null
                        }

                        val newToken = secureStorage.getAuthToken()
                        val newRefreshToken = secureStorage.getRefreshToken()
                        if (!newToken.isNullOrBlank()) {
                            BearerTokens(newToken, newRefreshToken ?: "")
                        } else {
                            secureStorage.clearTokens()
                            null
                        }
                    }
                }
            }

            defaultRequest {
                baseUrl?.let { url(it) }
                header(HttpHeaders.ContentType, "application/json")
            }
        }
    }
}
