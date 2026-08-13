package com.koasac.dotsandboxes.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

/**
 * The Dotline brand mark drawn natively in Compose so it adapts to the active
 * theme (dots tint to the foreground colour, accents stay on-brand). Used on the
 * home screen and the result dialog.
 */
@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    val palette = LocalAppPalette.current
    val indigo = palette.playerOne
    val coral = palette.playerTwo
    val dot = palette.textPrimary

    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        fun p(f: Float) = f * s
        val stroke = p(0.05f)
        val dotRadius = p(0.052f)

        val a = 0.28f
        val b = 0.50f
        val c = 0.72f

        // captured box fill
        drawRect(
            color = indigo.copy(alpha = 0.16f),
            topLeft = Offset(p(a), p(a)),
            size = Size(p(b - a), p(b - a)),
        )

        // indigo box edges
        val box = listOf(
            Offset(p(a), p(a)) to Offset(p(b), p(a)),
            Offset(p(a), p(a)) to Offset(p(a), p(b)),
            Offset(p(b), p(a)) to Offset(p(b), p(b)),
            Offset(p(a), p(b)) to Offset(p(b), p(b)),
        )
        box.forEach { (start, end) ->
            drawLine(indigo, start, end, strokeWidth = stroke, cap = StrokeCap.Round)
        }

        // coral in-progress corner
        drawLine(coral, Offset(p(b), p(b)), Offset(p(c), p(b)), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(coral, Offset(p(c), p(b)), Offset(p(c), p(c)), strokeWidth = stroke, cap = StrokeCap.Round)

        // 3x3 dots
        val coords = listOf(a, b, c)
        for (fy in coords) {
            for (fx in coords) {
                drawCircle(dot, radius = dotRadius, center = Offset(p(fx), p(fy)))
            }
        }
    }
}
