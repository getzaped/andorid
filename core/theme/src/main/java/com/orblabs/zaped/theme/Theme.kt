package com.orblabs.zaped.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * M3 scheme mapped onto the zaped semantic tokens so stock Material
 * components stay on-system. Chrome (secondary/tertiary) is neutralized to
 * grays — "the only colour on screen is your time, your priorities, and what
 * the assistant is proposing".
 */
private val LightColorScheme = lightColorScheme(
    primary = Blue500,
    onPrimary = Gray0,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue700,
    secondary = Gray600,
    onSecondary = Gray0,
    secondaryContainer = Gray100,
    onSecondaryContainer = Gray700,
    tertiary = Gray600,
    onTertiary = Gray0,
    tertiaryContainer = Gray100,
    onTertiaryContainer = Gray700,
    error = Red500,
    onError = Gray0,
    errorContainer = Red50,
    onErrorContainer = Red950,
    background = Gray0,
    onBackground = Gray950,
    surface = Gray0,
    onSurface = Gray950,
    surfaceVariant = Gray200,
    onSurfaceVariant = Gray600,
    outline = Gray300,
    outlineVariant = Gray200,
    inverseSurface = Gray950,
    inverseOnSurface = Gray0,
    inversePrimary = Blue400,
    surfaceContainerLowest = Gray0,
    surfaceContainerLow = Gray50,
    surfaceContainer = Gray50,
    surfaceContainerHigh = Gray100,
    surfaceContainerHighest = Gray200,
    surfaceDim = Gray300,
    surfaceBright = Gray0,
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue500,
    onPrimary = Gray0,
    primaryContainer = OverlayBlue,
    onPrimaryContainer = Blue200,
    secondary = Gray400,
    onSecondary = Gray950,
    secondaryContainer = Gray700,
    onSecondaryContainer = Gray200,
    tertiary = Gray400,
    onTertiary = Gray950,
    tertiaryContainer = Gray700,
    onTertiaryContainer = Gray200,
    error = Red500,
    onError = Gray0,
    errorContainer = OverlayRed,
    onErrorContainer = Red200,
    background = Gray950,
    onBackground = Gray0,
    surface = Gray800,
    onSurface = Gray0,
    surfaceVariant = Gray700,
    onSurfaceVariant = Gray400,
    outline = Gray600,
    outlineVariant = Gray700,
    inverseSurface = Gray0,
    inverseOnSurface = Gray950,
    inversePrimary = Blue500,
    surfaceContainerLowest = Gray950,
    surfaceContainerLow = Gray900,
    surfaceContainer = Gray900,
    surfaceContainerHigh = Gray800,
    surfaceContainerHighest = Gray700,
    surfaceDim = Gray950,
    surfaceBright = Gray800,
)

@Composable
fun ZapedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val zapedColors = if (darkTheme) DarkZapedColors else LightZapedColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalZapedColors provides zapedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZapedTypography,
            shapes = ZapedShapes,
            content = content,
        )
    }
}
