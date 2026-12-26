package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Sampul pengganti saat lagu belum punya gambar (belum termuat, gagal, atau memang tidak ada).
 * Digambar dari warna tema, jadi tampil benar di tema gelap maupun terang, tanpa foto dan tanpa
 * logo pihak ketiga. [seed] (judul atau id) menggeser gelombangnya agar tiap lagu tampak berbeda
 * tetapi tetap konsisten di setiap tampilan.
 *
 * Taruh sebagai lapisan paling bawah, lalu gambar asli di atasnya: bila gambar termuat ia menutupi
 * placeholder ini, bila tidak placeholder inilah yang terlihat.
 */
@Composable
fun PlaceholderArt(
    seed: String?,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val colors = MaterialTheme.colorScheme
    val base = colors.surfaceContainerHigh
    val glow = lerp(base, colors.primary, 0.22f)
    val line = colors.primary
    val h = abs((seed ?: "sonavia").hashCode())
    val phase = (h % 360) / 360f * (2f * PI.toFloat())
    val lift = 0.30f + ((h / 7) % 40) / 100f // tinggi pusat gelombang, 0.30..0.69

    Canvas(modifier) {
        drawRect(Brush.linearGradient(listOf(glow, base), start = Offset(0f, 0f), end = Offset(size.width, size.height)))
        val stroke = size.minDimension * 0.012f
        for (i in 0 until 5) {
            val path = Path()
            val amp = size.height * (0.045f + 0.012f * i)
            val y0 = size.height * (lift + 0.085f * i - 0.1f)
            val steps = 48
            for (s in 0..steps) {
                val x = size.width * s / steps
                val y = y0 + amp * sin(phase + i * 0.7f + (s.toFloat() / steps) * 2f * PI.toFloat() * (1.1f + 0.15f * i))
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, line.copy(alpha = 0.10f + 0.07f * i), style = Stroke(width = stroke, cap = StrokeCap.Round))
        }
        // satu titik terang di ujung jalur, seperti sumber suara
        val dotX = size.width * 0.78f
        val dotY = size.height * (lift - 0.1f) + size.height * 0.045f * sin(phase + 2.2f * PI.toFloat() * 0.78f)
        drawCircle(line.copy(alpha = 0.20f), radius = size.minDimension * 0.055f, center = Offset(dotX, dotY))
        drawCircle(line.copy(alpha = 0.85f), radius = size.minDimension * 0.016f, center = Offset(dotX, dotY))
    }
}
