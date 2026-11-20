package com.orblabs.zaped.network.model

/**
 * Sealed class representing structured domain network errors.
 */
sealed class NetworkError : Exception() {
    data class HttpError(val statusCode: Int, override val message: String) : NetworkError()
    data object Unauthorized : NetworkError()
    data object NetworkUnavailable : NetworkError()
    data class SerializationError(override val cause: Throwable) : NetworkError()
    data class UnknownError(override val cause: Throwable?) : NetworkError()
}
