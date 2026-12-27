package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.data.account.SonaviaProfileRules
import kotlin.math.PI
import kotlin.math.sin

/** Avatar generatif deterministik; seluruh warna berasal dari skema tema aktif. */
@Composable
fun SonaviaGeneratedAvatar(
    username: String,
    displayName: String,
    style: Int,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
) {
    val colors = MaterialTheme.colorScheme
    val seed = SonaviaProfileRules.avatarSeed(username, style.coerceIn(0, 5))
    val phase = ((seed and 0x7fffffff) % 360) / 360f * (2f * PI.toFloat())
    val words = displayName.trim().split(Regex("\\s+")).filter(String::isNotBlank)
    val initials = when {
        words.size >= 2 -> words.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
        words.size == 1 -> words.first().take(2).uppercase()
        else -> username.take(2).uppercase()
    }
    Box(
        modifier = modifier.size(size).clip(CircleShape)
            .border(if (style in 0..5) 1.5.dp else 1.dp, colors.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val angle = (style % 6) * (PI.toFloat() / 3f)
            val direction = Offset(kotlin.math.cos(angle) * this.size.width, kotlin.math.sin(angle) * this.size.height)
            drawRect(
                Brush.linearGradient(
                    colors = listOf(colors.primary, colors.surfaceContainerHigh, colors.surfaceContainerLowest),
                    start = Offset.Zero,
                    end = direction,
                ),
            )
            val stroke = this.size.minDimension * .012f
            repeat(5) { index ->
                val path = Path()
                val amplitude = this.size.height * (.035f + index * .009f)
                val baseline = this.size.height * (.69f + index * .035f)
                for (step in 0..48) {
                    val x = this.size.width * step / 48f
                    val y = baseline + amplitude * sin(phase + index * .62f + step / 48f * 2f * PI.toFloat())
                    if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, colors.onPrimary.copy(alpha = .20f + index * .045f), style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Text(
            initials,
            color = colors.onPrimary,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * .27f).sp,
        )
    }
}
