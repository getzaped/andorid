@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.orblabs.zaped.network.model.tasks

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateTodoRequest(
    @SerialName("text") val text: String,
    @SerialName("dueOn") val dueOn: String? = null,
    @SerialName("scheduledAt") val scheduledAt: String? = null,
    @SerialName("duration") val duration: Int? = null,
    @SerialName("priority") val priority: Int? = null,
    @SerialName("listId") val listId: String? = null,
)

@Serializable
data class TodoDto(
    @SerialName("id") val id: String,
    @SerialName("text") val text: String,
    @SerialName("completed") val completed: Boolean,
    @SerialName("dueOn") val dueOn: String? = null,
    @SerialName("scheduledAt") val scheduledAt: String? = null,
    @SerialName("duration") val duration: Long? = null,
    @SerialName("priority") val priority: Long? = null,
    @SerialName("createdAt") val createdAt: String = "",
    @SerialName("listId") val listId: String = "",
)
