package com.maxrave.simpmusic.ui.screen.home.wrapped.cards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.sonavia_logo_transparent

/**
 * Motion for the Wrapped cards: things arrive, they are not simply there.
 *
 * Each card creates its reveals when it enters composition, and the pager composes a card as it is
 * swiped to, so every card plays its entrance on arrival. Nothing here loops except the slow drift
 * on artwork and the logo's float.
 */
@Composable
internal fun rememberWrappedReveal(
    delayMillis: Int = 0,
    durationMillis: Int = 700,
): Animatable<Float, AnimationVector1D> {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        reveal.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
    }
    return reveal
}

/** Fade in while rising (or sliding in from the right) and settling from a slightly smaller size. */
internal fun Modifier.wrappedReveal(
    reveal: Animatable<Float, AnimationVector1D>,
    rise: Dp = 26.dp,
    fromScale: Float = 0.94f,
    slideX: Dp = 0.dp,
): Modifier =
    graphicsLayer {
        val p = reveal.value
        alpha = p
        translationY = (1f - p) * rise.toPx()
        translationX = (1f - p) * slideX.toPx()
        val s = fromScale + (1f - fromScale) * p
        scaleX = s
        scaleY = s
    }

/** A slow push-in on artwork (Ken Burns). The parent must clip to its bounds. */
@Composable
internal fun Modifier.wrappedDrift(): Modifier {
    val transition = rememberInfiniteTransition(label = "wrapped-drift")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Counts up to [target] once, easing out, so a large figure is earned rather than printed. */
@Composable
internal fun rememberCountUp(
    target: Long,
    delayMillis: Int = 250,
    durationMillis: Int = 1700,
): Long {
    var shown by remember { mutableLongStateOf(0L) }
    LaunchedEffect(target) {
        delay(delayMillis.toLong())
        val progress = Animatable(0f)
        progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing)) {
            shown = (target * value).toLong()
        }
        shown = target
    }
    return shown
}

/** The Sonavia mark, floating gently. Transparent logo; sits over any card ground. */
@Composable
internal fun WrappedSonaviaMark(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "wrapped-mark")
    val lift by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(3_200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lift",
    )
    val reveal = rememberWrappedReveal(delayMillis = 700, durationMillis = 900)
    Image(
        painter = painterResource(Res.drawable.sonavia_logo_transparent),
        contentDescription = null,
        modifier =
            modifier
                .wrappedReveal(reveal, rise = 0.dp, fromScale = 0.6f)
                .graphicsLayer { translationY = lift.dp.toPx() },
    )
}
