package com.orblabs.zaped.storage.preferences

import kotlinx.coroutines.flow.Flow

/**
 * Interface for reactive, asynchronous app preferences stored using Jetpack DataStore.
 */
interface AppPreferences {
    val themeModeFlow: Flow<String>
    suspend fun setThemeMode(themeMode: String)

    val isOnboardingCompletedFlow: Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun clearAll()
}
