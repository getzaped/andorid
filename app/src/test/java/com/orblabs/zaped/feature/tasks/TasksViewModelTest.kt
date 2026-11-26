package com.orblabs.zaped.feature.tasks

import com.orblabs.zaped.network.api.CalendarApiService
import com.orblabs.zaped.network.api.TodoApiService
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.tasks.TodoDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeTodoApiService = FakeTodoApiService()
    private val fakeCalendarApiService = FakeCalendarApiService()
    private lateinit var viewModel: TasksViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TasksViewModel(fakeTodoApiService, fakeCalendarApiService)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadTodosPopulatesTaskGroupsInUiState() = runTest {
        val todayStr = LocalDate.now().toString()
        fakeTodoApiService.response = NetworkResult.Success(
            listOf(
                TodoDto(
                    id = "todo-1",
                    text = "Finish API integration",
                    completed = false,
                    dueOn = todayStr,
                    priority = 1,
                    createdAt = "2026-11-23T10:00:00Z",
                    listId = "list-1",
                )
            )
        )

        viewModel.uiState.onEach {}.launchIn(backgroundScope)
        viewModel.loadTodos()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        val todayGroup = state.taskGroups.find { it.title == "Today" }
        assertEquals(1, todayGroup?.tasks?.size)
        assertEquals("Finish API integration", todayGroup?.tasks?.first()?.title)
    }

    @Test
    fun toggleTaskCompletionUpdatesTaskState() = runTest {
        val todayStr = LocalDate.now().toString()
        fakeTodoApiService.response = NetworkResult.Success(
            listOf(
                TodoDto(
                    id = "todo-1",
                    text = "Write tests",
                    completed = false,
                    dueOn = todayStr,
                    priority = 2,
                    createdAt = "2026-11-23T10:00:00Z",
                    listId = "list-1",
                )
            )
        )

        viewModel.uiState.onEach {}.launchIn(backgroundScope)
        viewModel.loadTodos()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleTaskCompletion("todo-1", true)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        val todayGroup = state.taskGroups.find { it.title == "Today" }
        assertTrue(todayGroup?.tasks?.first()?.isCompleted == true)
    }

    @Test
    fun addTaskCallsCreateTodoAndUpdatesUiState() = runTest {
        val createdTodo = TodoDto(
            id = "created-1",
            text = "New Task",
            completed = false,
            dueOn = LocalDate.now().toString(),
            priority = 1,
            createdAt = "2026-11-23T10:00:00Z",
            listId = "",
        )
        fakeTodoApiService.createResponse = NetworkResult.Success(createdTodo)

        viewModel.uiState.onEach {}.launchIn(backgroundScope)
        viewModel.addTask("New Task", System.currentTimeMillis(), null, null, 1)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        val todayGroup = state.taskGroups.find { it.title == "Today" }
        assertEquals(1, todayGroup?.tasks?.size)
        assertEquals("New Task", todayGroup?.tasks?.first()?.title)
    }

    private class FakeTodoApiService : TodoApiService {
        var response: NetworkResult<List<TodoDto>> = NetworkResult.Success(emptyList())
        var createResponse: NetworkResult<TodoDto> = NetworkResult.Success(
            TodoDto(id = "1", text = "", completed = false, createdAt = "", listId = "")
        )
        var deleteResponse: NetworkResult<TodoDto> = NetworkResult.Success(
            TodoDto(id = "1", text = "", completed = false, createdAt = "", listId = "")
        )

        override suspend fun getTodos(): NetworkResult<List<TodoDto>> {
            return response
        }

        override suspend fun createTodo(request: com.orblabs.zaped.network.model.tasks.CreateTodoRequest): NetworkResult<TodoDto> {
            return createResponse
        }

        override suspend fun deleteTodo(id: String): NetworkResult<TodoDto> {
            return deleteResponse
        }
    }

    private class FakeCalendarApiService : CalendarApiService {
        var createResponse: NetworkResult<CalendarEventDto> = NetworkResult.Success(
            CalendarEventDto(id = "cal-1", title = "")
        )

        override suspend fun getEvents(
            from: String,
            to: String,
            fromDay: String,
            toDay: String,
        ): NetworkResult<List<CalendarEventDto>> {
            return NetworkResult.Success(emptyList())
        }

        override suspend fun createEvent(
            request: CreateCalendarEventRequest,
        ): NetworkResult<CalendarEventDto> {
            return createResponse
        }

        override suspend fun updateEvent(
            id: String,
            request: com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest,
        ): NetworkResult<CalendarEventDto> {
            return NetworkResult.Success(CalendarEventDto(id = id))
        }

        override suspend fun deleteEvent(
            id: String,
        ): NetworkResult<com.orblabs.zaped.network.model.calendar.DeleteCalendarEventResponse> {
            return NetworkResult.Success(com.orblabs.zaped.network.model.calendar.DeleteCalendarEventResponse(id = id))
        }
    }
}
