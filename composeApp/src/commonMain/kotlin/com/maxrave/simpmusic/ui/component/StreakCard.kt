package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.viewModel.FlameState
import com.maxrave.simpmusic.viewModel.StreakStatus

/** Flame colours climb with the streak; a grey flame means it is out. */
fun flamePalette(count: Int, state: FlameState): Pair<Color, Color> =
    if (state == FlameState.OFF) {
        Color(0xFF6E6A66) to Color(0xFF9A958F)
    } else {
        when {
            count >= 100 -> Color(0xFF29B6F6) to Color(0xFFE1F5FE)
            count >= 30 -> Color(0xFF8E4DFF) to Color(0xFFE2CCFF)
            count >= 14 -> Color(0xFFE6338A) to Color(0xFFFFC2DD)
            count >= 7 -> Color(0xFFE5391F) to Color(0xFFFFB199)
            count >= 3 -> Color(0xFFFF7A1A) to Color(0xFFFFD0A0)
            else -> Color(0xFFFFB020) to Color(0xFFFFEBB5)
        }
    }

private fun flamePath(w: Float, h: Float): Path =
    Path().apply {
        moveTo(w * 0.5f, 0f)
        cubicTo(w * 0.58f, h * 0.22f, w * 0.96f, h * 0.36f, w * 0.9f, h * 0.65f)
        cubicTo(w * 0.88f, h * 0.88f, w * 0.7f, h, w * 0.5f, h)
        cubicTo(w * 0.3f, h, w * 0.12f, h * 0.88f, w * 0.1f, h * 0.65f)
        cubicTo(w * 0.08f, h * 0.46f, w * 0.26f, h * 0.4f, w * 0.3f, h * 0.2f)
        cubicTo(w * 0.4f, h * 0.3f, w * 0.44f, h * 0.12f, w * 0.5f, 0f)
        close()
    }

@Composable
fun StreakFlame(
    count: Int,
    state: FlameState,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val (outer, inner) = flamePalette(count, state)
    val transition = rememberInfiniteTransition(label = "flame")
    val sway by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse",
    )
    val animated = state != FlameState.OFF
    Box(modifier.size(size), contentAlignment = Alignment.BottomCenter) {
        Canvas(
            Modifier
                .size(size * 0.82f, size)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    if (animated) {
                        scaleY = sway
                        scaleX = 2f - sway
                    }
                    alpha = if (state == FlameState.AT_RISK) pulse else 1f
                },
        ) {
            drawPath(flamePath(this.size.width, this.size.height), Brush.verticalGradient(listOf(outer.copy(alpha = 0.85f), outer)))
            scale(0.52f, 0.52f, pivot = Offset(this.size.width / 2f, this.size.height)) {
                drawPath(flamePath(this.size.width, this.size.height), Brush.verticalGradient(listOf(inner, inner.copy(alpha = 0.85f))))
            }
        }
    }
}

/** The streak as a TikTok style flame plus a line saying what to do next. */
@Composable
fun StreakCard(
    status: StreakStatus,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
    ink: Color = MaterialTheme.colorScheme.onSurface,
    muted: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val (outer, _) = flamePalette(status.count, status.state)
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StreakFlame(count = status.count, state = status.state, size = 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${status.count}",
                        color = if (status.state == FlameState.OFF) muted else outer,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "hari berturut-turut",
                        color = ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Text(streakMessage(status), color = muted, fontSize = 12.sp)
            }
        }
        if (status.restoreRun > 0) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (status.canRestoreNow) {
                        "Kemarin terlewat. Nyalakan kembali rangkaian ${status.restoreRun} harimu, berlaku hari ini saja."
                    } else {
                        "Rangkaian ${status.restoreRun} hari padam. Putar satu lagu hari ini, lalu nyalakan kembali sebelum tengah malam."
                    },
                    color = muted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(onClick = onRestore, enabled = status.canRestoreNow) {
                    Text("Nyalakan kembali")
                }
            }
        }
    }
}

private fun streakMessage(status: StreakStatus): String =
    when (status.state) {
        FlameState.LIT -> "Api menyala. Dengarkan lagi besok agar tetap menyala."
        FlameState.AT_RISK -> "Apimu hampir padam. Putar lagu hari ini untuk menjaganya."
        FlameState.OFF -> "Api padam. Putar lagu hari ini untuk mulai dari 1."
    }

