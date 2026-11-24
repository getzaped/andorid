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
data class IdTokenUserName(
    @SerialName("firstName") val firstName: String? = null,
    @SerialName("lastName") val lastName: String? = null,
)

@Serializable
data class IdTokenUser(
    @SerialName("email") val email: String? = null,
    @SerialName("name") val name: IdTokenUserName? = null,
)

@Serializable
data class IdToken(
    @SerialName("token") val token: String,
    @SerialName("accessToken") val accessToken: String? = null,
    @SerialName("expiresAt") val expiresAt: Long? = null,
    @SerialName("nonce") val nonce: String? = null,
    @SerialName("refreshToken") val refreshToken: String? = null,
    @SerialName("user") val user: IdTokenUser? = null,
)

@Serializable
data class SocialLoginRequest(
    @SerialName("provider") val provider: String,
    @SerialName("idToken") val idToken: IdToken? = null,
    @SerialName("additionalData") val additionalData: Map<String, String>? = null,
    @SerialName("additionalParams") val additionalParams: Map<String, String>? = null,
    @SerialName("callbackURL") val callbackURL: String? = null,
    @SerialName("disableRedirect") val disableRedirect: Boolean? = null,
    @SerialName("errorCallbackURL") val errorCallbackURL: String? = null,
    @SerialName("loginHint") val loginHint: String? = null,
    @SerialName("newUserCallbackURL") val newUserCallbackURL: String? = null,
    @SerialName("requestSignUp") val requestSignUp: Boolean? = null,
    @SerialName("scopes") val scopes: List<String>? = null,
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
    @SerialName("user") val user: UserDto? = null,
    @SerialName("redirect") val redirect: Boolean? = null,
    @SerialName("url") val url: String? = null,
)

@Serializable
data class SessionResponse(
    @SerialName("user") val user: UserDto,
)
