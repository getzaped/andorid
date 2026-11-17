package com.orblabs.zaped.auth

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.repository.AuthRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setUp() {
        repository = AuthRepositoryImpl()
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
    }

    @Test
    fun `login with blank email produces error`() = runTest {
        repository.login(email = "", password = "secret")

        assertTrue(repository.authState.value is AuthState.Error)
    }

    @Test
    fun `signup with valid email authenticates user`() = runTest {
        repository.signup(email = "jo@example.com", password = "secret")

        assertTrue(repository.authState.value is AuthState.Authenticated)
    }

    @Test
    fun `logout returns to unauthenticated`() = runTest {
        repository.login(email = "jo@example.com", password = "secret")

        repository.logout()

        assertEquals(AuthState.Unauthenticated, repository.authState.value)
    }
}
