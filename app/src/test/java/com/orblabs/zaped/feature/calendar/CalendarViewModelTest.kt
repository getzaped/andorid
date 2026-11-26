package com.orblabs.zaped.feature.calendar

import com.orblabs.zaped.auth.model.AuthState
import com.orblabs.zaped.auth.model.UserProfile
import com.orblabs.zaped.auth.repository.AuthRepository
import com.orblabs.zaped.feature.calendar.model.CalendarEvent
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.network.api.CalendarApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventDto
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
    private val fakeCalendarApiService = FakeCalendarApiService()
    private lateinit var viewModel: CalendarViewModel

    private val today = LocalDate.of(2026, 3, 30)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CalendarViewModel(fakeAuthRepository, fakeCalendarApiService)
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
        assertEquals(CalendarViewMode.SCHEDULED, state.currentViewMode)
        assertFalse(state.is24HourFormat)
        assertTrue(state.events.isEmpty())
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
    fun allDayEventsDoNotSplitTimedEventsIntoColumns() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        viewModel.selectDate(today)

        val allDay = CalendarEvent(
            id = "all-day",
            title = "Holiday",
            startTime = today.atStartOfDay(),
            endTime = today.plusDays(1).atStartOfDay(),
            isAllDay = true,
        )
        val meeting = CalendarEvent(
            id = "meeting",
            title = "Orb labs",
            startTime = LocalDateTime.of(today, LocalTime.of(12, 0)),
            endTime = LocalDateTime.of(today, LocalTime.of(13, 0)),
        )

        viewModel.setEvents(listOf(allDay, meeting))
        testDispatcher.scheduler.advanceUntilIdle()

        val positionedToday = viewModel.uiState.value.positionedEventsByDay[today]
        assertEquals(1, positionedToday?.size)
        assertEquals("meeting", positionedToday?.first()?.event?.id)
        assertEquals(1, positionedToday?.first()?.totalColumns)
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

    @Test
    fun loadEventsFetchesAndPopulatesEventsInUiState() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) {
            viewModel.uiState.collect {}
        }
        fakeCalendarApiService.response = NetworkResult.Success(
            listOf(
                CalendarEventDto(
                    id = "evt-123",
                    title = "Orb labs",
                    description = "DC meet cheyam",
                    calendarColor = "#4285F4",
                    isAllDay = true,
                    startsAt = "2026-11-23T06:30:00.000Z",
                    endsAt = "2026-11-23T07:30:00.000Z"
                )
            )
        )

        viewModel.loadEvents(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 30))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.events.size)
        assertEquals("Orb labs", state.events.first().title)
        assertEquals("evt-123", state.events.first().id)
        assertEquals("#4285F4", state.events.first().colorHex)
        assertTrue(state.events.first().isAllDay)
    }

    private class FakeAuthRepository : AuthRepository {
        private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
        override val authState: StateFlow<AuthState> = _authState

        fun emitAuth(state: AuthState) {
            _authState.value = state
        }

        override suspend fun login(email: String, password: String) {}
        override suspend fun signup(name: String, email: String, password: String) {}
        override suspend fun loginWithGoogle(idToken: String) {}
        override suspend fun logout() { _authState.value = AuthState.Unauthenticated }
    }

    private class FakeCalendarApiService : CalendarApiService {
        var response: NetworkResult<List<CalendarEventDto>> = NetworkResult.Success(emptyList())

        override suspend fun getEvents(
            from: String,
            to: String,
            fromDay: String,
            toDay: String,
        ): NetworkResult<List<CalendarEventDto>> {
            return response
        }

        override suspend fun createEvent(
            request: com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest,
        ): NetworkResult<com.orblabs.zaped.network.model.calendar.CalendarEventDto> {
            return NetworkResult.Success(com.orblabs.zaped.network.model.calendar.CalendarEventDto(id = "cal-1", title = request.title))
        }

        override suspend fun updateEvent(
            id: String,
            request: com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest,
        ): NetworkResult<com.orblabs.zaped.network.model.calendar.CalendarEventDto> {
            return NetworkResult.Success(com.orblabs.zaped.network.model.calendar.CalendarEventDto(id = id, title = "updated"))
        }

        override suspend fun deleteEvent(
            id: String,
        ): NetworkResult<com.orblabs.zaped.network.model.calendar.DeleteCalendarEventResponse> {
            return NetworkResult.Success(com.orblabs.zaped.network.model.calendar.DeleteCalendarEventResponse(id = id))
        }
    }
}
