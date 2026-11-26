package com.orblabs.zaped.feature.auth

/**
 * Formats raw auth error messages into user-friendly text for Toasts and UI error states.
 */
fun formatUserFriendlyError(rawError: String): String {
    return when {
        rawError.contains("already exists", ignoreCase = true) -> "An account with this email already exists. Try signing in!"
        rawError.contains("Email must not be blank", ignoreCase = true) -> "Please enter your email address"
        rawError.contains("Name must not be blank", ignoreCase = true) -> "Please enter your name"
        rawError.contains("Google sign-in failed", ignoreCase = true) -> "Google sign-in failed. Please try again."
        rawError.contains("network", ignoreCase = true) -> "Unable to connect. Please check your internet connection."
        else -> rawError
    }
}
