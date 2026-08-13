package com.koasac.dotsandboxes.game.model

/** Which of the two players a line / box belongs to. */
enum class Player {
    ONE,
    TWO;

    fun other(): Player = if (this == ONE) TWO else ONE

    /** 0-based index, handy for colour lookups. */
    val index: Int get() = if (this == ONE) 0 else 1
}

/** Orientation of a line segment on the grid. */
enum class Orientation { HORIZONTAL, VERTICAL }

/**
 * A single line segment ("edge") between two adjacent dots.
 *
 * For a board with [rows] x [cols] dots:
 *  - A HORIZONTAL edge at (row, col) connects dot(row, col) -> dot(row, col + 1),
 *    so row in 0..rows-1 and col in 0..cols-2.
 *  - A VERTICAL edge at (row, col) connects dot(row, col) -> dot(row + 1, col),
 *    so row in 0..rows-2 and col in 0..cols-1.
 */
data class Edge(
    val orientation: Orientation,
    val row: Int,
    val col: Int,
)

/** The two game modes offered on the home screen. */
enum class GameMode {
    /** Two humans sharing the device. */
    PLAYER_VS_PLAYER,

    /** Human ([Player.ONE]) versus the built-in AI ([Player.TWO]). */
    PLAYER_VS_BOT,
}

/** Selectable board sizes, expressed as dots-per-side. */
enum class BoardSize(val dots: Int, val label: String) {
    SMALL(4, "Small"),
    MEDIUM(5, "Medium"),
    LARGE(6, "Large");

    /** Number of capturable boxes for this board. */
    val boxes: Int get() = (dots - 1) * (dots - 1)
}

/** High-level lifecycle of a single match. */
enum class GameStatus { PLAYING, FINISHED }

/**
 * Immutable snapshot of the board rendered by the UI. The [GameViewModel]
 * produces a fresh copy after every move.
 */
data class GameUiState(
    val mode: GameMode = GameMode.PLAYER_VS_PLAYER,
    val rows: Int = 5,
    val cols: Int = 5,
    val edges: Map<Edge, Player> = emptyMap(),
    val boxes: Map<Int, Player> = emptyMap(),
    val currentPlayer: Player = Player.ONE,
    val scoreOne: Int = 0,
    val scoreTwo: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    /** The most recently drawn edge, used to drive the draw animation / feedback. */
    val lastMove: Edge? = null,
    /** Box indices captured by the most recent move (for the fill animation). */
    val justCaptured: Set<Int> = emptySet(),
    /** True when the current player earned another turn by completing a box. */
    val extraTurnAwarded: Boolean = false,
    /** True while the bot is "thinking" so the board ignores human taps. */
    val isBotThinking: Boolean = false,
    /** Winner once [status] is FINISHED; null means a draw. */
    val winner: Player? = null,
) {
    val totalBoxes: Int get() = (rows - 1) * (cols - 1)
    val isHumanTurn: Boolean
        get() = status == GameStatus.PLAYING &&
            !(mode == GameMode.PLAYER_VS_BOT && currentPlayer == Player.TWO)
}
