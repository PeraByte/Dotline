package com.koasac.dotsandboxes.game

import com.koasac.dotsandboxes.game.model.Edge
import com.koasac.dotsandboxes.game.model.Orientation
import com.koasac.dotsandboxes.game.model.Player

/**
 * Pure, UI-agnostic Dots-and-Boxes rules engine for a [rows] x [cols] dot grid.
 *
 * It owns the two pieces of mutable game state — which edges have been drawn and
 * which boxes have been claimed — and exposes the queries the ViewModel and the
 * bot need. It performs no threading, animation or Android work, which keeps it
 * trivially testable and lets the bot [clone] and simulate freely.
 */
class GameEngine(val rows: Int, val cols: Int) {

    /** Drawn edges mapped to the player who drew them. */
    val drawnEdges: HashMap<Edge, Player> = HashMap()

    /** Captured boxes (flattened index) mapped to their owner. */
    val boxOwners: HashMap<Int, Player> = HashMap()

    val totalBoxes: Int = (rows - 1) * (cols - 1)

    fun boxIndex(row: Int, col: Int): Int = row * (cols - 1) + col

    /** The four edges that bound box (row, col). */
    fun boxSides(row: Int, col: Int): List<Edge> = listOf(
        Edge(Orientation.HORIZONTAL, row, col),       // top
        Edge(Orientation.HORIZONTAL, row + 1, col),   // bottom
        Edge(Orientation.VERTICAL, row, col),         // left
        Edge(Orientation.VERTICAL, row, col + 1),     // right
    )

    fun sidesDrawn(row: Int, col: Int): Int =
        boxSides(row, col).count { drawnEdges.containsKey(it) }

    /** Every legal edge on the board, drawn or not. */
    fun allEdges(): List<Edge> {
        val edges = ArrayList<Edge>()
        // Horizontal: rows of dots x (cols - 1) segments
        for (r in 0 until rows) {
            for (c in 0 until cols - 1) {
                edges.add(Edge(Orientation.HORIZONTAL, r, c))
            }
        }
        // Vertical: (rows - 1) segments x cols of dots
        for (r in 0 until rows - 1) {
            for (c in 0 until cols) {
                edges.add(Edge(Orientation.VERTICAL, r, c))
            }
        }
        return edges
    }

    /** Edges that have not been drawn yet. */
    fun availableEdges(): List<Edge> = allEdges().filterNot { drawnEdges.containsKey(it) }

    fun isDrawn(edge: Edge): Boolean = drawnEdges.containsKey(edge)

    /** The 1 or 2 boxes that an edge borders, as (row, col) pairs within bounds. */
    fun adjacentBoxes(edge: Edge): List<Pair<Int, Int>> {
        val result = ArrayList<Pair<Int, Int>>(2)
        when (edge.orientation) {
            Orientation.HORIZONTAL -> {
                // box above shares this edge as its bottom; box below as its top
                if (edge.row - 1 in 0..(rows - 2)) result.add(edge.row - 1 to edge.col)
                if (edge.row in 0..(rows - 2)) result.add(edge.row to edge.col)
            }
            Orientation.VERTICAL -> {
                // box to the left shares this edge as its right; box to the right as its left
                if (edge.col - 1 in 0..(cols - 2)) result.add(edge.row to edge.col - 1)
                if (edge.col in 0..(cols - 2)) result.add(edge.row to edge.col)
            }
        }
        return result
    }

    /** Boxes that would be *completed* (reach 4 sides) if [edge] were drawn now. */
    fun completedBoxesIfDrawn(edge: Edge): List<Pair<Int, Int>> {
        if (drawnEdges.containsKey(edge)) return emptyList()
        return adjacentBoxes(edge).filter { (r, c) -> sidesDrawn(r, c) == 3 }
    }

    /** True if drawing [edge] would give some box a 3rd side (handing the opponent a free box). */
    fun createsThreeSidedBox(edge: Edge): Boolean {
        if (drawnEdges.containsKey(edge)) return false
        return adjacentBoxes(edge).any { (r, c) -> sidesDrawn(r, c) == 2 }
    }

    /**
     * Apply a move. Records the edge for [player], claims any boxes it completes
     * and returns their flattened indices (empty if no box was completed).
     */
    fun play(edge: Edge, player: Player): List<Int> {
        if (drawnEdges.containsKey(edge)) return emptyList()
        drawnEdges[edge] = player
        val completed = adjacentBoxes(edge).filter { (r, c) -> sidesDrawn(r, c) == 4 }
        val indices = completed.map { (r, c) -> boxIndex(r, c) }
        for (i in indices) boxOwners[i] = player
        return indices
    }

    fun scoreOf(player: Player): Int = boxOwners.values.count { it == player }

    fun isFinished(): Boolean = boxOwners.size == totalBoxes

    /** Deep-ish copy used by the bot for look-ahead simulation. */
    fun clone(): GameEngine {
        val copy = GameEngine(rows, cols)
        copy.drawnEdges.putAll(drawnEdges)
        copy.boxOwners.putAll(boxOwners)
        return copy
    }

    fun reset() {
        drawnEdges.clear()
        boxOwners.clear()
    }
}
