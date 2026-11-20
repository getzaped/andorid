package com.orblabs.zaped.storage.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppPreferencesImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AppPreferences {

    override val themeModeFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_THEME_MODE] ?: DEFAULT_THEME_MODE
    }

    override suspend fun setThemeMode(themeMode: String) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = themeMode
        }
    }

    override val isOnboardingCompletedFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: false
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("app_onboarding_completed")
        const val DEFAULT_THEME_MODE = "SYSTEM"
    }
}
