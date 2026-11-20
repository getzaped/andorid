package com.orblabs.zaped.storage.secure

import android.content.SharedPreferences
import androidx.core.content.edit
import javax.inject.Inject

class EncryptedStorageImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : SecureStorage {

    override fun getAuthToken(): String? {
        return getString(KEY_AUTH_TOKEN)
    }

    override fun saveAuthToken(token: String) {
        saveString(KEY_AUTH_TOKEN, token)
    }

    override fun getRefreshToken(): String? {
        return getString(KEY_REFRESH_TOKEN)
    }

    override fun saveRefreshToken(token: String) {
        saveString(KEY_REFRESH_TOKEN, token)
    }

    override fun clearTokens() {
        remove(KEY_AUTH_TOKEN)
        remove(KEY_REFRESH_TOKEN)
    }

    override fun getString(key: String, defaultValue: String?): String? {
        return sharedPreferences.getString(key, defaultValue)
    }

    override fun saveString(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }

    override fun remove(key: String) {
        sharedPreferences.edit { remove(key) }
    }

    override fun clearAll() {
        sharedPreferences.edit { clear() }
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "secure_auth_token"
        private const val KEY_REFRESH_TOKEN = "secure_refresh_token"
    }
}
