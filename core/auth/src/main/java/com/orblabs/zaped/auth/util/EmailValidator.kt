package com.orblabs.zaped.auth.util

import android.util.Patterns

object EmailValidator {
    private val EMAIL_REGEX = Regex(
        "[a-zA-Z0-9+._%\\-]{1,256}" +
                "@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )

    /**
     * Returns true if [email] is a valid email address format, false otherwise.
     */
    fun isValid(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return false
        return try {
            Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
        } catch (_: NoClassDefFoundError) {
            EMAIL_REGEX.matches(trimmed)
        } catch (_: Exception) {
            EMAIL_REGEX.matches(trimmed)
        }
    }
}
