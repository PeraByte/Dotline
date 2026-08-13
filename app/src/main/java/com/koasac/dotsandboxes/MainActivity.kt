package com.koasac.dotsandboxes

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.koasac.dotsandboxes.ui.DotlineApp

/**
 * Single-activity host. Installs the Android 12+ splash screen (with a short
 * scale-and-fade exit), enables edge-to-edge, and hands off to Compose.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Smooth, quick exit animation — no artificial delay is added, so the
        // splash disappears as soon as the first Compose frame is ready.
        splashScreen.setOnExitAnimationListener { provider ->
            val icon = provider.iconView
            val scaleX = ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 0.7f)
            val scaleY = ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 0.7f)
            val fade = ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f)
            AnimatorSet().apply {
                playTogether(scaleX, scaleY, fade)
                duration = 280L
                interpolator = AccelerateInterpolator()
                doOnEnd { provider.remove() }
                start()
            }
        }

        setContent { DotlineApp() }
    }
}
