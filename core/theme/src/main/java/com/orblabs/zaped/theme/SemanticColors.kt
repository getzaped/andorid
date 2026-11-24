package com.orblabs.zaped.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow

/** One calendar category: lighter fill, base bar, dark text. */
@Immutable
data class ZapedCategoryColor(
    val bg: Color,
    val bar: Color,
    val fg: Color,
)

/** The five calendar categories — colour is the user's taxonomy, not decoration. */
@Immutable
data class ZapedCategoryColors(
    val work: ZapedCategoryColor,
    val focus: ZapedCategoryColor,
    val meeting: ZapedCategoryColor,
    val health: ZapedCategoryColor,
    val personal: ZapedCategoryColor,
)

/**
 * zaped semantic design tokens (AlignUI style: role + weight number, so
 * `textSub600` reads as "secondary text" and flips correctly in dark mode).
 *
 * Raw ramps live in [Color.kt] and are mode-independent; these values flip.
 * [shadowXs]/[shadowMd] follow the elevation rule — borders do the work, the
 * shadow is only a hint; dark mode disables `xs`. Their dx/dy/blurRadius are
 * interpreted as dp by [zapedShadow].
 */
@Immutable
data class ZapedColors(
    val bgWhite0: Color,
    val bgWeak50: Color,
    val bgSoft200: Color,
    val bgSub300: Color,
    val bgSurface800: Color,
    val bgStrong950: Color,
    val textStrong950: Color,
    val textSub600: Color,
    val textSoft400: Color,
    val textDisabled300: Color,
    val textWhite0: Color,
    // Fixed white for text/icons on saturated fills (primary, AI, accents).
    // Unlike textWhite0, this never flips in dark mode.
    val textOnAccent: Color,
    val strokeStrong950: Color,
    val strokeSub300: Color,
    val strokeSoft200: Color,
    val primaryBase: Color,
    val primaryDarker: Color,
    val primaryAlpha10: Color,
    val primaryAlpha16: Color,
    // P3 high / P2 medium / P1 low task-priority flags.
    val priorityHigh: Color,
    val priorityMedium: Color,
    val priorityLow: Color,
    val aiBase: Color,
    val aiLighter: Color,
    val aiFg: Color,
    val shadowXs: Shadow,
    val shadowMd: Shadow,
    val categories: ZapedCategoryColors,
)

val LocalZapedColors = staticCompositionLocalOf<ZapedColors> {
    error("ZapedColors is provided by ZapedTheme — wrap content in ZapedTheme.")
}

val LightZapedColors = ZapedColors(
    bgWhite0 = Gray0,
    bgWeak50 = Gray50,
    bgSoft200 = Gray200,
    bgSub300 = Gray300,
    bgSurface800 = Gray800,
    bgStrong950 = Gray950,
    textStrong950 = Gray950,
    textSub600 = Gray600,
    textSoft400 = Gray400,
    textDisabled300 = Gray300,
    textWhite0 = Gray0,
    textOnAccent = Gray0,
    strokeStrong950 = Gray950,
    strokeSub300 = Gray300,
    strokeSoft200 = Gray200,
    primaryBase = Blue500,
    primaryDarker = Blue700,
    primaryAlpha10 = PrimaryAlpha10,
    primaryAlpha16 = PrimaryAlpha16,
    priorityHigh = Red500,
    priorityMedium = Yellow500,
    priorityLow = Green500,
    aiBase = Purple500,
    aiLighter = Purple50,
    aiFg = Purple950,
    shadowXs = Shadow(color = Color(0x080A0D14), offset = Offset(0f, 1f), blurRadius = 2f),
    shadowMd = Shadow(color = Color(0x1A0E121B), offset = Offset(0f, 16f), blurRadius = 20f), // 0 16px 32px -12px
    categories = ZapedCategoryColors(
        work = ZapedCategoryColor(bg = Blue50, bar = Blue500, fg = Blue950),
        focus = ZapedCategoryColor(bg = Teal50, bar = Teal500, fg = Teal950),
        meeting = ZapedCategoryColor(bg = Orange50, bar = Orange500, fg = Orange950),
        health = ZapedCategoryColor(bg = Green50, bar = Green500, fg = Green950),
        personal = ZapedCategoryColor(bg = Pink50, bar = Pink500, fg = Pink950),
    ),
)

val DarkZapedColors = ZapedColors(
    bgWhite0 = Gray950,
    bgWeak50 = Gray900,
    bgSoft200 = Gray700,
    bgSub300 = Gray600,
    bgSurface800 = Gray200,
    bgStrong950 = Gray0,
    textStrong950 = Gray0,
    textSub600 = Gray400,
    textSoft400 = Gray500,
    textDisabled300 = Gray600,
    textWhite0 = Gray950,
    textOnAccent = Gray0,
    strokeStrong950 = Gray0,
    strokeSub300 = Gray600,
    strokeSoft200 = Gray700,
    primaryBase = Blue500,
    primaryDarker = Blue700,
    primaryAlpha10 = PrimaryAlpha10,
    primaryAlpha16 = PrimaryAlpha16,
    priorityHigh = Red200,
    priorityMedium = Yellow500,
    priorityLow = Green200,
    aiBase = Purple500,
    aiLighter = OverlayPurple,
    aiFg = Purple200,
    // .dark disables shadow-xs ("0 0 #0000").
    shadowXs = Shadow(color = Color.Transparent),
    shadowMd = Shadow(color = Color(0x1A0E121B), offset = Offset(0f, 16f), blurRadius = 20f),
    categories = ZapedCategoryColors(
        work = ZapedCategoryColor(bg = OverlayBlue, bar = Blue500, fg = Blue200),
        focus = ZapedCategoryColor(bg = OverlayTeal, bar = Teal500, fg = Teal200),
        meeting = ZapedCategoryColor(bg = OverlayOrange, bar = Orange500, fg = Orange200),
        health = ZapedCategoryColor(bg = OverlayGreen, bar = Green500, fg = Green200),
        personal = ZapedCategoryColor(bg = OverlayPink, bar = Pink500, fg = Pink200),
    ),
)
