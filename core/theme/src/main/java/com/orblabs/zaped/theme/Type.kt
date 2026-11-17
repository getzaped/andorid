package com.orblabs.zaped.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Inter, only the weights the design language uses (400/500/600).
 * Bold maps to SemiBold rather than letting the system synthesize a 700.
 */
val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_semibold, FontWeight.Bold),
)

/** Inter alternates enabled globally in align.css (`font-feature-settings: "cv11", "ss01"`). */
const val BaseFontFeatures = "'cv11' 1, 'ss01' 1"

/** Tabular figures for every time and count (the `.num` rule). */
fun TextStyle.tabularFigures(): TextStyle = copy(
    fontFeatureSettings = listOfNotNull(fontFeatureSettings, "'tnum' 1")
        .filter { it.isNotBlank() }
        .joinToString(separator = ", "),
)

private val TitleH4 = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    letterSpacing = (-0.005).em,
    fontFeatureSettings = BaseFontFeatures,
)

private val TitleH5 = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 32.sp,
    fontFeatureSettings = BaseFontFeatures,
)

private val TitleH6 = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 28.sp,
    fontFeatureSettings = BaseFontFeatures,
)

/**
 * The zaped type ladder mapped onto Material 3 slots, so every stock
 * component inherits it. Titles 500, labels 500, paragraphs 400; tight
 * negative tracking at small sizes.
 */
val ZapedTypography = Typography(
    // The design language defines no display sizes; reuse the title scale.
    displayLarge = TitleH4,
    displayMedium = TitleH5,
    displaySmall = TitleH6,
    // title-h4 · 32/40 · 500
    headlineLarge = TitleH4,
    // title-h5 · 24/32 · 500
    headlineMedium = TitleH5,
    // title-h6 · 20/28 · 500
    headlineSmall = TitleH6,
    // label-lg · 18/24 · 500
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.015).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // label-md · 16/24 · 500
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.011).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // label-sm · 14/20 · 500
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.006).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // para-md · 16/24 · 400
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.011).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // para-sm · 14/20 · 400
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.006).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // para-xs · 12/16 · 400
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // label-sm · 14/20 · 500
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.006).em,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // label-xs · 12/16 · 500
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = BaseFontFeatures,
    ),
    // sub-xs · 12/16 · 500 · caps (+0.04em). Compose has no text-transform,
    // so call sites uppercase the string themselves.
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.04.em,
        fontFeatureSettings = BaseFontFeatures,
    ),
)

/** sub-2xs · 11/12 · 500 · caps — no M3 slot, expose directly. */
val Sub2xs = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 12.sp,
    letterSpacing = 0.02.em,
    fontFeatureSettings = BaseFontFeatures,
)
