package com.orblabs.zaped.storage.secure

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class EncryptedStorageImplTest {

    private lateinit var fakeSharedPreferences: FakeSharedPreferences
    private lateinit var secureStorage: SecureStorage

    @Before
    fun setUp() {
        fakeSharedPreferences = FakeSharedPreferences()
        secureStorage = EncryptedStorageImpl(fakeSharedPreferences)
    }

    @Test
    fun saveAndGetAuthToken() {
        secureStorage.saveAuthToken("test_token_123")
        assertEquals("test_token_123", secureStorage.getAuthToken())
    }

    @Test
    fun saveAndGetRefreshToken() {
        secureStorage.saveRefreshToken("refresh_token_456")
        assertEquals("refresh_token_456", secureStorage.getRefreshToken())
    }

    @Test
    fun clearTokens_removesAuthAndRefreshToken() {
        secureStorage.saveAuthToken("token_1")
        secureStorage.saveRefreshToken("token_2")
        secureStorage.clearTokens()

        assertNull(secureStorage.getAuthToken())
        assertNull(secureStorage.getRefreshToken())
    }

    @Test
    fun clearAll_clearsEverything() {
        secureStorage.saveAuthToken("token_1")
        secureStorage.saveString("custom_key", "custom_val")
        secureStorage.clearAll()

        assertNull(secureStorage.getAuthToken())
        assertNull(secureStorage.getString("custom_key"))
    }
}

private class FakeSharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map
    override fun getString(key: String?, defValue: String?): String? = (map[key] as? String) ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = null
    override fun getInt(key: String?, defValue: Int): Int = (map[key] as? Int) ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = (map[key] as? Long) ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = (map[key] as? Float) ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = (map[key] as? Boolean) ?: defValue
    override fun contains(key: String?): Boolean = map.containsKey(key)
    override fun edit(): SharedPreferences.Editor = FakeEditor(map)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    private class FakeEditor(private val map: MutableMap<String, Any?>) : SharedPreferences.Editor {
        override fun putString(key: String?, value: String?): SharedPreferences.Editor {
            if (key != null) map[key] = value
            return this
        }

        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = this
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor {
            if (key != null) map[key] = value
            return this
        }

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor {
            if (key != null) map[key] = value
            return this
        }

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor {
            if (key != null) map[key] = value
            return this
        }

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor {
            if (key != null) map[key] = value
            return this
        }

        override fun remove(key: String?): SharedPreferences.Editor {
            if (key != null) map.remove(key)
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            map.clear()
            return this
        }

        override fun commit(): Boolean = true
        override fun apply() {}
    }
}
