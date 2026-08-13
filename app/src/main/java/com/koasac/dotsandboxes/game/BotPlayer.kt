package com.koasac.dotsandboxes.game

import com.koasac.dotsandboxes.game.model.Edge
import com.koasac.dotsandboxes.game.model.Player

/**
 * Strategic (non-random) AI for Player-vs-Bot mode.
 *
 * Decision order each turn:
 *  1. **Capture** — if any move completes one or more boxes, take the one that
 *     completes the most. (Completing a box grants another turn, so the bot will
 *     simply be asked again and keep capturing.)
 *  2. **Play safe** — otherwise prefer a move that does not give any box a third
 *     side, i.e. a move that hands the opponent nothing.
 *  3. **Sacrifice the least** — if every remaining move is unsafe, pick the one
 *     that opens the *smallest* chain, by simulating the opponent's greedy
 *     capture run and minimising the boxes they would immediately win.
 *
 * This produces the classic "don't be the one to open a chain" behaviour without
 * heavy search, so it stays instant even on the largest board.
 */
object BotPlayer {

    fun chooseMove(engine: GameEngine, bot: Player, human: Player): Edge? {
        val available = engine.availableEdges()
        if (available.isEmpty()) return null

        // 1. Capturing moves — pick the one that completes the most boxes.
        val capturing = available
            .map { it to engine.completedBoxesIfDrawn(it).size }
            .filter { it.second > 0 }
        if (capturing.isNotEmpty()) {
            val best = capturing.maxOf { it.second }
            return capturing.filter { it.second == best }.random().first
        }

        // 2. Safe moves — those that don't create a 3-sided box.
        val safe = available.filterNot { engine.createsThreeSidedBox(it) }
        if (safe.isNotEmpty()) {
            // Prefer safe moves that keep our own future options open by avoiding
            // edges adjacent to the most-filled boxes; a light tie-break only.
            val minPressure = safe.minOf { edgePressure(engine, it) }
            return safe.filter { edgePressure(engine, it) == minPressure }.random()
        }

        // 3. Every move is a sacrifice — give away as little as possible.
        return available.minByOrNull { boxesGivenAway(engine, it, human) }
    }

    /**
     * How many boxes the opponent would immediately collect if the bot played
     * [edge] and then the opponent greedily captured every available box.
     */
    private fun boxesGivenAway(engine: GameEngine, edge: Edge, opponent: Player): Int {
        val sim = engine.clone()
        sim.play(edge, opponent.other()) // the bot draws this edge (no box completed in this branch)
        var taken = 0
        while (true) {
            val capture = sim.availableEdges()
                .firstOrNull { sim.completedBoxesIfDrawn(it).isNotEmpty() } ?: break
            taken += sim.play(capture, opponent).size
        }
        return taken
    }

    /** Light heuristic: sum of "fullness" of the boxes an edge touches. Lower is calmer. */
    private fun edgePressure(engine: GameEngine, edge: Edge): Int =
        engine.adjacentBoxes(edge).sumOf { (r, c) -> engine.sidesDrawn(r, c) }
}
