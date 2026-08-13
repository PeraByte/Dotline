package com.koasac.dotsandboxes.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.koasac.dotsandboxes.game.model.BoardSize
import com.koasac.dotsandboxes.game.model.Edge
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.game.model.GameStatus
import com.koasac.dotsandboxes.game.model.GameUiState
import com.koasac.dotsandboxes.game.model.Player
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Holds the live game and exposes it to Compose as a single observable
 * [GameUiState]. The View only ever calls [onEdgeClicked] and [restart]; all
 * rule enforcement, turn passing, scoring and bot scheduling happens here.
 */
class GameViewModel : ViewModel() {

    var uiState by mutableStateOf(GameUiState())
        private set

    private var engine = GameEngine(rows = 5, cols = 5)
    private var botJob: Job? = null

    private val humanPlayer = Player.ONE
    private val botPlayer = Player.TWO

    /**
     * Starts a fresh match for the given mode and board size. Called once per
     * Game-screen entry via `LaunchedEffect(mode, size)` (which does not re-fire on
     * ordinary recompositions), so each time the player opens a game they get a
     * clean board — even though this ViewModel is shared at the Activity scope.
     */
    fun configure(mode: GameMode, boardSize: BoardSize) {
        newGame(mode, boardSize.dots)
    }

    private fun newGame(mode: GameMode, dots: Int) {
        botJob?.cancel()
        engine = GameEngine(rows = dots, cols = dots)
        uiState = GameUiState(
            mode = mode,
            rows = dots,
            cols = dots,
            currentPlayer = Player.ONE,
        )
    }

    /** Restarts the current match with the same mode and board size. */
    fun restart() {
        newGame(uiState.mode, uiState.rows)
    }

    /** Human tapped an edge. Ignored if it's illegal or it's the bot's turn. */
    fun onEdgeClicked(edge: Edge) {
        val state = uiState
        if (state.status != GameStatus.PLAYING) return
        if (!state.isHumanTurn) return
        if (engine.isDrawn(edge)) return

        applyMove(edge, state.currentPlayer)

        if (uiState.status == GameStatus.PLAYING &&
            uiState.mode == GameMode.PLAYER_VS_BOT &&
            uiState.currentPlayer == botPlayer
        ) {
            runBot()
        }
    }

    /** Records a move and recomputes the full UI state (scores, turn, win, animation hints). */
    private fun applyMove(edge: Edge, player: Player) {
        val captured = engine.play(edge, player).toSet()
        val finished = engine.isFinished()
        val earnedExtraTurn = captured.isNotEmpty()
        val nextPlayer = if (earnedExtraTurn) player else player.other()

        uiState = uiState.copy(
            edges = HashMap(engine.drawnEdges),
            boxes = HashMap(engine.boxOwners),
            currentPlayer = if (finished) player else nextPlayer,
            scoreOne = engine.scoreOf(Player.ONE),
            scoreTwo = engine.scoreOf(Player.TWO),
            status = if (finished) GameStatus.FINISHED else GameStatus.PLAYING,
            lastMove = edge,
            justCaptured = captured,
            extraTurnAwarded = earnedExtraTurn && !finished,
            winner = if (finished) computeWinner() else null,
        )
    }

    private fun computeWinner(): Player? {
        val one = engine.scoreOf(Player.ONE)
        val two = engine.scoreOf(Player.TWO)
        return when {
            one > two -> Player.ONE
            two > one -> Player.TWO
            else -> null // draw
        }
    }

    /** Drives the bot. It keeps moving while it owns the turn (i.e. while it keeps capturing). */
    private fun runBot() {
        botJob?.cancel()
        botJob = viewModelScope.launch {
            uiState = uiState.copy(isBotThinking = true)
            while (isActive &&
                uiState.status == GameStatus.PLAYING &&
                uiState.currentPlayer == botPlayer
            ) {
                delay(if (engine.drawnEdges.isEmpty()) 250 else 430)
                val move = BotPlayer.chooseMove(engine, botPlayer, humanPlayer) ?: break
                applyMove(move, botPlayer)
            }
            uiState = uiState.copy(isBotThinking = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        botJob?.cancel()
    }
}
