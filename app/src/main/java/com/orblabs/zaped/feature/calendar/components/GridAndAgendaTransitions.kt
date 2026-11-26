package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode

/**
 * Switches between the agenda list and the time grid.
 *
 * Keyed on agenda-vs-grid only: 1-day and 3-day are the same grid at a different zoom, so
 * it stays composed (keeping its scroll and pager position) and morphs between them.
 */
@Composable
fun GridAgendaTransition(
    currentMode: CalendarViewMode,
    modifier: Modifier = Modifier,
    content: @Composable (isAgenda: Boolean) -> Unit
) {
    AnimatedContent(
        targetState = currentMode == CalendarViewMode.SCHEDULED,
        transitionSpec = {
            // Fade-through: the old view leaves quickly, the new one settles in.
            (fadeIn(tween(220, delayMillis = 90, easing = LinearOutSlowInEasing)) +
                scaleIn(tween(220, delayMillis = 90, easing = FastOutSlowInEasing), initialScale = 0.98f)) togetherWith
                fadeOut(tween(90, easing = FastOutSlowInEasing))
        },
        modifier = modifier,
        label = "GridAgendaTransition"
    ) { isAgenda ->
        content(isAgenda)
    }
}
