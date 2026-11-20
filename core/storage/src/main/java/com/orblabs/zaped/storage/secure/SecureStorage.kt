package com.orblabs.zaped.storage.secure

/**
 * Interface for securely storing and retrieving sensitive data such as authentication tokens,
 * credentials, and sensitive session keys using AndroidKeyStore backed storage.
 */
interface SecureStorage {
    fun getAuthToken(): String?
    fun saveAuthToken(token: String)

    fun getRefreshToken(): String?
    fun saveRefreshToken(token: String)

    fun clearTokens()

    fun getString(key: String, defaultValue: String? = null): String?
    fun saveString(key: String, value: String)

    fun remove(key: String)
    fun clearAll()
}
