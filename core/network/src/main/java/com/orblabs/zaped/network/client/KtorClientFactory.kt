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
            expectSuccess = true

            install(ContentNegotiation) {
                json(json)
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
            }

            install(Auth) {
                bearer {
                    sendWithoutRequest { true }
                    loadTokens {
                        val token = secureStorage.getAuthToken()
                        if (!token.isNullOrBlank()) {
                            BearerTokens(token, "")
                        } else {
                            null
                        }
                    }

                    refreshTokens {
                        val currentToken = secureStorage.getAuthToken()
                        val sentToken = oldTokens?.accessToken
                        if (!currentToken.isNullOrBlank() && currentToken != sentToken) {
                            BearerTokens(currentToken, "")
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
