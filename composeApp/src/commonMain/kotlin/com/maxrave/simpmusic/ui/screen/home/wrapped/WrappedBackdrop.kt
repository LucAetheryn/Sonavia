package com.maxrave.simpmusic.ui.screen.home.wrapped

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.ui.screen.home.wrapped.cards.WrappedSonaviaMark
import com.maxrave.simpmusic.viewModel.WrappedCard
import kotlin.math.pow
import kotlin.random.Random

/** Warm-black Wrapped palette taken from the Figma Make cards (Sonavia Wrapped Cards). */
internal object WrappedPalette {
    val Ink = Color(0xFF14110E)
    val Panel = Color(0xFF1D1813)
    val Line = Color(0xFF413329)
    val Champagne = Color(0xFFD8B77A)
    val Amber = Color(0xFFE8A33D)
    val Rose = Color(0xFFE3A58F)
    val Ivory = Color(0xFFF4EBDD)
    val Dim = Color(0xFFDAC9B8)
}

internal fun wrappedColorScheme(accent: Color = WrappedPalette.Champagne): ColorScheme =
    darkColorScheme(
        primary = accent,
        onPrimary = WrappedPalette.Ink,
        primaryContainer = WrappedPalette.Panel,
        onPrimaryContainer = accent,
        secondary = WrappedPalette.Amber,
        onSecondary = WrappedPalette.Ink,
        tertiary = WrappedPalette.Rose,
        onTertiary = WrappedPalette.Ink,
        background = WrappedPalette.Ink,
        onBackground = WrappedPalette.Ivory,
        surface = WrappedPalette.Ink,
        onSurface = WrappedPalette.Ivory,
        surfaceVariant = WrappedPalette.Panel,
        onSurfaceVariant = WrappedPalette.Dim,
        surfaceContainer = WrappedPalette.Panel,
        surfaceContainerHigh = WrappedPalette.Panel,
        surfaceContainerHighest = WrappedPalette.Line,
        outline = WrappedPalette.Line,
        outlineVariant = WrappedPalette.Line,
    )

internal fun WrappedCard.accent(): Color =
    when (this) {
        WrappedCard.MINUTES, WrappedCard.BIGGEST_DAY -> WrappedPalette.Amber
        WrappedCard.FIRST_SONG, WrappedCard.TOP_ARTISTS, WrappedCard.TYPE -> WrappedPalette.Rose
        WrappedCard.TOP_TRACKS, WrappedCard.DECADES -> WrappedPalette.Ivory
        else -> WrappedPalette.Champagne
    }

/** Index into the aurora placement tables, same order as the 12 Figma frames. */
private fun WrappedCard.auroraIndex(): Int =
    when (this) {
        WrappedCard.OPENING -> 0
        WrappedCard.MINUTES -> 1
        WrappedCard.FIRST_SONG -> 2
        WrappedCard.TOP_TRACK -> 3
        WrappedCard.TOP_TRACKS -> 4
        WrappedCard.TOP_ALBUMS -> 5
        WrappedCard.TOP_ARTISTS -> 6
        WrappedCard.CLOCK -> 7
        WrappedCard.BIGGEST_DAY -> 8
        WrappedCard.DECADES -> 9
        WrappedCard.TYPE -> 10
        WrappedCard.SHARE -> 11
    }

private val TILT = floatArrayOf(-22f, -28f, 22f, -10f, 24f, -34f, 12f, -29f, 18f, -12f, 27f, -23f)
private val SHIFT_X = floatArrayOf(-70f, -140f, 145f, 80f, -105f, 75f, -160f, 5f, -70f, 145f, -125f, 80f)
private val SHIFT_Y = floatArrayOf(580f, 620f, 430f, 555f, 310f, 820f, 530f, 430f, 470f, 360f, 820f, 490f)

private val RIBBON_STOPS =
    listOf(
        0f to Color(0xFF3C2230),
        0.34f to Color(0xFFB66F54),
        0.6f to Color(0xFFD8B77A),
        1f to Color(0xFF634054),
    )

private fun ribbonColor(t: Float): Color {
    for (i in 0 until RIBBON_STOPS.size - 1) {
        val (a, ca) = RIBBON_STOPS[i]
        val (b, cb) = RIBBON_STOPS[i + 1]
        if (t <= b) return androidx.compose.ui.graphics.lerp(ca, cb, ((t - a) / (b - a)).coerceIn(0f, 1f))
    }
    return RIBBON_STOPS.last().second
}

private fun cubic(p0: Float, p1: Float, p2: Float, p3: Float, t: Float): Float {
    val u = 1 - t
    return u.pow(3) * p0 + 3 * u * u * t * p1 + 3 * u * t * t * p2 + t.pow(3) * p3
}

/**
 * The Figma "aurora": a soft glowing ribbon of gold, rust and plum on warm black, shaded down into
 * the ground, with film grain. Drawn with radial-gradient blobs along the ribbon curve instead of a
 * blur filter, so it looks the same on every Android version. Drifts slowly.
 */
@Composable
internal fun WrappedAurora(
    card: WrappedCard,
    modifier: Modifier = Modifier,
) {
    val index = card.auroraIndex()
    val grain = remember { Random(7).let { r -> List(2600) { Offset(r.nextFloat(), r.nextFloat()) } } }
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Canvas(modifier.fillMaxSize()) {
        val s = size.width / 1080f
        drawRect(WrappedPalette.Ink)
        scale(s, s, Offset.Zero) {
            translate(SHIFT_X[index] + drift * 22f, SHIFT_Y[index] + drift * 14f) {
                rotate(TILT[index], Offset(540f, 0f)) {
                    drawGlow(Offset(645f, -40f), 650f, 265f, Color(0xFF5A3742), 0.58f)
                    drawRibbon()
                }
            }
        }
        drawRect(
            Brush.verticalGradient(
                0.51f to Color.Transparent,
                1f to WrappedPalette.Ink,
            ),
        )
        drawGrain(grain)
    }
}

private fun DrawScope.drawGlow(
    center: Offset,
    rx: Float,
    ry: Float,
    color: Color,
    alpha: Float,
) {
    scale(1f, ry / rx, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.5f), Color.Transparent), center = center, radius = rx),
            radius = rx,
            center = center,
        )
    }
}

private fun DrawScope.drawRibbon() {
    // Two cubic segments of the Figma path: M-260 170 C 90 340 180 -270 490 -141 S 818 180 1320 -125
    val segs =
        listOf(
            floatArrayOf(-260f, 170f, 90f, 340f, 180f, -270f, 490f, -141f),
            floatArrayOf(490f, -141f, 800f, -12f, 818f, 180f, 1320f, -125f),
        )
    val steps = 22
    segs.forEachIndexed { si, g ->
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = cubic(g[0], g[2], g[4], g[6], t)
            val y = cubic(g[1], g[3], g[5], g[7], t)
            val c = ribbonColor((si * steps + i) / (2f * steps))
            val c0 = Offset(x, y)
            drawCircle(
                brush = Brush.radialGradient(listOf(c.copy(alpha = 0.30f), c.copy(alpha = 0.12f), Color.Transparent), center = c0, radius = 190f),
                radius = 190f,
                center = c0,
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(c.copy(alpha = 0.34f), Color.Transparent), center = c0, radius = 70f),
                radius = 70f,
                center = c0,
            )
        }
    }
}

private fun DrawScope.drawGrain(points: List<Offset>) {
    val w = size.width
    val h = size.height
    val light = points.take(1300).map { Offset(it.x * w, it.y * h) }
    val dark = points.drop(1300).map { Offset(it.x * w, it.y * h) }
    drawPoints(light, androidx.compose.ui.graphics.PointMode.Points, WrappedPalette.Ivory.copy(alpha = 0.07f), strokeWidth = 1.6f)
    drawPoints(dark, androidx.compose.ui.graphics.PointMode.Points, Color.Black.copy(alpha = 0.18f), strokeWidth = 1.6f)
}

/** Logo and tagline along the foot of every card, as in the Figma frames. */
@Composable
internal fun WrappedBrandFooter(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp)) { WrappedSonaviaMark(Modifier.fillMaxSize()) }
        Text("Sonavia", color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 8.dp))
        Box(Modifier.weight(1f))
        Text("Jalur suara milikmu sendiri", color = accent.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}
