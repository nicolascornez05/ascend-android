package com.ascend.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * ASCEND's compact geometric A mark.
 * Kept as native Compose vector drawing so it stays crisp at every density
 * and requires no network or external image asset.
 */
@Composable
fun AscendBrandMark(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.105f
        val blue = Color(0xFF246BFF)
        val white = Color(0xFFF4F7FF)
        val left = Offset(w * 0.16f, h * 0.84f)
        val peak = Offset(w * 0.50f, h * 0.13f)
        val right = Offset(w * 0.84f, h * 0.84f)

        drawLine(
            color = blue,
            start = left,
            end = peak,
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = white,
            start = peak,
            end = right,
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = blue,
            start = Offset(w * 0.31f, h * 0.60f),
            end = Offset(w * 0.69f, h * 0.60f),
            strokeWidth = stroke * 0.82f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = blue.copy(alpha = 0.55f),
            start = Offset(w * 0.50f, h * 0.60f),
            end = Offset(w * 0.50f, h * 0.84f),
            strokeWidth = stroke * 0.70f,
            cap = StrokeCap.Round
        )
    }
}
