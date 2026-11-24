package com.orblabs.zaped.feature.calendar.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedCategoryColor
import com.orblabs.zaped.theme.ZapedCategoryColors

/**
 * Colour an event block should use: the source calendar's colour when the API
 * provides one, otherwise the palette for the event's [CalendarEvent.category].
 */
@Composable
internal fun CalendarEvent.eventCategoryColor(): ZapedCategoryColor {
    val colors = LocalZapedColors.current
    return eventCategoryColor(
        categories = colors.categories,
        isDark = colors.bgWhite0.luminance() < 0.5f,
    )
}

internal fun CalendarEvent.eventCategoryColor(
    categories: ZapedCategoryColors,
    isDark: Boolean,
): ZapedCategoryColor {
    val base = parseCalendarColor(colorHex)
    return if (base == null) {
        categories.forCategory(category)
    } else {
        ZapedCategoryColor(
            bg = base.copy(alpha = if (isDark) 0.22f else 0.14f),
            bar = base,
            fg = lerp(
                base,
                if (isDark) Color.White else Color.Black,
                if (isDark) 0.6f else 0.55f,
            ),
        )
    }
}

internal fun ZapedCategoryColors.forCategory(category: EventCategory): ZapedCategoryColor = when (category) {
    EventCategory.WORK -> work
    EventCategory.FOCUS -> focus
    EventCategory.MEETING -> meeting
    EventCategory.HEALTH -> health
    EventCategory.PERSONAL -> personal
}

/** Parses "#RRGGBB", "#AARRGGBB" or "0x..." into a Compose [Color]; null when malformed. */
internal fun parseCalendarColor(hex: String?): Color? {
    val cleaned = hex
        ?.trim()
        ?.removePrefix("#")
        ?.removePrefix("0x")
        ?.removePrefix("0X")
        ?.takeIf { it.isNotEmpty() }
        ?: return null
    val value = cleaned.toLongOrNull(16) ?: return null
    return when (cleaned.length) {
        6 -> Color(0xFF000000L or value)
        8 -> Color(value)
        else -> null
    }
}
