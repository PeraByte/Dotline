package com.koasac.dotsandboxes.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Extra brand colours that don't map cleanly onto a Material [androidx.compose.material3.ColorScheme]
 * (player accents, board surfaces, the soft background gradient). Provided through
 * [LocalAppPalette] so any composable can read the active light/dark variant.
 */
@Immutable
data class AppPalette(
    val gradientTop: Color,
    val gradientBottom: Color,
    val boardSurface: Color,
    val boardBorder: Color,
    val dotIdle: Color,
    val lineIdle: Color,
    val playerOne: Color,
    val playerOneSoft: Color,
    val playerTwo: Color,
    val playerTwoSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val cardSurface: Color,
    val cardElevatedSurface: Color,
) {
    /** Convenience accessor for a player index (0 = player one, 1 = player two). */
    fun playerColor(index: Int): Color = if (index == 0) playerOne else playerTwo
    fun playerSoftColor(index: Int): Color = if (index == 0) playerOneSoft else playerTwoSoft
}

val LightPalette = AppPalette(
    gradientTop = Color(0xFFF4F6FD),
    gradientBottom = Color(0xFFE7EBF7),
    boardSurface = Color(0xFFFFFFFF),
    boardBorder = Color(0xFFE3E7F2),
    dotIdle = Color(0xFFC4CADD),
    lineIdle = Color(0xFFE7EAF3),
    playerOne = Color(0xFF5B6CFF),
    playerOneSoft = Color(0xFF5B6CFF),
    playerTwo = Color(0xFFFF6B6B),
    playerTwoSoft = Color(0xFFFF6B6B),
    textPrimary = Color(0xFF161A2C),
    textSecondary = Color(0xFF6B7390),
    cardSurface = Color(0xFFFFFFFF),
    cardElevatedSurface = Color(0xFFFFFFFF),
)

val DarkPalette = AppPalette(
    gradientTop = Color(0xFF141A33),
    gradientBottom = Color(0xFF080B18),
    boardSurface = Color(0xFF161C36),
    boardBorder = Color(0xFF273057),
    dotIdle = Color(0xFF424C78),
    lineIdle = Color(0xFF222A4A),
    playerOne = Color(0xFF7C8BFF),
    playerOneSoft = Color(0xFF7C8BFF),
    playerTwo = Color(0xFFFF8084),
    playerTwoSoft = Color(0xFFFF8084),
    textPrimary = Color(0xFFEDEFFA),
    textSecondary = Color(0xFF9AA3C7),
    cardSurface = Color(0xFF161C36),
    cardElevatedSurface = Color(0xFF1C2342),
)

val LocalAppPalette = staticCompositionLocalOf { LightPalette }

// --- Material 3 scheme seeds -------------------------------------------------
val md_primary_light = Color(0xFF5B6CFF)
val md_primary_dark = Color(0xFF7C8BFF)
val md_background_light = Color(0xFFF4F6FD)
val md_background_dark = Color(0xFF0B0E1C)
val md_surface_light = Color(0xFFFFFFFF)
val md_surface_dark = Color(0xFF161C36)
