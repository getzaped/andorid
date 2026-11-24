package com.orblabs.zaped.feature.calendar.model

import androidx.compose.ui.graphics.Color
import com.orblabs.zaped.theme.LightZapedColors
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventColorsTest {

    private val categories = LightZapedColors.categories

    @Test
    fun parsesSixDigitHexWithAndWithoutHash() {
        assertEquals(Color(0xFF4285F4), parseCalendarColor("#4285F4"))
        assertEquals(Color(0xFF4285F4), parseCalendarColor("4285F4"))
    }

    @Test
    fun parsesEightDigitHexAndHexPrefix() {
        assertEquals(Color(0x804285F4L), parseCalendarColor("#804285F4"))
        assertEquals(Color(0xFF4285F4), parseCalendarColor("0xFF4285F4"))
    }

    @Test
    fun invalidOrMissingColorReturnsNull() {
        assertNull(parseCalendarColor(null))
        assertNull(parseCalendarColor(""))
        assertNull(parseCalendarColor("not-a-color"))
        assertNull(parseCalendarColor("#12345"))
    }

    @Test
    fun eventWithoutColorFallsBackToCategoryPalette() {
        val event = event(colorHex = null, category = EventCategory.HEALTH)

        assertEquals(categories.health, event.eventCategoryColor(categories, isDark = false))
    }

    @Test
    fun invalidColorFallsBackToCategoryPalette() {
        val event = event(colorHex = "not-a-color")

        assertEquals(categories.work, event.eventCategoryColor(categories, isDark = false))
    }

    @Test
    fun calendarColorOverridesCategoryPalette() {
        val event = event(colorHex = "#4285F4", category = EventCategory.HEALTH)
        val color = event.eventCategoryColor(categories, isDark = false)

        assertEquals(Color(0xFF4285F4), color.bar)
        assertEquals(0.14f, color.bg.alpha, 0.01f)
        assertNotEquals(categories.health.fg, color.fg)
    }

    @Test
    fun darkThemeUsesStrongerFill() {
        val event = event(colorHex = "#4285F4")

        assertEquals(0.22f, event.eventCategoryColor(categories, isDark = true).bg.alpha, 0.01f)
    }

    private fun event(
        colorHex: String?,
        category: EventCategory = EventCategory.WORK,
    ) = CalendarEvent(
        id = "event",
        title = "Event",
        startTime = LocalDateTime.of(2026, 3, 30, 9, 0),
        endTime = LocalDateTime.of(2026, 3, 30, 10, 0),
        category = category,
        colorHex = colorHex,
    )
}
