package com.orblabs.zaped.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe keys for full-screen destinations rendered *over* the signed-in
 * shell's tab pager ([MainScreen]) — e.g. a task detail or settings screen.
 *
 * Tab screens (Calendar, Tasks) are NOT keys: they are pages of the shell's
 * [androidx.compose.foundation.pager.HorizontalPager]. Add keys here only
 * when a destination needs its own back stack entry (typically with the
 * bottom bar hidden).
 */
@Serializable
sealed interface MainNavKey : NavKey
