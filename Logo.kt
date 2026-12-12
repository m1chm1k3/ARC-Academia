package com.arc.academia.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** The ARC Academia mark: a simple graduation cap, drawn on a 108 x 108 grid. */
@Composable
fun GradCap(modifier: Modifier = Modifier.size(64.dp), board: Color? = null, base: Color? = null, tassel: Color? = null) {
    val boardC = board ?: if (A.isDark) Color(0xFFF2F8FF) else A.primary
    val baseC = base ?: A.accent
    val tasselC = tassel ?: if (A.isDark) A.primary else A.accent
    Canvas(modifier) {
        val u = size.minDimension / 108f
        fun p(x: Float, y: Float) = Offset(x * u, y * u)

        val basePath = Path().apply {
            moveTo(36f * u, 52f * u)
            lineTo(36f * u, 68f * u)
            quadraticBezierTo(54f * u, 80f * u, 72f * u, 68f * u)
            lineTo(72f * u, 52f * u)
            close()
        }
        drawPath(basePath, baseC)

        val boardPath = Path().apply {
            moveTo(54f * u, 34f * u)
            lineTo(84f * u, 48f * u)
            lineTo(54f * u, 62f * u)
            lineTo(24f * u, 48f * u)
            close()
        }
        drawPath(boardPath, boardC)

        drawLine(tasselC, p(81f, 49.5f), p(81f, 66f), strokeWidth = 2f * u, cap = StrokeCap.Round)
        drawRoundRect(tasselC, p(78.5f, 66f), Size(5f * u, 6.5f * u), CornerRadius(1.2f * u))
    }
}
