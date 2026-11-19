package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun GridAgendaTransition(
    currentMode: CalendarViewMode,
    modifier: Modifier = Modifier,
    content: @Composable (CalendarViewMode) -> Unit
) {
    AnimatedContent(
        targetState = currentMode,
        transitionSpec = {
            if (targetState == CalendarViewMode.SCHEDULED || initialState == CalendarViewMode.SCHEDULED) {
                // Smooth slide/fade for Agenda vs Grid
                (slideInVertically(spring()) { it / 4 } + fadeIn(spring()) + scaleIn(initialScale = 0.95f)) togetherWith
                        (slideOutVertically(spring()) { -it / 4 } + fadeOut(spring()) + scaleOut(targetScale = 0.95f))
            } else {
                // Just fade when changing grid modes (1, 3, 7 days) if we want, or no transition if we use continuous pinch
                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
            }
        },
        modifier = modifier,
        label = "GridAgendaTransition"
    ) { mode ->
        content(mode)
    }
}
