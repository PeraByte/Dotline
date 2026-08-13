package com.koasac.dotsandboxes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColors = lightColorScheme(
    primary = md_primary_light,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    background = md_background_light,
    onBackground = LightPalette.textPrimary,
    surface = md_surface_light,
    onSurface = LightPalette.textPrimary,
    surfaceVariant = LightPalette.cardSurface,
    onSurfaceVariant = LightPalette.textSecondary,
)

private val DarkColors = darkColorScheme(
    primary = md_primary_dark,
    onPrimary = androidx.compose.ui.graphics.Color(0xFF0B0E1C),
    background = md_background_dark,
    onBackground = DarkPalette.textPrimary,
    surface = md_surface_dark,
    onSurface = DarkPalette.textPrimary,
    surfaceVariant = DarkPalette.cardSurface,
    onSurfaceVariant = DarkPalette.textSecondary,
)

/**
 * Root theme. Wires the Material 3 scheme together with the custom [AppPalette]
 * (exposed via [LocalAppPalette]) and the app typography.
 */
@Composable
fun DotlineTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val palette = if (darkTheme) DarkPalette else LightPalette

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
