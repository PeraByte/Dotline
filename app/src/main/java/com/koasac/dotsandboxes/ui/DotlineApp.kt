package com.koasac.dotsandboxes.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.core.view.WindowCompat
import com.koasac.dotsandboxes.R
import com.koasac.dotsandboxes.ui.navigation.Navigator
import com.koasac.dotsandboxes.ui.navigation.Screen
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette
import com.koasac.dotsandboxes.ui.screens.AboutScreen
import com.koasac.dotsandboxes.ui.screens.GameScreen
import com.koasac.dotsandboxes.ui.screens.HomeScreen
import com.koasac.dotsandboxes.ui.screens.PrivacyScreen
import com.koasac.dotsandboxes.ui.theme.DotlineTheme

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

/**
 * Application root: owns the theme override, keeps system-bar icon colours in
 * sync, and renders the current screen with animated transitions.
 */
@Composable
fun DotlineApp() {
    // null = follow the system; the home-screen toggle flips it explicitly.
    var darkOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val isDark = darkOverride ?: isSystemInDarkTheme()

    val view = LocalView.current
    val context = LocalContext.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    DotlineTheme(darkTheme = isDark) {
        val palette = LocalAppPalette.current
        val navigator = remember { Navigator(Screen.Home) }
        BackHandler(enabled = navigator.canPop) { navigator.pop() }

        Box(Modifier.fillMaxSize().background(palette.gradientBottom)) {
            // HD branded backdrop, theme- and screen-aware, crossfading on change.
            Crossfade(
                targetState = backdropRes(navigator.current, isDark),
                animationSpec = tween(420),
                label = "backdrop",
            ) { resId ->
                Image(
                    painter = painterResource(resId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            AnimatedContent(
                targetState = navigator.current,
                transitionSpec = {
                    val direction = if (navigator.isForward) 1 else -1
                    (slideInHorizontally(tween(320)) { full -> direction * full } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(320)) { full -> -direction * full } + fadeOut(tween(220)))
                },
                label = "screen",
            ) { screen ->
                when (screen) {
                    Screen.Home -> HomeScreen(
                        isDark = isDark,
                        onToggleTheme = { darkOverride = !isDark },
                        onStart = { mode, size -> navigator.push(Screen.Game(mode, size)) },
                        onAbout = { navigator.push(Screen.About) },
                        onPrivacy = { navigator.push(Screen.Privacy) },
                    )

                    is Screen.Game -> GameScreen(
                        mode = screen.mode,
                        size = screen.size,
                        onBack = { navigator.pop() },
                    )

                    Screen.About -> AboutScreen(onBack = { navigator.pop() })
                    Screen.Privacy -> PrivacyScreen(onBack = { navigator.pop() })
                }
            }
        }
    }
}

/** Maps the current destination + theme to its HD backdrop drawable. */
@DrawableRes
private fun backdropRes(screen: Screen, isDark: Boolean): Int = when (screen) {
    Screen.Home -> if (isDark) R.drawable.bg_home_dark else R.drawable.bg_home_light
    is Screen.Game -> if (isDark) R.drawable.bg_game_dark else R.drawable.bg_game_light
    Screen.About -> if (isDark) R.drawable.bg_about_dark else R.drawable.bg_about_light
    Screen.Privacy -> if (isDark) R.drawable.bg_privacy_dark else R.drawable.bg_privacy_light
}
