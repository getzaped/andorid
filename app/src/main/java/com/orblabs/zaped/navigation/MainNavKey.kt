package com.orblabs.zaped.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe keys for full-screen destinations pushed onto the *root* back
 * stack in [ZapedApp], rendered *over* the signed-in shell's tab pager
 * ([MainScreen]) — e.g. [Settings].
 *
 * Tab screens (Calendar, Tasks) are NOT keys: they are pages of the shell's
 * [androidx.compose.foundation.pager.HorizontalPager]. Add keys here only
 * for destinations that need their own back stack entry (typically with the
 * bottom bar hidden).
 */
@Serializable
sealed interface MainNavKey : NavKey {

    /** Full-screen settings, rendered over the tab pager (bottom bar hidden). */
    @Serializable
    data object Settings : MainNavKey
}
