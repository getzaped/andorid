package com.orblabs.zaped.auth

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepositoryImpl
import com.orblabs.zaped.network.api.AuthApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.auth.AuthResponse
import com.orblabs.zaped.network.model.auth.LoginRequest
import com.orblabs.zaped.network.model.auth.SignupRequest
import com.orblabs.zaped.network.model.auth.UserDto
import com.orblabs.zaped.storage.secure.SecureStorage
import com.orblabs.zaped.storage.preferences.AppPreferences
import com.orblabs.zaped.storage.db.ZapedDatabase
import com.orblabs.zaped.storage.db.dao.TaskDao
import com.orblabs.zaped.storage.db.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeAuthApiService : AuthApiService {
    override suspend fun login(request: LoginRequest): NetworkResult<AuthResponse> {
        return NetworkResult.Success(
            AuthResponse(
                token = "fake-jwt-token",
                user = UserDto(id = "user-1", email = request.email, name = "", emailVerified = false, createdAt = "", updatedAt = "")
            )
        )
    }

    override suspend fun signup(request: SignupRequest): NetworkResult<AuthResponse> {
        return NetworkResult.Success(
            AuthResponse(
                token = "fake-jwt-token",
                user = UserDto(id = "user-1", email = request.email, name = "", emailVerified = false, createdAt = "", updatedAt = "")
            )
        )
    }

    override suspend fun loginWithGoogle(request: com.orblabs.zaped.network.model.auth.SocialLoginRequest): NetworkResult<AuthResponse> {
        return NetworkResult.Success(
            AuthResponse(
                token = "google-fake-jwt-token",
                user = UserDto(id = "user-1", email = "google@example.com", name = "", emailVerified = false, createdAt = "", updatedAt = "")
            )
        )
    }

    override suspend fun logout(): NetworkResult<Unit> = NetworkResult.Success(Unit)

    override suspend fun getSession(): NetworkResult<com.orblabs.zaped.network.model.auth.SessionResponse> {
        return NetworkResult.Success(
            com.orblabs.zaped.network.model.auth.SessionResponse(
                user = UserDto(id = "user-1", email = "jo@example.com", name = "Jo", emailVerified = false, createdAt = "", updatedAt = "")
            )
        )
    }
}

class FakeSecureStorage : SecureStorage {
    private var token: String? = null
    private val extra = mutableMapOf<String, String>()

    override fun getAuthToken(): String? = token
    override fun saveAuthToken(token: String) { this.token = token }
    override fun clearTokens() {
        token = null
    }
    override fun saveString(key: String, value: String) { extra[key] = value }
    override fun getString(key: String, defaultValue: String?): String? = extra[key] ?: defaultValue
    override fun remove(key: String) { extra.remove(key) }
    override fun clearAll() {
        clearTokens()
        extra.clear()
    }
}

class FakeAppPreferences : AppPreferences {
    override val themeModeFlow: Flow<String> = emptyFlow()
    override val isOnboardingCompletedFlow: Flow<Boolean> = emptyFlow()
    override suspend fun setThemeMode(themeMode: String) {}
    override suspend fun setOnboardingCompleted(completed: Boolean) {}
    override suspend fun clearAll() {}
}

class FakeZapedDatabase : ZapedDatabase() {
    override fun taskDao(): TaskDao = object : TaskDao {
        override fun getAllTasks(): Flow<List<TaskEntity>> = emptyFlow()
        override suspend fun insertTask(task: TaskEntity) {}
        override suspend fun deleteTask(id: String) {}
    }
    
    override fun clearAllTables() {}
    override fun createOpenHelper(config: androidx.room.DatabaseConfiguration): androidx.sqlite.db.SupportSQLiteOpenHelper {
        throw NotImplementedError()
    }
    override fun createInvalidationTracker(): androidx.room.InvalidationTracker {
        throw NotImplementedError()
    }
}

class AuthRepositoryTest {

    private lateinit var repository: AuthRepositoryImpl
    private lateinit var fakeAuthApiService: FakeAuthApiService
    private lateinit var fakeSecureStorage: FakeSecureStorage
    private lateinit var fakeAppPreferences: FakeAppPreferences
    private lateinit var fakeZapedDatabase: FakeZapedDatabase

    @Before
    fun setUp() {
        fakeAuthApiService = FakeAuthApiService()
        fakeSecureStorage = FakeSecureStorage()
        fakeAppPreferences = FakeAppPreferences()
        fakeZapedDatabase = FakeZapedDatabase()
        repository = AuthRepositoryImpl(fakeAuthApiService, fakeSecureStorage, fakeAppPreferences, fakeZapedDatabase)
    }

    @Test
    fun `initial state resolves to unauthenticated after loading`() = runTest {
        assertTrue(repository.authState.value is AuthState.Unauthenticated)
    }

    @Test
    fun `login with valid email authenticates user`() = runTest {
        repository.login(email = "jo@example.com", password = "secret")

        val state = repository.authState.value
        assertTrue(state is AuthState.Authenticated)
        assertEquals("jo@example.com", (state as AuthState.Authenticated).user.email)
        assertEquals("fake-jwt-token", fakeSecureStorage.getAuthToken())
    }

    @Test
    fun `login with blank email produces error`() = runTest {
        repository.login(email = "", password = "secret")

        assertTrue(repository.authState.value is AuthState.Error)
    }

    @Test
    fun `signup with valid email authenticates user`() = runTest {
        repository.signup(name = "Jo", email = "jo@example.com", password = "secret")

        assertTrue(repository.authState.value is AuthState.Authenticated)
        assertEquals("fake-jwt-token", fakeSecureStorage.getAuthToken())
    }

    @Test
    fun `login with google authenticates user`() = runTest {
        repository.loginWithGoogle("dummy-token")

        assertTrue(repository.authState.value is AuthState.Authenticated)
        assertEquals("google-fake-jwt-token", fakeSecureStorage.getAuthToken())
    }

    @Test
    fun `logout returns to unauthenticated and clears tokens`() = runTest {
        repository.login(email = "jo@example.com", password = "secret")

        repository.logout()

        assertEquals(AuthState.Unauthenticated, repository.authState.value)
        assertEquals(null, fakeSecureStorage.getAuthToken())
    }
}
