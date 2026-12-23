package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Native Compose rendering of the approved Sonavia Jalur mark.
 * Kept as vector drawing so Android does not attempt to load an unsupported SVG resource.
 */
@Composable
fun SonaviaJalurMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scaleX = size.width / 64f
        val scaleY = size.height / 64f
        val scale = minOf(scaleX, scaleY)
        val path =
            Path().apply {
                moveTo(46f * scaleX, 17f * scaleY)
                cubicTo(40f * scaleX, 10f * scaleY, 22f * scaleX, 12f * scaleY, 22f * scaleX, 24f * scaleY)
                cubicTo(22f * scaleX, 36f * scaleY, 42f * scaleX, 28f * scaleY, 42f * scaleX, 40f * scaleY)
                cubicTo(42f * scaleX, 52f * scaleY, 24f * scaleX, 54f * scaleY, 18f * scaleX, 47f * scaleY)
            }
        drawPath(
            path = path,
            color = Color(0xFFEFE8DA),
            style = Stroke(width = 5.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = Color(0xFFC9A96A),
            radius = 4.5f * scale,
            center = Offset(47f * scaleX, 17f * scaleY),
        )
    }
}
