package com.orblabs.zaped.feature.askAi

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.orblabs.zaped.data.model.Task
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.data.repository.TodoRepository
import com.orblabs.zaped.network.model.NetworkError
import com.orblabs.zaped.network.model.NetworkResult
import com.orblabs.zaped.network.model.calendar.CalendarEventTimesDto
import com.orblabs.zaped.network.model.calendar.CreateCalendarEventRequest
import com.orblabs.zaped.network.model.calendar.UpdateCalendarEventRequest
import com.orblabs.zaped.network.model.tasks.CreateTodoRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** Something the assistant did, shown as a card under its reply. */
data class AiAction(
    val kind: Kind,
    val title: String,
    val detail: String? = null,
    /** The change didn't go through; [detail] says why. */
    val failed: Boolean = false,
) {
    enum class Kind(val isEvent: Boolean, val label: String) {
        TASK_ADDED(false, "Added"),
        TASK_COMPLETED(false, "Completed"),
        TASK_REOPENED(false, "Reopened"),
        TASK_DELETED(false, "Deleted"),
        EVENT_ADDED(true, "Added"),
        EVENT_UPDATED(true, "Updated"),
        EVENT_DELETED(true, "Deleted"),
    }
}

data class ChatMessage(
    val id: Long,
    val sender: MessageSender,
    val text: String,
    val isStreaming: Boolean = false,
    val actions: List<AiAction> = emptyList(),
    /** The reply failed; the UI offers to retry. */
    val isError: Boolean = false,
)

enum class MessageSender {
    USER,
    AI,
}

data class AskAiUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
)

/**
 * Ask Zaped: a Gemini chat that can read and change the user's tasks and events through
 * tools. Tool results carry ids and real outcomes, so the model can act on what it read and
 * never claims a change that failed.
 */
@HiltViewModel
class AskAiViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val calendarRepository: CalendarRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AskAiUiState())
    val uiState: StateFlow<AskAiUiState> = _uiState.asStateFlow()

    private var nextMessageId = 0L
    private var currentJob: Job? = null
    private var lastPrompt: String? = null

    private val zone: ZoneId get() = ZoneId.systemDefault()

    // --- Tools ---

    private val getTodosTool = FunctionDeclaration(
        name = "getTodos",
        description = "List the user's tasks with their ids. Open tasks only unless includeCompleted is true.",
        parameters = mapOf(
            "includeCompleted" to Schema.boolean("Also return completed tasks"),
        ),
        optionalParameters = listOf("includeCompleted"),
    )

    private val addTodoTool = FunctionDeclaration(
        name = "addTodo",
        description = "Create a task.",
        parameters = mapOf(
            "title" to Schema.string("What needs to be done"),
            "dueOn" to Schema.string("Due date, YYYY-MM-DD"),
            "scheduledAt" to Schema.string("A specific local time to do it, YYYY-MM-DDTHH:MM"),
            "priority" to Schema.integer("1 = high, 2 = medium, 3 = low. Leave out unless the user asks."),
        ),
        optionalParameters = listOf("dueOn", "scheduledAt", "priority"),
    )

    private val completeTodoTool = FunctionDeclaration(
        name = "completeTodo",
        description = "Mark a task done, or not done again. Get the id from getTodos.",
        parameters = mapOf(
            "id" to Schema.string("The task id"),
            "completed" to Schema.boolean("true to mark done, false to reopen"),
        ),
    )

    private val deleteTodoTool = FunctionDeclaration(
        name = "deleteTodo",
        description = "Delete a task. Get the id from getTodos.",
        parameters = mapOf("id" to Schema.string("The task id")),
    )

    private val getEventsTool = FunctionDeclaration(
        name = "getEvents",
        description = "List calendar events (with ids) between two local dates, at most 60 days apart.",
        parameters = mapOf(
            "from" to Schema.string("First day, YYYY-MM-DD"),
            "to" to Schema.string("Last day (inclusive), YYYY-MM-DD"),
        ),
    )

    private val addEventTool = FunctionDeclaration(
        name = "addEvent",
        description = "Create a calendar event in the user's default calendar.",
        parameters = mapOf(
            "title" to Schema.string("Event title"),
            "startsAt" to Schema.string("Local start, YYYY-MM-DDTHH:MM"),
            "endsAt" to Schema.string("Local end, YYYY-MM-DDTHH:MM. Defaults to one hour after the start."),
            "location" to Schema.string("Where it happens"),
        ),
        optionalParameters = listOf("endsAt", "location"),
    )

    private val updateEventTool = FunctionDeclaration(
        name = "updateEvent",
        description = "Rename or move an event. Get the id from getEvents. Moving only the start keeps its length.",
        parameters = mapOf(
            "id" to Schema.string("The event id"),
            "title" to Schema.string("New title"),
            "startsAt" to Schema.string("New local start, YYYY-MM-DDTHH:MM"),
            "endsAt" to Schema.string("New local end, YYYY-MM-DDTHH:MM"),
        ),
        optionalParameters = listOf("title", "startsAt", "endsAt"),
    )

    private val deleteEventTool = FunctionDeclaration(
        name = "deleteEvent",
        description = "Delete an event. Get the id from getEvents.",
        parameters = mapOf("id" to Schema.string("The event id")),
    )

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig { temperature = 0.3f },
            tools = listOf(
                Tool.functionDeclarations(
                    listOf(
                        getTodosTool, addTodoTool, completeTodoTool, deleteTodoTool,
                        getEventsTool, addEventTool, updateEventTool, deleteEventTool,
                    )
                )
            ),
            systemInstruction = content {
                text(
                    """
                    You are Zaped, a calm, practical planning assistant inside a calendar and task app.
                    - Use the tools to read and change the user's tasks and events. Never invent ids: look them up first.
                    - All times you send and receive are in the user's local time zone (given with each message). Do not convert to UTC.
                    - Each tool result has "ok". If it is false, tell the user plainly that the change did not happen and why.
                    - If a request is ambiguous (e.g. several tasks match), ask a short question instead of guessing. Confirm before deleting more than one item.
                    - Keep replies short: one or two sentences, or a brief bulleted list. You may use **bold** and "- " bullets; no headings or tables.
                    - Changes you make are shown to the user as cards, so don't repeat every detail of them.
                    """.trimIndent()
                )
            },
        )
    }

    private var chatInstance: Chat? = null
    private val chat: Chat
        get() = chatInstance ?: generativeModel.startChat().also { chatInstance = it }

    // --- Public API ---

    fun sendMessage(userPrompt: String) {
        val prompt = userPrompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return
        lastPrompt = prompt
        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage(nextId(), MessageSender.USER, prompt) +
                    ChatMessage(nextId(), MessageSender.AI, text = "", isStreaming = true),
                isLoading = true,
            )
        }
        currentJob = viewModelScope.launch { respond(prompt) }
    }

    /** Re-asks the last question after a failed reply. */
    fun retry() {
        val prompt = lastPrompt ?: return
        if (_uiState.value.isLoading) return
        // Drop the failed reply (and its question, which sendMessage adds back).
        _uiState.update { state ->
            val messages = state.messages.toMutableList()
            if (messages.lastOrNull()?.isError == true) messages.removeAt(messages.lastIndex)
            if (messages.lastOrNull()?.sender == MessageSender.USER) messages.removeAt(messages.lastIndex)
            state.copy(messages = messages)
        }
        sendMessage(prompt)
    }

    /** Stops the reply in progress, keeping whatever has arrived. */
    fun stop() {
        currentJob?.cancel()
    }

    /** Clears the conversation and starts a fresh chat with the model. */
    fun newChat() {
        currentJob?.cancel()
        currentJob = null
        chatInstance = null
        lastPrompt = null
        _uiState.value = AskAiUiState()
    }

    // --- Conversation ---

    private suspend fun respond(prompt: String) {
        val actions = mutableListOf<AiAction>()
        var text = ""
        try {
            var reply = chat.sendMessageStream(
                content {
                    text(prompt)
                    text(contextLine())
                }
            )
            var rounds = 0
            while (true) {
                val calls = mutableListOf<FunctionCallPart>()
                reply.collect { chunk ->
                    text += chunk.text.orEmpty()
                    calls += chunk.functionCalls
                    updateLastAiMessage(text, isStreaming = true, actions = actions)
                }
                if (calls.isEmpty() || rounds >= MAX_TOOL_ROUNDS) break
                rounds++
                val responses = calls.map { call ->
                    val (result, action) = executeTool(call)
                    if (action != null) {
                        actions += action
                        updateLastAiMessage(text, isStreaming = true, actions = actions)
                    }
                    FunctionResponsePart(call.name, result, call.id)
                }
                reply = chat.sendMessageStream(content("user") { responses.forEach { part(it) } })
            }
            val finalText = text.trim().ifEmpty { if (actions.isNotEmpty()) "Done." else "I don't have an answer for that." }
            updateLastAiMessage(finalText, isStreaming = false, actions = actions)
        } catch (e: CancellationException) {
            // Stopped by the user: keep what arrived rather than a spinner that never ends.
            updateLastAiMessage(text.trim().ifEmpty { "Stopped." }, isStreaming = false, actions = actions)
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Ask AI reply failed", e)
            // Start over next time: the chat history may hold an unanswered tool call.
            chatInstance = null
            val message = if (e.isOffline()) {
                "You're offline. Check your connection and try again."
            } else {
                "Something went wrong while answering. Try again."
            }
            updateLastAiMessage(message, isStreaming = false, actions = actions, isError = true)
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    /** Where and when the user is, sent with every message so relative dates resolve right. */
    private fun contextLine(): String {
        val now = ZonedDateTime.now(zone)
        return "(Context: it is ${now.format(ContextFormatter)} in time zone ${zone.id}.)"
    }

    // --- Tools ---

    private suspend fun executeTool(call: FunctionCallPart): Pair<JsonObject, AiAction?> = try {
        when (call.name) {
            "getTodos" -> getTodos(call.args) to null
            "addTodo" -> addTodo(call.args)
            "completeTodo" -> completeTodo(call.args)
            "deleteTodo" -> deleteTodo(call.args)
            "getEvents" -> getEvents(call.args) to null
            "addEvent" -> addEvent(call.args)
            "updateEvent" -> updateEvent(call.args)
            "deleteEvent" -> deleteEvent(call.args)
            else -> failure("Unknown tool ${call.name}") to null
        }
    } catch (e: Exception) {
        Log.e(TAG, "Tool ${call.name} failed", e)
        failure(e.message ?: "The action failed") to null
    }

    private suspend fun getTodos(args: Map<String, JsonElement>): JsonObject {
        val includeCompleted = args.bool("includeCompleted") ?: false
        return when (val result = todoRepository.getTodos()) {
            is NetworkResult.Error -> failure(result.error.describe())
            is NetworkResult.Success -> buildJsonObject {
                put("ok", true)
                putJsonArray("todos") {
                    result.data
                        .filter { includeCompleted || !it.completed }
                        .take(MAX_LISTED_ITEMS)
                        .forEach { todo ->
                            addJsonObject {
                                put("id", todo.id)
                                put("title", todo.text)
                                put("completed", todo.completed)
                                todo.dueOn?.let { put("dueOn", it) }
                                todo.scheduledAt?.let { scheduled ->
                                    parseDateTime(scheduled)?.let { put("scheduledAt", it.format(LocalFormatter)) }
                                }
                                if (todo.priority in 1..3) put("priority", todo.priority)
                            }
                        }
                }
            }
        }
    }

    private suspend fun addTodo(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val title = args.string("title")?.takeIf { it.isNotBlank() }
            ?: return failure("A title is required") to null
        val scheduled = args.string("scheduledAt")?.let(::parseDateTime)
        val dueOn = args.string("dueOn")?.let(::parseDate) ?: scheduled?.toLocalDate()
        val priority = args.int("priority")?.takeIf { it in 1..3 }
        val result = todoRepository.createTodo(
            CreateTodoRequest(
                text = title,
                dueOn = dueOn?.toString(),
                scheduledAt = scheduled?.atZone(zone)?.toInstant()?.toString(),
                priority = priority,
            )
        )
        val detail = when {
            scheduled != null -> scheduled.format(DateTimeLabel)
            dueOn != null -> dueOn.format(DateLabel)
            else -> null
        }
        return when (result) {
            is NetworkResult.Success -> buildJsonObject {
                put("ok", true)
                put("id", result.data.id)
            } to AiAction(AiAction.Kind.TASK_ADDED, title, detail)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(AiAction.Kind.TASK_ADDED, title, result.error.describe(), failed = true)
        }
    }

    private suspend fun completeTodo(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val id = args.string("id") ?: return failure("An id is required") to null
        val completed = args.bool("completed") ?: true
        val todo = findTodo(id) ?: return failure("No task with id $id") to null
        val kind = if (completed) AiAction.Kind.TASK_COMPLETED else AiAction.Kind.TASK_REOPENED
        return when (val result = todoRepository.setCompleted(id, completed)) {
            is NetworkResult.Success -> buildJsonObject { put("ok", true) } to AiAction(kind, todo.text)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(kind, todo.text, result.error.describe(), failed = true)
        }
    }

    private suspend fun deleteTodo(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val id = args.string("id") ?: return failure("An id is required") to null
        val todo = findTodo(id) ?: return failure("No task with id $id") to null
        return when (val result = todoRepository.deleteTodo(id)) {
            is NetworkResult.Success -> buildJsonObject { put("ok", true) } to
                AiAction(AiAction.Kind.TASK_DELETED, todo.text)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(AiAction.Kind.TASK_DELETED, todo.text, result.error.describe(), failed = true)
        }
    }

    private suspend fun getEvents(args: Map<String, JsonElement>): JsonObject {
        val today = LocalDate.now(zone)
        val first = args.string("from")?.let(::parseDate) ?: today
        val lastRequested = args.string("to")?.let(::parseDate) ?: first.plusDays(7)
        val (from, last) = if (lastRequested.isBefore(first)) lastRequested to first else first to lastRequested
        // The API allows 62 days per request.
        val maxLastDay = from.plusDays(MAX_EVENT_RANGE_DAYS - 1)
        val lastDay = if (last.isAfter(maxLastDay)) maxLastDay else last
        val end = lastDay.plusDays(1)
        val result = calendarRepository.getEvents(
            from = from.atStartOfDay(zone).toInstant().toString(),
            to = end.atStartOfDay(zone).toInstant().toString(),
            fromDay = from.toString(),
            toDay = end.toString(),
        )
        return when (result) {
            is NetworkResult.Error -> failure(result.error.describe())
            is NetworkResult.Success -> buildJsonObject {
                put("ok", true)
                put("from", from.toString())
                put("to", lastDay.toString())
                putJsonArray("events") {
                    result.data.sortedBy { it.startTime }.take(MAX_LISTED_ITEMS).forEach { event ->
                        addJsonObject {
                            put("id", event.id)
                            put("title", event.title)
                            if (event.isAllDay) {
                                put("allDay", true)
                                put("date", event.startTime.toLocalDate().toString())
                            } else {
                                put("startsAt", event.startTime.format(LocalFormatter))
                                put("endsAt", event.endTime.format(LocalFormatter))
                            }
                            if (event.location.isNotBlank()) put("location", event.location)
                            if (event.calendarName.isNotBlank()) put("calendar", event.calendarName)
                            event.responseStatus?.let { put("myResponse", it) }
                            put("canEdit", event.isEditable)
                        }
                    }
                }
            }
        }
    }

    private suspend fun addEvent(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val title = args.string("title")?.takeIf { it.isNotBlank() }
            ?: return failure("A title is required") to null
        val start = args.string("startsAt")?.let(::parseDateTime)
            ?: return failure("A valid start time is required (YYYY-MM-DDTHH:MM)") to null
        val end = args.string("endsAt")?.let(::parseDateTime)?.takeIf { it.isAfter(start) } ?: start.plusHours(1)
        val result = calendarRepository.createEvent(
            CreateCalendarEventRequest(
                title = title,
                location = args.string("location")?.takeIf { it.isNotBlank() },
                times = timesOf(start, end),
            )
        )
        val label = timeRangeLabel(start, end)
        return when (result) {
            is NetworkResult.Success -> buildJsonObject {
                put("ok", true)
                put("id", result.data.id)
                put("calendar", result.data.calendarName)
            } to AiAction(AiAction.Kind.EVENT_ADDED, title, label)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(AiAction.Kind.EVENT_ADDED, title, result.error.describe(), failed = true)
        }
    }

    private suspend fun updateEvent(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val id = args.string("id") ?: return failure("An id is required") to null
        val existing = calendarRepository.events.first().firstOrNull { it.id == id }
        val newTitle = args.string("title")?.takeIf { it.isNotBlank() }
        val newStart = args.string("startsAt")?.let(::parseDateTime)
        val newEnd = args.string("endsAt")?.let(::parseDateTime)
        if (newTitle == null && newStart == null && newEnd == null) return failure("Nothing to change") to null

        val range: Pair<LocalDateTime, LocalDateTime>? = if (newStart != null || newEnd != null) {
            // Moving only the start keeps the event's length.
            val length = existing?.let { Duration.between(it.startTime, it.endTime) }
                ?.takeIf { !it.isNegative && !it.isZero }
                ?: Duration.ofHours(1)
            val start: LocalDateTime = newStart ?: existing?.startTime
                ?: return failure("A start time is required") to null
            val end: LocalDateTime = if (newEnd != null && newEnd.isAfter(start)) newEnd else start.plus(length)
            start to end
        } else {
            null
        }
        val times = range?.let { (start, end) -> timesOf(start, end) }
        val result = calendarRepository.updateEvent(id, UpdateCalendarEventRequest(title = newTitle, times = times))
        val title = newTitle ?: existing?.title ?: "Event"
        val label = range?.let { (start, end) -> timeRangeLabel(start, end) }
        return when (result) {
            is NetworkResult.Success -> buildJsonObject { put("ok", true) } to
                AiAction(AiAction.Kind.EVENT_UPDATED, title, label)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(AiAction.Kind.EVENT_UPDATED, title, result.error.describe(), failed = true)
        }
    }

    private suspend fun deleteEvent(args: Map<String, JsonElement>): Pair<JsonObject, AiAction?> {
        val id = args.string("id") ?: return failure("An id is required") to null
        val title = calendarRepository.events.first().firstOrNull { it.id == id }?.title ?: "Event"
        return when (val result = calendarRepository.deleteEvent(id)) {
            is NetworkResult.Success -> buildJsonObject { put("ok", true) } to
                AiAction(AiAction.Kind.EVENT_DELETED, title)
            is NetworkResult.Error -> failure(result.error.describe()) to
                AiAction(AiAction.Kind.EVENT_DELETED, title, result.error.describe(), failed = true)
        }
    }

    // --- Helpers ---

    private suspend fun findTodo(id: String): Task? =
        todoRepository.todos.first().firstOrNull { it.id == id }
            ?: (todoRepository.getTodos() as? NetworkResult.Success)?.data?.firstOrNull { it.id == id }

    private fun timesOf(start: LocalDateTime, end: LocalDateTime) = CalendarEventTimesDto(
        startsAt = start.atZone(zone).toInstant().toString(),
        endsAt = end.atZone(zone).toInstant().toString(),
        timeZone = zone.id,
    )

    private fun timeRangeLabel(start: LocalDateTime, end: LocalDateTime): String {
        val sameDay = start.toLocalDate() == end.toLocalDate()
        return if (sameDay) {
            "${start.format(DateTimeLabel)} – ${end.format(TimeLabel)}"
        } else {
            "${start.format(DateTimeLabel)} – ${end.format(DateTimeLabel)}"
        }
    }

    /**
     * Reads a time the model sent, as local time. Accepts plain local times (asked for),
     * and tolerates offsets or UTC by converting them to the user's zone.
     */
    private fun parseDateTime(raw: String): LocalDateTime? {
        val value = raw.trim()
        return runCatching { LocalDateTime.parse(value) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).atZoneSameInstant(zone).toLocalDateTime() }.getOrNull()
            ?: runCatching { Instant.parse(value).atZone(zone).toLocalDateTime() }.getOrNull()
            ?: runCatching { LocalDateTime.parse(value.replace(' ', 'T')) }.getOrNull()
            ?: parseDate(value)?.atTime(9, 0)
    }

    private fun parseDate(raw: String): LocalDate? {
        val value = raw.trim()
        return runCatching { LocalDate.parse(value) }.getOrNull()
            ?: runCatching { LocalDate.parse(value.take(10)) }.getOrNull()
    }

    private fun failure(reason: String) = buildJsonObject {
        put("ok", false)
        put("error", reason)
    }

    private fun NetworkError.describe(): String = when (this) {
        NetworkError.NetworkUnavailable -> "The device is offline"
        NetworkError.Unauthorized -> "The user's session has expired"
        is NetworkError.HttpError ->
            Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(message)?.groupValues?.get(1)
                ?: "The server refused it (HTTP $statusCode)"
        else -> "Something went wrong"
    }

    private fun Throwable.isOffline(): Boolean =
        generateSequence(this) { it.cause }.any { it is IOException }

    private fun Map<String, JsonElement>.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }

    private fun Map<String, JsonElement>.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.let { it.booleanOrNull ?: it.contentOrNull?.toBooleanStrictOrNull() }

    private fun Map<String, JsonElement>.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.let { it.intOrNull ?: it.contentOrNull?.toDoubleOrNull()?.toInt() }

    private fun updateLastAiMessage(
        text: String,
        isStreaming: Boolean,
        actions: List<AiAction>,
        isError: Boolean = false,
    ) {
        _uiState.update { state ->
            val last = state.messages.lastOrNull()
            if (last == null || last.sender != MessageSender.AI) return@update state
            state.copy(
                messages = state.messages.dropLast(1) + last.copy(
                    text = text,
                    isStreaming = isStreaming,
                    actions = actions.toList(),
                    isError = isError,
                )
            )
        }
    }

    private fun nextId(): Long = nextMessageId++

    private companion object {
        const val TAG = "AskAiViewModel"
        /** Tool call/response rounds allowed per reply, so a confused model can't loop forever. */
        const val MAX_TOOL_ROUNDS = 5
        const val MAX_LISTED_ITEMS = 40
        const val MAX_EVENT_RANGE_DAYS = 60L

        val ContextFormatter: DateTimeFormatter =
            DateTimeFormatter.ofPattern("EEEE, yyyy-MM-dd'T'HH:mm", Locale.ENGLISH)
        val LocalFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
        val DateLabel: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
        val DateTimeLabel: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a")
        val TimeLabel: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")
    }
}
