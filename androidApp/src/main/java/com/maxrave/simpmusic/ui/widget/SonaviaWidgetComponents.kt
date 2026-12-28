package com.maxrave.simpmusic.ui.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.background
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

/**
 * Reusable building blocks for Sonavia's Android Glance widgets.
 *
 * The outer 1dp border layer is deliberately separate from the surface layer: this keeps
 * the 24dp silhouette and border visible on both Graphite and Porcelain without changing
 * the application's champagne-gold palette.
 */
@Composable
fun SonaviaWidgetCard(
    palette: SonaviaWidgetPalette,
    modifier: GlanceModifier = GlanceModifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorProvider(palette.border))
            .cornerRadius(24.dp)
            .padding(1.dp),
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(palette.surface))
                .cornerRadius(23.dp)
                .padding(14.dp),
        ) {
            content()
        }
    }
}

@Composable
fun SonaviaWidgetHeader(
    title: String,
    icon: Int,
    palette: SonaviaWidgetPalette,
    trailing: String? = null,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
            modifier = GlanceModifier.size(14.dp),
        )
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = title,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(palette.primaryText),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        if (trailing != null) {
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = trailing,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(palette.secondaryText),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

/** 36dp orange play/pause disc; its 48dp parent is the actual touch target. */
@Composable
fun SonaviaWidgetPlayPause(
    isPlaying: Boolean,
    palette: SonaviaWidgetPalette,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = GlanceModifier
            .size(48.dp)
            .clickable(onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = GlanceModifier
                .size(36.dp)
                .background(ColorProvider(palette.accent))
                .cornerRadius(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(
                    if (isPlaying) com.maxrave.simpmusic.R.drawable.rounded_pause_24
                    else com.maxrave.simpmusic.R.drawable.rounded_play_arrow_24,
                ),
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(ColorProvider(palette.canvas)),
                modifier = GlanceModifier.size(20.dp),
            )
        }
    }
}

/** 34dp elevated output disc inside a 48dp accessible touch target. */
@Composable
fun SonaviaWidgetOutputButton(
    palette: SonaviaWidgetPalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = GlanceModifier
            .size(48.dp)
            .clickable(onClick)
            .padding(7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = GlanceModifier
                .size(34.dp)
                .background(ColorProvider(palette.elevated))
                .cornerRadius(17.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(com.maxrave.simpmusic.R.drawable.rounded_graphic_eq_24),
                contentDescription = "Pilih keluaran audio",
                colorFilter = ColorFilter.tint(ColorProvider(palette.primaryText)),
                modifier = GlanceModifier.size(16.dp),
            )
        }
    }
}

/** Read-only playback progress with elapsed and duration labels underneath. */
@Composable
fun SonaviaWidgetProgress(
    progress: Float,
    progressWidth: Dp,
    elapsed: String,
    duration: String,
    palette: SonaviaWidgetPalette,
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(3.dp)
                .background(ColorProvider(palette.border))
                .cornerRadius(2.dp),
        ) {
            val fraction = progress.coerceIn(0f, 1f)
            if (fraction > 0f) {
                Box(
                    modifier = GlanceModifier
                        .width(progressWidth * fraction)
                        .height(3.dp)
                        .background(ColorProvider(palette.accent))
                        .cornerRadius(2.dp),
                ) {}
            }
        }
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(top = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = elapsed,
                style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 10.sp),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = duration,
                style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 10.sp),
            )
        }
    }
}
