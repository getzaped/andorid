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

    override fun clearTokens() {
        remove(KEY_AUTH_TOKEN)
    }

    override fun getString(key: String, defaultValue: String?): String? {
        return sharedPreferences.getString(key, defaultValue)
    }

    override fun saveString(key: String, value: String) {
        sharedPreferences.edit(commit = true) { putString(key, value) }
    }

    override fun remove(key: String) {
        sharedPreferences.edit(commit = true) { remove(key) }
    }

    override fun clearAll() {
        sharedPreferences.edit(commit = true) { clear() }
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "secure_auth_token"
    }
}
