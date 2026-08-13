package com.koasac.dotsandboxes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.game.model.Edge
import com.koasac.dotsandboxes.game.model.GameUiState
import com.koasac.dotsandboxes.game.model.Orientation
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/** Geometry of the dot grid inside a given canvas size. */
private class Geometry(
    val padX: Float,
    val padY: Float,
    val spacingX: Float,
    val spacingY: Float,
) {
    fun dot(row: Int, col: Int): Offset = Offset(padX + col * spacingX, padY + row * spacingY)
    val spacing: Float get() = min(spacingX, spacingY)

    companion object {
        fun of(width: Float, height: Float, rows: Int, cols: Int): Geometry {
            val pad = min(width, height) * 0.09f
            val spacingX = if (cols > 1) (width - 2 * pad) / (cols - 1) else 0f
            val spacingY = if (rows > 1) (height - 2 * pad) / (rows - 1) else 0f
            return Geometry(pad, pad, spacingX, spacingY)
        }
    }
}

/** Endpoints (as dot coordinates) of an edge. */
private fun Edge.endpoints(): Pair<Pair<Int, Int>, Pair<Int, Int>> = when (orientation) {
    Orientation.HORIZONTAL -> (row to col) to (row to col + 1)
    Orientation.VERTICAL -> (row to col) to (row + 1 to col)
}

/** Distance from point p to segment a-b. */
private fun distanceToSegment(p: Offset, a: Offset, b: Offset): Float {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val lenSq = abx * abx + aby * aby
    if (lenSq == 0f) return (p - a).getDistance()
    var t = ((p.x - a.x) * abx + (p.y - a.y) * aby) / lenSq
    t = t.coerceIn(0f, 1f)
    val proj = Offset(a.x + t * abx, a.y + t * aby)
    return (p - proj).getDistance()
}

/** Nearest *undrawn* edge to a tap, or null if nothing is close enough. */
private fun nearestEdge(
    pos: Offset,
    width: Float,
    height: Float,
    rows: Int,
    cols: Int,
    isDrawn: (Edge) -> Boolean,
): Edge? {
    val g = Geometry.of(width, height, rows, cols)
    val threshold = g.spacing * 0.36f
    var best: Edge? = null
    var bestDist = Float.MAX_VALUE

    fun consider(edge: Edge) {
        if (isDrawn(edge)) return
        val (a, b) = edge.endpoints()
        val d = distanceToSegment(pos, g.dot(a.first, a.second), g.dot(b.first, b.second))
        if (d < bestDist) {
            bestDist = d
            best = edge
        }
    }

    for (r in 0 until rows) for (c in 0 until cols - 1) consider(Edge(Orientation.HORIZONTAL, r, c))
    for (r in 0 until rows - 1) for (c in 0 until cols) consider(Edge(Orientation.VERTICAL, r, c))

    return if (bestDist <= threshold) best else null
}

/**
 * The interactive game board: soft card, idle grid hints, animated drawn lines,
 * animated captured-box fills, dots, and a tap pulse for feedback.
 */
@Composable
fun BoardView(
    state: GameUiState,
    onEdgeClicked: (Edge) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val latestState by rememberUpdatedState(state)
    val onTap by rememberUpdatedState(onEdgeClicked)

    // Per-edge draw progress (0 -> 1) keyed by edge.
    val lineProgress = remember { mutableStateMapOf<Edge, Animatable<Float, AnimationVector1D>>() }
    // Per-box fill progress keyed by box index.
    val boxProgress = remember { mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>() }
    // Single shared tap pulse.
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(state.edges) {
        val keys = state.edges.keys
        lineProgress.keys.retainAll(keys)
        keys.forEach { edge ->
            if (lineProgress[edge] == null) {
                val anim = Animatable(0f)
                lineProgress[edge] = anim
                launch { anim.animateTo(1f, tween(190, easing = FastOutSlowInEasing)) }
            }
        }
    }

    LaunchedEffect(state.boxes) {
        val keys = state.boxes.keys
        boxProgress.keys.retainAll(keys)
        keys.forEach { idx ->
            if (boxProgress[idx] == null) {
                val anim = Animatable(0f)
                boxProgress[idx] = anim
                launch { anim.animateTo(1f, tween(300, easing = LinearOutSlowInEasing)) }
            }
        }
    }

    LaunchedEffect(state.lastMove) {
        if (state.lastMove != null) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(420, easing = LinearOutSlowInEasing))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(palette.boardSurface)
            .border(BorderStroke(1.dp, palette.boardBorder), RoundedCornerShape(28.dp))
            .padding(6.dp)
            .pointerInput(state.rows, state.cols) {
                detectTapGestures { pos ->
                    if (!latestState.isHumanTurn) return@detectTapGestures
                    val edge = nearestEdge(
                        pos = pos,
                        width = size.width.toFloat(),
                        height = size.height.toFloat(),
                        rows = latestState.rows,
                        cols = latestState.cols,
                    ) { latestState.edges.containsKey(it) } ?: return@detectTapGestures
                    onTap(edge)
                }
            },
    ) {
        val g = Geometry.of(size.width, size.height, state.rows, state.cols)
        val stroke = max(3f, g.spacing * 0.11f)
        val dotRadius = max(3f, g.spacing * 0.085f)

        drawCapturedBoxes(state, g, palette::playerSoftColor, boxProgress)
        drawIdleGrid(state, g, palette.lineIdle, stroke * 0.5f)
        drawDrawnLines(state, g, palette, stroke, lineProgress)
        drawDots(state, g, palette.dotIdle, dotRadius)
        drawTapPulse(state, g, palette, pulse.value)
    }
}

private fun DrawScope.drawCapturedBoxes(
    state: GameUiState,
    g: Geometry,
    softColor: (Int) -> Color,
    progress: Map<Int, Animatable<Float, AnimationVector1D>>,
) {
    state.boxes.forEach { (index, owner) ->
        val row = index / (state.cols - 1)
        val col = index % (state.cols - 1)
        val topLeft = g.dot(row, col)
        val bottomRight = g.dot(row + 1, col + 1)
        val inset = g.spacing * 0.16f
        val p = progress[index]?.value ?: 1f
        val fullW = (bottomRight.x - topLeft.x) - inset * 2
        val fullH = (bottomRight.y - topLeft.y) - inset * 2
        val w = fullW * (0.6f + 0.4f * p)
        val h = fullH * (0.6f + 0.4f * p)
        val cx = (topLeft.x + bottomRight.x) / 2f
        val cy = (topLeft.y + bottomRight.y) / 2f
        drawRoundRect(
            color = softColor(owner.index).copy(alpha = 0.16f * p + 0.06f),
            topLeft = Offset(cx - w / 2f, cy - h / 2f),
            size = Size(w, h),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(g.spacing * 0.14f),
        )
    }
}

private fun DrawScope.drawIdleGrid(
    state: GameUiState,
    g: Geometry,
    color: Color,
    stroke: Float,
) {
    fun line(edge: Edge) {
        if (state.edges.containsKey(edge)) return
        val (a, b) = edge.endpoints()
        drawLine(
            color = color,
            start = g.dot(a.first, a.second),
            end = g.dot(b.first, b.second),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
    for (r in 0 until state.rows) for (c in 0 until state.cols - 1) line(Edge(Orientation.HORIZONTAL, r, c))
    for (r in 0 until state.rows - 1) for (c in 0 until state.cols) line(Edge(Orientation.VERTICAL, r, c))
}

private fun DrawScope.drawDrawnLines(
    state: GameUiState,
    g: Geometry,
    palette: com.koasac.dotsandboxes.ui.theme.AppPalette,
    stroke: Float,
    progress: Map<Edge, Animatable<Float, AnimationVector1D>>,
) {
    state.edges.forEach { (edge, owner) ->
        val (a, b) = edge.endpoints()
        val start = g.dot(a.first, a.second)
        val end = g.dot(b.first, b.second)
        val p = progress[edge]?.value ?: 1f
        val current = Offset(
            start.x + (end.x - start.x) * p,
            start.y + (end.y - start.y) * p,
        )
        drawLine(
            color = palette.playerColor(owner.index),
            start = start,
            end = current,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawDots(
    state: GameUiState,
    g: Geometry,
    color: Color,
    radius: Float,
) {
    for (r in 0 until state.rows) {
        for (c in 0 until state.cols) {
            drawCircle(color = color, radius = radius, center = g.dot(r, c))
        }
    }
}

private fun DrawScope.drawTapPulse(
    state: GameUiState,
    g: Geometry,
    palette: com.koasac.dotsandboxes.ui.theme.AppPalette,
    pulse: Float,
) {
    val edge = state.lastMove ?: return
    if (pulse <= 0f || pulse >= 1f) return
    val (a, b) = edge.endpoints()
    val start = g.dot(a.first, a.second)
    val end = g.dot(b.first, b.second)
    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
    val owner = state.edges[edge] ?: return
    drawCircle(
        color = palette.playerColor(owner.index).copy(alpha = (1f - pulse) * 0.35f),
        radius = g.spacing * (0.2f + 0.5f * pulse),
        center = mid,
    )
}
