package com.orblabs.zaped.network.model.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
)

@Serializable
data class SignupRequest(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
)

@Serializable
data class IdToken(
    @SerialName("token") val token: String
)

@Serializable
data class SocialLoginRequest(
    @SerialName("provider") val provider: String,
    @SerialName("idToken") val idToken: IdToken,
)

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("email") val email: String,
    @SerialName("name") val name: String? = null,
    @SerialName("emailVerified") val emailVerified: Boolean? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("updatedAt") val updatedAt: String? = null,
)

@Serializable
data class AuthResponse(
    @SerialName("token") val token: String = "",
    @SerialName("user") val user: UserDto,
    @SerialName("redirect") val redirect: Boolean? = null,
)

@Serializable
data class SessionResponse(
    @SerialName("user") val user: UserDto,
)
