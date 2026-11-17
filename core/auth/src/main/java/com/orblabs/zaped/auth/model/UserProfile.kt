package com.orblabs.zaped.auth.model

// TODO: Make Parcelable (with @Parcelize) once navigation lands; currently
// blocked by the AGP 9 built-in Kotlin parcelize bug (issuetracker 478401081).
data class UserProfile(
    val id: String,
    val email: String,
    val name: String? = null,
    val photoUrl: String? = null,
)

