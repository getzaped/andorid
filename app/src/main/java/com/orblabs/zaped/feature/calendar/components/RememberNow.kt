package com.orblabs.zaped.feature.calendar.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

/**
 * The current time, ticking on each minute boundary, so the now-line, "today" and
 * past-event dimming stay right while the screen is open.
 */
@Composable
internal fun rememberNow(): State<LocalDateTime> = produceState(LocalDateTime.now()) {
    while (true) {
        val now = LocalDateTime.now()
        value = now
        val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
        delay(ChronoUnit.MILLIS.between(now, nextMinute).coerceAtLeast(1L))
    }
}
