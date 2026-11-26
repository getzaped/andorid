package com.orblabs.zaped.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe navigation keys for the app's destinations.
 *
 * The sealed interface + `@Serializable` combination lets Navigation 3
 * polymorphically persist the back stack across configuration changes and
 * process death.
 */
@Serializable
sealed interface ZapedNavKey : NavKey {

    /** Onboarding entry point (pre-auth). */
    @Serializable
    data object Welcome : ZapedNavKey

    /** Sign in screen (pre-auth). */
    @Serializable
    data object SignIn : ZapedNavKey

    /** Sign up screen (pre-auth). */
    @Serializable
    data object SignUp : ZapedNavKey

    /** Signed-in shell — hosts the bottom bar and the tab back stack. */
    @Serializable
    data object Main : ZapedNavKey
}
