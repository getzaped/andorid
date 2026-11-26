package com.orblabs.zaped.feature.auth

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

import androidx.compose.runtime.Composable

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



internal fun showAuthToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

/**
 * Shows a sign-in/sign-up failure as a Toast. Each new failure shows once: the form state
 * goes back to no error when the user retries or edits a field.
 */
@Composable
internal fun AuthErrorToast(message: String?, key: Any? = null) {
    val context = LocalContext.current
    LaunchedEffect(message, key) {
        if (!message.isNullOrBlank()) showAuthToast(context, message)
    }
}
