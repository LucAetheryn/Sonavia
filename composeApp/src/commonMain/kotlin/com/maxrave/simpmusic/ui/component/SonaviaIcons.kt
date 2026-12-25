package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

/*
 * Set ikon Sonavia (docs/design/icons, 25 ikon). Dihasilkan dari SVG asli: grid 24x24, garis 1,75,
 * ujung dan sambungan bulat, tanpa isi. Garis utama mengikuti warna konten; aksen kecil memakai
 * warna aksen tema (Signal Orange) atau `accent` bila diberikan.
 */
class SonaviaIconLayer(
    val path: String,
    val accent: Boolean,
    val width: Float,
)

class SonaviaIconData(
    val layers: List<SonaviaIconLayer>,
)

@Composable
fun SonaviaIcon(
    icon: SonaviaIconData,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    accent: Color? = null,
) {
    val accentColor = accent ?: MaterialTheme.colorScheme.primary
    val paths = remember(icon) { icon.layers.map { PathParser().parsePathString(it.path).toPath() } }
    val semanticsModifier =
        if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    Canvas(modifier = modifier.size(size).then(semanticsModifier)) {
        scale(scale = this.size.width / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            icon.layers.forEachIndexed { i, layer ->
                drawPath(
                    path = paths[i],
                    color = if (layer.accent) accentColor else tint,
                    style = Stroke(width = layer.width, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

object SonaviaIcons {
    val Check: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("m5 12.5 5 5 7.5-9.5", accent = false, width = 1.75f),
            SonaviaIconLayer("M20.5 6h.01", accent = true, width = 3f),
            ),
        )

    val Chevron: SonaviaIconData =
        SonaviaIconData(
            listOf(
                SonaviaIconLayer("m6 9.5 6 6 6-6", accent = false, width = 1.75f),
            ),
        )

    val Close: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("m6.5 6.5 11 11", accent = false, width = 1.75f),
            SonaviaIconLayer("m17.5 6.5-11 11", accent = true, width = 1.75f),
            ),
        )

    val Download: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M12 4v11M7.5 11 12 15.5 16.5 11", accent = false, width = 1.75f),
            SonaviaIconLayer("M5 19.5h14", accent = true, width = 1.75f),
            ),
        )

    val Eq: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M6 4v5M6 14v6M12 4v9M12 18v2M18 4v3M18 12v8", accent = false, width = 1.75f),
            SonaviaIconLayer("M4.0 11.5a2.0 2.0 0 1 0 4.0 0a2.0 2.0 0 1 0 -4.0 0M10.0 15.5a2.0 2.0 0 1 0 4.0 0a2.0 2.0 0 1 0 -4.0 0M16.0 9.5a2.0 2.0 0 1 0 4.0 0a2.0 2.0 0 1 0 -4.0 0", accent = true, width = 1.75f),
            ),
        )

    val Heart: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M12 20s-7.5-4.6-7.5-10A4.2 4.2 0 0 1 12 7.6 4.2 4.2 0 0 1 19.5 10c0 5.4-7.5 10-7.5 10z", accent = false, width = 1.75f),
            SonaviaIconLayer("M7.6 10a2.4 2.4 0 0 1 1.8-2.3", accent = true, width = 1.75f),
            ),
        )

    val Home: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 11.5 12 4l8 7.5V19a1 1 0 0 1-1 1h-4.5v-5.5h-5V20H5a1 1 0 0 1-1-1z", accent = false, width = 1.75f),
            SonaviaIconLayer("M12 10.2h.01", accent = true, width = 3f),
            ),
        )

    // Tambahan Sonavia di luar 25 ikon awal (profil): kepala + bahu, aksen pada titik kepala.
    val Profile: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M8.0 8.5a4 4 0 1 0 8.0 0a4 4 0 1 0 -8.0 0M4.5 20a7.5 7 0 0 1 15 0", accent = false, width = 1.75f),
            SonaviaIconLayer("M12 8.5h.01", accent = true, width = 3f),
            ),
        )

    val Import: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1", accent = false, width = 1.75f),
            SonaviaIconLayer("M12 12h.01", accent = true, width = 3f),
            ),
        )

    val Library: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M5.0 4.0h2.0a1.0 1.0 0 0 1 1.0 1.0v14.0a1.0 1.0 0 0 1 -1.0 1.0h-2.0a1.0 1.0 0 0 1 -1.0 -1.0v-14.0a1.0 1.0 0 0 1 1.0 -1.0zM11.0 4.0h2.0a1.0 1.0 0 0 1 1.0 1.0v14.0a1.0 1.0 0 0 1 -1.0 1.0h-2.0a1.0 1.0 0 0 1 -1.0 -1.0v-14.0a1.0 1.0 0 0 1 1.0 -1.0z", accent = false, width = 1.75f),
            SonaviaIconLayer("m17 6.5 3.2 12.6", accent = true, width = 1.75f),
            ),
        )

    val Lyrics: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 12h16M4 17h9", accent = false, width = 1.75f),
            SonaviaIconLayer("M4 7h12", accent = true, width = 1.75f),
            ),
        )

    val More: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M5 12h.01M19 12h.01", accent = false, width = 3f),
            SonaviaIconLayer("M12 12h.01", accent = true, width = 3f),
            ),
        )

    val Next: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M5.5 5.5v13l9.5-6.5z", accent = false, width = 1.75f),
            SonaviaIconLayer("M18.5 5.5v13", accent = true, width = 1.75f),
            ),
        )

    val Note: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M9 17.5V6l10-2v11.5M4.0 17.5a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0M14.0 15.5a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0", accent = false, width = 1.75f),
            SonaviaIconLayer("m9 9.5 10-2", accent = true, width = 1.75f),
            ),
        )

    val Output: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 15v-3a8 8 0 0 1 16 0v3M5.5 14.0h1.0a1.5 1.5 0 0 1 1.5 1.5v3.0a1.5 1.5 0 0 1 -1.5 1.5h-1.0a1.5 1.5 0 0 1 -1.5 -1.5v-3.0a1.5 1.5 0 0 1 1.5 -1.5zM17.5 14.0h1.0a1.5 1.5 0 0 1 1.5 1.5v3.0a1.5 1.5 0 0 1 -1.5 1.5h-1.0a1.5 1.5 0 0 1 -1.5 -1.5v-3.0a1.5 1.5 0 0 1 1.5 -1.5z", accent = false, width = 1.75f),
            SonaviaIconLayer("M8.8 9.2a4.8 4.8 0 0 1 6.4 0", accent = true, width = 1.75f),
            ),
        )

    val Pause: SonaviaIconData =
        SonaviaIconData(
            listOf(
                SonaviaIconLayer("M7.2 5.0h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1 -1.2 1.2h-1.6a1.2 1.2 0 0 1 -1.2 -1.2v-11.6a1.2 1.2 0 0 1 1.2 -1.2zM15.2 5.0h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1 -1.2 1.2h-1.6a1.2 1.2 0 0 1 -1.2 -1.2v-11.6a1.2 1.2 0 0 1 1.2 -1.2z", accent = false, width = 1.75f),
            ),
        )

    val Play: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M8.5 5.5v13l10.5-6.5z", accent = false, width = 1.75f),
            SonaviaIconLayer("M4.5 9v6", accent = true, width = 1.75f),
            ),
        )

    val Prev: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M18.5 5.5v13L9 12z", accent = false, width = 1.75f),
            SonaviaIconLayer("M5.5 5.5v13", accent = true, width = 1.75f),
            ),
        )

    val Queue: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 7h11M4 12h11M4 17h6", accent = false, width = 1.75f),
            SonaviaIconLayer("M17.5 13.5v7l4.5-3.5z", accent = true, width = 1.75f),
            ),
        )

    val Repeat: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 11V9.5A2.5 2.5 0 0 1 6.5 7H19M20 13v1.5a2.5 2.5 0 0 1-2.5 2.5H5", accent = false, width = 1.75f),
            SonaviaIconLayer("m16.5 4.5 2.5 2.5-2.5 2.5M7.5 14.5 5 17l2.5 2.5", accent = true, width = 1.75f),
            ),
        )

    val Search: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M10.5 3.5a7 7 0 1 0 0 14a7 7 0 1 0 0-14M16 16l4.5 4.5", accent = false, width = 1.75f),
            SonaviaIconLayer("M8 9.8a2.8 2.8 0 0 1 2.2-2", accent = true, width = 1.75f),
            ),
        )

    val Palette: SonaviaIconData =
        SonaviaIconData(
            listOf(
                SonaviaIconLayer("M12 3a9 9 0 1 0 0 18h1.2a2.3 2.3 0 0 0 1.7-3.8 1.2 1.2 0 0 1 .9-2H18a3 3 0 0 0 3-3A9 9 0 0 0 12 3z", accent = false, width = 1.75f),
                SonaviaIconLayer("M7.5 10h.01M10 6.5h.01M15 6.5h.01M17 10h.01", accent = true, width = 3f),
            ),
        )

    val Settings: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4 7h8M18 7h2M4 17h2M12 17h8", accent = false, width = 1.75f),
            SonaviaIconLayer("M13.0 7.0a2.0 2.0 0 1 0 4.0 0a2.0 2.0 0 1 0 -4.0 0M7.0 17.0a2.0 2.0 0 1 0 4.0 0a2.0 2.0 0 1 0 -4.0 0", accent = true, width = 1.75f),
            ),
        )

    val Shuffle: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M3.5 7h3c4.5 0 5.5 10 10 10h3M3.5 17h3c1.4 0 2.5-.9 3.4-2.3M14 9.3C14.9 8 16 7 17.5 7h3", accent = false, width = 1.75f),
            SonaviaIconLayer("m17.5 14.5 3 2.5-3 2.5M17.5 4.5l3 2.5-3 2.5", accent = true, width = 1.75f),
            ),
        )

    val Speaker: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M5 9.5h3l4.5-3.5v12L8 14.5H5z", accent = false, width = 1.75f),
            SonaviaIconLayer("M16 9.5a4 4 0 0 1 0 5M18.5 7a7.5 7.5 0 0 1 0 10", accent = true, width = 1.75f),
            ),
        )

    val Timer: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M4.5 13.5a7.5 7.5 0 1 0 15.0 0a7.5 7.5 0 1 0 -15.0 0M12 9.5v4l2.5 1.5", accent = false, width = 1.75f),
            SonaviaIconLayer("M9.5 3h5", accent = true, width = 1.75f),
            ),
        )

    val Together: SonaviaIconData =
        SonaviaIconData(
            listOf(
            SonaviaIconLayer("M5.8 8.5a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0 -6.4 0M3.5 19c.6-3 2.8-4.7 5.5-4.7s4.9 1.7 5.5 4.7", accent = false, width = 1.75f),
            SonaviaIconLayer("M15.5 5.8a3 3 0 0 1 0 5.4M17.5 14.4c1.7.7 2.7 2.2 3 4.6", accent = true, width = 1.75f),
            ),
        )
}
