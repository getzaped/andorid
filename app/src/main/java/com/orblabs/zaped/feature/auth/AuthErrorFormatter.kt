package com.orblabs.zaped.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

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


/**
 * The red message above a sign-in/sign-up form. It animates in and out instead of making the
 * form jump, and goes away as soon as the user edits a field.
 */
@Composable
internal fun AuthErrorText(message: String?) {
    // Keep showing the last message while it animates out. A plain holder, not state:
    // it only needs to remember what was last shown, never to trigger a recomposition.
    val lastShown = remember { arrayOf("") }
    if (!message.isNullOrBlank()) lastShown[0] = message
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Text(
            text = lastShown[0],
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        )
    }
}
