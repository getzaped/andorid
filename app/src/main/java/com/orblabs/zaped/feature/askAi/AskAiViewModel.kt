package com.orblabs.zaped.feature.askAi

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.Chat
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionResponsePart
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.data.repository.TodoRepository
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

sealed interface RenderableUi {
    data class TaskCard(val title: String, val dueOn: String?) : RenderableUi
    data class EventCard(val title: String, val timeRange: String) : RenderableUi
}

data class ChatMessage(
    val sender: MessageSender,
    val text: String,
    val isStreaming: Boolean = false,
    val renderableUis: List<RenderableUi> = emptyList(),
)

enum class MessageSender {
    USER,
    AI,
}

data class AskAiUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AskAiViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val calendarRepository: CalendarRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AskAiUiState())
    val uiState: StateFlow<AskAiUiState> = _uiState.asStateFlow()

    private val TAG = "AskAiViewModel"

    private val addTodoTool = FunctionDeclaration(
        name = "addTodo",
        description = "Add a new task or to-do. Used when the user asks to create or schedule a task.",
        parameters = mapOf(
            "title" to Schema.string("The task description"),
            "dueOn" to Schema.string("Optional due date in ISO format, or null")
        ),
        optionalParameters = listOf("dueOn")
    )

    private val getTodosTool = FunctionDeclaration(
        name = "getTodos",
        description = "Get the user's current tasks and to-dos",
        parameters = emptyMap()
    )

    private val addEventTool = FunctionDeclaration(
        name = "addEvent",
        description = "Add a new calendar event. Used when the user asks to schedule a meeting or event.",
        parameters = mapOf(
            "title" to Schema.string("The event title"),
            "startsAt" to Schema.string("Start time in ISO format (e.g., 2024-05-15T10:00:00Z)"),
            "endsAt" to Schema.string("Optional end time in ISO format")
        ),
        optionalParameters = listOf("endsAt")
    )

    private val getEventsTool = FunctionDeclaration(
        name = "getEvents",
        description = "Get the user's calendar events within a time range",
        parameters = mapOf(
            "from" to Schema.string("Start time in ISO format"),
            "to" to Schema.string("End time in ISO format")
        )
    )

    private val deleteTodoTool = FunctionDeclaration(
        name = "deleteTodo",
        description = "Delete a task or to-do by id",
        parameters = mapOf(
            "id" to Schema.string("The task id")
        )
    )

    private val updateEventTool = FunctionDeclaration(
        name = "updateEvent",
        description = "Update a calendar event (title and/or time range)",
        parameters = mapOf(
            "id" to Schema.string("The event id"),
            "title" to Schema.string("New title (optional)"),
            "startsAt" to Schema.string("New start time in ISO format (optional)"),
            "endsAt" to Schema.string("New end time in ISO format (optional)")
        ),
        optionalParameters = listOf("title", "startsAt", "endsAt")
    )

    private val deleteEventTool = FunctionDeclaration(
        name = "deleteEvent",
        description = "Delete a calendar event by id",
        parameters = mapOf(
            "id" to Schema.string("The event id")
        )
    )

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.3f
            },
            tools = listOf(Tool.functionDeclarations(listOf(addTodoTool, getTodosTool, addEventTool, getEventsTool, deleteTodoTool, updateEventTool, deleteEventTool))),
            systemInstruction = content { text("You are Zaped AI, a personal assistant. Use tools to add/get tasks and events. You can format your text in Markdown.") }
        )
    }

    private var chatInstance: Chat? = null
    private val chat: Chat
        get() = chatInstance ?: generativeModel.startChat().also { chatInstance = it }

    private fun resetChat() { chatInstance = generativeModel.startChat() }

    private var currentJob: Job? = null

    fun cancelAndReset() {
        currentJob?.cancel()
        currentJob = null
        resetChat()
        _uiState.value = AskAiUiState()
    }

    fun sendMessage(userPrompt: String) {
        if (userPrompt.isBlank()) return
        if (_uiState.value.isLoading) return

        val userMessage = ChatMessage(sender = MessageSender.USER, text = userPrompt)
        val initialAiMessage = ChatMessage(sender = MessageSender.AI, text = "", isStreaming = true)

        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMessage + initialAiMessage,
            isLoading = true,
            error = null,
        )

        currentJob = viewModelScope.launch {
            try {
                Log.d(TAG, "Generating content stream...")
                var accumulatedText = ""
                val functionCalls = mutableListOf<FunctionCallPart>()

                chat.sendMessageStream(
                    content {
                        text(userPrompt)
                        text("Today is ${LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)}")
                    }
                ).collect { chunk ->
                    accumulatedText += chunk.text ?: ""
                    updateLastAiMessage(accumulatedText, isStreaming = true)

                    val newCalls = chunk.functionCalls
                    if (newCalls.isNotEmpty()) functionCalls += newCalls
                }

                if (functionCalls.isNotEmpty()) {
                    handleFunctionCalls(functionCalls, accumulatedText)
                } else {
                    updateLastAiMessage(accumulatedText.ifEmpty { "Ready!" }, isStreaming = false)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error in sendMessage", e)
                _uiState.value = _uiState.value.copy(
                    error = e.localizedMessage ?: "Failed to generate AI response",
                    isLoading = false,
                )
                val errorMsg = e.message ?: e.javaClass.simpleName
                updateLastAiMessage("Sorry, I encountered an error: $errorMsg", isStreaming = false)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private suspend fun handleFunctionCalls(functionCallParts: List<FunctionCallPart>, currentText: String) {
        var accumulatedText = currentText
        val renderableUis = mutableListOf<RenderableUi>()

        val functionResponses = functionCallParts.map { callPart ->
            Log.d(TAG, "Executing function: ${callPart.name}")
            val (resultObj, uiUpdate) = executeTool(callPart)
            if (uiUpdate != null) {
                renderableUis.add(uiUpdate)
                // Show it eagerly
                updateLastAiMessage(accumulatedText, isStreaming = true, renderableUis = renderableUis)
            }
            FunctionResponsePart(callPart.name, resultObj, callPart.id)
        }

        // Send back function responses via stream
        val newFunctionCalls = mutableListOf<FunctionCallPart>()
        chat.sendMessageStream(
            content("user") {
                functionResponses.forEach { part(it) }
            }
        ).collect { chunk ->
            accumulatedText += chunk.text ?: ""
            updateLastAiMessage(accumulatedText, isStreaming = true, renderableUis = renderableUis)

            val calls = chunk.functionCalls
            if (calls.isNotEmpty()) newFunctionCalls += calls
        }

        if (newFunctionCalls.isNotEmpty()) {
            handleFunctionCalls(newFunctionCalls, accumulatedText)
        } else {
            updateLastAiMessage(accumulatedText.ifEmpty { "Ready!" }, isStreaming = false, renderableUis = renderableUis)
        }
    }

    private suspend fun executeTool(callPart: FunctionCallPart): Pair<JsonObject, RenderableUi?> {
        return try {
            when (callPart.name) {
                "addTodo" -> {
                    val title = callPart.args["title"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: "Task"
                    val dueOn = callPart.args["dueOn"]?.let { if (it is JsonPrimitive) it.content else it.toString() }
                    val todoResult = todoRepository.createTodo(
                        CreateTodoRequest(text = title, dueOn = dueOn, priority = 1)
                    )
                    if (todoResult is NetworkResult.Success) {
                        todoRepository.refresh()
                    }
                    Pair(JsonObject(mapOf("status" to JsonPrimitive("success"))), RenderableUi.TaskCard(title, dueOn))
                }
                "getTodos" -> {
                    val todosText = when (val todosResult = todoRepository.getTodos()) {
                        is NetworkResult.Success -> {
                            val items = todosResult.data.take(10)
                            if (items.isEmpty()) "No tasks found"
                            else items.joinToString("\n") { "- Task: '${it.text}' (Completed: ${it.completed})" }
                        }
                        is NetworkResult.Error -> "Failed to get tasks"
                    }
                    Pair(JsonObject(mapOf("todos" to JsonPrimitive(todosText))), null)
                }
                "addEvent" -> {
                    val title = callPart.args["title"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: "Event"
                    val startsAtStr = callPart.args["startsAt"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: Instant.now().toString()
                    val endsAtStr = callPart.args["endsAt"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: startsAtStr

                    val startInstant = runCatching { Instant.parse(startsAtStr) }.getOrDefault(Instant.now())
                    val parsedEnd = runCatching { Instant.parse(endsAtStr) }.getOrDefault(startInstant.plusSeconds(3600))
                    val endInstant = if (parsedEnd.isAfter(startInstant)) parsedEnd else startInstant.plusSeconds(3600)

                    val eventResult = calendarRepository.createEvent(
                        CreateCalendarEventRequest(
                            title = title,
                            times = CalendarEventTimesDto(
                                startsAt = startInstant.toString(),
                                endsAt = endInstant.toString(),
                                timeZone = ZoneId.systemDefault().id,
                            )
                        )
                    )
                    if (eventResult is NetworkResult.Success) {
                        calendarRepository.refresh(LocalDate.now().minusDays(30), LocalDate.now().plusDays(30))
                    }
                    Pair(JsonObject(mapOf("status" to JsonPrimitive("success"))), RenderableUi.EventCard(title, "$startsAtStr to $endsAtStr"))
                }
                "getEvents" -> {
                    val fromRaw = callPart.args["from"]?.let { if (it is JsonPrimitive) it.content else it.toString() }
                    val toRaw = callPart.args["to"]?.let { if (it is JsonPrimitive) it.content else it.toString() }
                    val fromInstant = runCatching { Instant.parse(fromRaw ?: "") }.getOrDefault(Instant.now().minusSeconds(86400))
                    val toInstantRaw = runCatching { Instant.parse(toRaw ?: "") }.getOrDefault(Instant.now().plusSeconds(86400 * 7))
                    val (safeFrom, safeTo) = if (fromInstant.isAfter(toInstantRaw)) toInstantRaw to fromInstant else fromInstant to toInstantRaw
                    val fromDay = safeFrom.atZone(ZoneId.systemDefault()).toLocalDate().toString()
                    val toDay = safeTo.atZone(ZoneId.systemDefault()).toLocalDate().toString()

                    val eventsText = when (val eventsResult = calendarRepository.getEvents(
                        from = safeFrom.toString(),
                        to = safeTo.toString(),
                        fromDay = fromDay,
                        toDay = toDay,
                    )) {
                        is NetworkResult.Success -> {
                            val items = eventsResult.data.take(10)
                            if (items.isEmpty()) "No events found"
                            else items.joinToString("\n") { "- Event: '${it.title}' (${it.startTime})" }
                        }
                        is NetworkResult.Error -> "Failed to get events"
                    }
                    Pair(JsonObject(mapOf("events" to JsonPrimitive(eventsText))), null)
                }
                "deleteTodo" -> {
                    val id = callPart.args["id"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: ""
                    val result = todoRepository.deleteTodo(id)
                    if (result is NetworkResult.Success) {
                        todoRepository.refresh()
                    }
                    Pair(JsonObject(mapOf("status" to JsonPrimitive("success"))), null)
                }
                "updateEvent" -> {
                    val id = callPart.args["id"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: ""
                    val title = callPart.args["title"]?.let { if (it is JsonPrimitive) it.content else it.toString() }
                    val startsAtStr = callPart.args["startsAt"]?.let { if (it is JsonPrimitive) it.content else it.toString() }
                    val endsAtStr = callPart.args["endsAt"]?.let { if (it is JsonPrimitive) it.content else it.toString() }

                    val times = if (startsAtStr != null || endsAtStr != null) {
                        val startInstant = startsAtStr?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: Instant.now()
                        val endInstant = endsAtStr?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: startInstant.plusSeconds(3600)
                        val safeEnd = if (endInstant.isAfter(startInstant)) endInstant else startInstant.plusSeconds(3600)
                        CalendarEventTimesDto(
                            startsAt = startInstant.toString(),
                            endsAt = safeEnd.toString(),
                            timeZone = ZoneId.systemDefault().id,
                        )
                    } else null

                    val updateResult = calendarRepository.updateEvent(
                        id,
                        UpdateCalendarEventRequest(
                            title = title,
                            times = times,
                        )
                    )
                    if (updateResult is NetworkResult.Success) {
                        calendarRepository.refresh(LocalDate.now().minusDays(30), LocalDate.now().plusDays(30))
                    }
                    Pair(JsonObject(mapOf("status" to JsonPrimitive("success"))), null)
                }
                "deleteEvent" -> {
                    val id = callPart.args["id"]?.let { if (it is JsonPrimitive) it.content else it.toString() } ?: ""
                    val result = calendarRepository.deleteEvent(id)
                    if (result is NetworkResult.Success) {
                        calendarRepository.refresh(LocalDate.now().minusDays(30), LocalDate.now().plusDays(30))
                    }
                    Pair(JsonObject(mapOf("status" to JsonPrimitive("success"))), null)
                }
                else -> Pair(JsonObject(mapOf("error" to JsonPrimitive("Unknown function"))), null)
            }
        } catch (e: Exception) {
            Pair(JsonObject(mapOf("error" to JsonPrimitive(e.message ?: "Execution failed"))), null)
        }
    }

    private fun updateLastAiMessage(newText: String, isStreaming: Boolean, renderableUis: List<RenderableUi>? = null) {
        val currentMessages = _uiState.value.messages.toMutableList()
        if (currentMessages.isNotEmpty() && currentMessages.last().sender == MessageSender.AI) {
            currentMessages[currentMessages.lastIndex] = ChatMessage(
                sender = MessageSender.AI,
                text = newText,
                isStreaming = isStreaming,
                renderableUis = renderableUis ?: currentMessages.last().renderableUis,
            )
            _uiState.value = _uiState.value.copy(messages = currentMessages)
        }
    }
}