package com.koasac.dotsandboxes.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.koasac.dotsandboxes.game.model.BoardSize
import com.koasac.dotsandboxes.game.model.GameMode

/** Destinations in the app. Kept as a tiny hand-rolled stack to avoid extra deps. */
sealed interface Screen {
    data object Home : Screen
    data class Game(val mode: GameMode, val size: BoardSize) : Screen
    data object About : Screen
    data object Privacy : Screen
}

/**
 * Minimal back-stack navigator backed by snapshot state so Compose observes it.
 * [isForward] lets the host pick the right slide direction for transitions.
 */
class Navigator(start: Screen) {
    val stack = mutableStateListOf(start)
    var isForward by mutableStateOf(true)
        private set

    val current: Screen get() = stack.last()
    val canPop: Boolean get() = stack.size > 1

    fun push(screen: Screen) {
        isForward = true
        stack.add(screen)
    }

    fun pop() {
        if (canPop) {
            isForward = false
            stack.removeAt(stack.lastIndex)
        }
    }

    /** Pop everything back to (and including) Home. */
    fun popToHome() {
        isForward = false
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}
