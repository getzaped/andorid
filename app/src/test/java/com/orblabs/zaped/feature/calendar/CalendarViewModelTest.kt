package com.orblabs.zaped.feature.calendar

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeAuthRepository = FakeAuthRepository()
    private lateinit var viewModel: CalendarViewModel

    private val today = LocalDate.of(2026, 3, 30)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CalendarViewModel(fakeAuthRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateHasDefaultValues() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(CalendarViewMode.DAY_1, state.currentViewMode)
        assertFalse(state.is24HourFormat)
        assertTrue(state.events.isEmpty())
        assertTrue(state.positionedEventsByDay.containsKey(state.selectedDate))
    }

    @Test
    fun selectDateUpdatesSelectedDateInUiState() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        val newDate = LocalDate.of(2026, 4, 15)
        viewModel.selectDate(newDate)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(newDate, state.selectedDate)
        assertTrue(state.positionedEventsByDay.containsKey(newDate))
    }

    @Test
    fun setViewModeUpdatesCurrentViewModeAndRecalculatesVisibleDates() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        viewModel.setViewMode(CalendarViewMode.DAYS_3)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(CalendarViewMode.DAYS_3, state.currentViewMode)
        assertEquals(3, state.positionedEventsByDay.size)
    }

    @Test
    fun set24HourFormatUpdates24HourPreferenceFlag() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        viewModel.set24HourFormat(true)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.is24HourFormat)
    }

    @Test
    fun setEventsCalculatesLayoutPositionsForOverlappingEvents() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        viewModel.selectDate(today)

        val event1 = CalendarEvent(
            id = "1",
            title = "Meeting A",
            startTime = LocalDateTime.of(today, LocalTime.of(9, 0)),
            endTime = LocalDateTime.of(today, LocalTime.of(10, 30)),
        )
        val event2 = CalendarEvent(
            id = "2",
            title = "Meeting B",
            startTime = LocalDateTime.of(today, LocalTime.of(9, 30)),
            endTime = LocalDateTime.of(today, LocalTime.of(11, 0)),
        )

        viewModel.setEvents(listOf(event1, event2))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.events.size)

        val positionedToday = state.positionedEventsByDay[today]
        assertEquals(2, positionedToday?.size)

        val pos1 = positionedToday?.first { it.event.id == "1" }
        val pos2 = positionedToday?.first { it.event.id == "2" }

        assertEquals(0, pos1?.columnIndex)
        assertEquals(2, pos1?.totalColumns)

        assertEquals(1, pos2?.columnIndex)
        assertEquals(2, pos2?.totalColumns)
    }

    @Test
    fun authenticatedUserInitialsAreReflectedInUiState() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        fakeAuthRepository.emitAuth(
            AuthState.Authenticated(
                user = UserProfile(id = "123", email = "test@example.com", name = "Ada May")
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("AM", state.initials)
    }

    private class FakeAuthRepository : AuthRepository {
        private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
        override val authState: StateFlow<AuthState> = _authState

        fun emitAuth(state: AuthState) {
            _authState.value = state
        }

        override suspend fun login(email: String, password: String) {}
        override suspend fun signup(email: String, password: String) {}
        override suspend fun logout() { _authState.value = AuthState.Unauthenticated }
    }
}
