package com.orblabs.zaped.network.util

import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Executes a suspending network [apiCall] safely, mapping Ktor HTTP exceptions and network errors
 * into a structured [NetworkResult].
 */
suspend inline fun <T> safeApiCall(
    crossinline apiCall: suspend () -> T
): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: RedirectResponseException) {
        NetworkResult.Error(NetworkError.HttpError(e.response.status.value, runCatching { e.response.bodyAsText() }.getOrDefault(e.message ?: "")))
    } catch (e: ClientRequestException) {
        if (e.response.status.value == 401) {
            NetworkResult.Error(NetworkError.Unauthorized)
        } else {
            NetworkResult.Error(NetworkError.HttpError(e.response.status.value, runCatching { e.response.bodyAsText() }.getOrDefault(e.message ?: "")))
        }
    } catch (e: ServerResponseException) {
        NetworkResult.Error(NetworkError.HttpError(e.response.status.value, runCatching { e.response.bodyAsText() }.getOrDefault(e.message ?: "")))
    } catch (e: SerializationException) {
        NetworkResult.Error(NetworkError.SerializationError(e))
    } catch (e: IOException) {
        NetworkResult.Error(NetworkError.NetworkUnavailable)
    } catch (e: Exception) {
        NetworkResult.Error(NetworkError.UnknownError(e))
    }
}
