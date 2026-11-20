package com.orblabs.zaped.storage.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class AppPreferencesImplTest {

    @Rule
    @JvmField
    val tmpFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var testFile: File
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var appPreferences: AppPreferences

    @Before
    fun setUp() {
        testFile = tmpFolder.newFile("test_app_preferences.preferences_pb")
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { testFile }
        )
        appPreferences = AppPreferencesImpl(dataStore)
    }

    @Test
    fun defaultThemeMode_isSystem() = runTest(testDispatcher) {
        val themeMode = appPreferences.themeModeFlow.first()
        assertEquals("SYSTEM", themeMode)
    }

    @Test
    fun setThemeMode_updatesThemeMode() = runTest(testDispatcher) {
        appPreferences.setThemeMode("DARK")
        val themeMode = appPreferences.themeModeFlow.first()
        assertEquals("DARK", themeMode)
    }

    @Test
    fun defaultOnboardingCompleted_isFalse() = runTest(testDispatcher) {
        val completed = appPreferences.isOnboardingCompletedFlow.first()
        assertFalse(completed)
    }

    @Test
    fun setOnboardingCompleted_updatesFlag() = runTest(testDispatcher) {
        appPreferences.setOnboardingCompleted(true)
        val completed = appPreferences.isOnboardingCompletedFlow.first()
        assertTrue(completed)
    }

    @Test
    fun clearAll_resetsPreferencesToDefault() = runTest(testDispatcher) {
        appPreferences.setThemeMode("LIGHT")
        appPreferences.setOnboardingCompleted(true)
        appPreferences.clearAll()

        assertEquals("SYSTEM", appPreferences.themeModeFlow.first())
        assertFalse(appPreferences.isOnboardingCompletedFlow.first())
    }
}
