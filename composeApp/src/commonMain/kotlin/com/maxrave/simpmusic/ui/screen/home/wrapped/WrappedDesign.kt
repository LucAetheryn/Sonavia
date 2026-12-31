package com.maxrave.simpmusic.ui.screen.home.wrapped

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.maxrave.domain.utils.connectArtists
import com.maxrave.simpmusic.ui.screen.home.wrapped.cards.WrappedArtwork
import com.maxrave.simpmusic.ui.screen.home.wrapped.cards.rememberCountUp
import com.maxrave.simpmusic.ui.screen.home.wrapped.cards.rememberWrappedReveal
import com.maxrave.simpmusic.viewModel.WrappedArchetype
import com.maxrave.simpmusic.viewModel.WrappedCard
import com.maxrave.simpmusic.viewModel.WrappedYear
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.wrapped_archetype_deep_diver
import simpmusic.composeapp.generated.resources.wrapped_archetype_deep_diver_desc
import simpmusic.composeapp.generated.resources.wrapped_archetype_devotee
import simpmusic.composeapp.generated.resources.wrapped_archetype_devotee_desc
import simpmusic.composeapp.generated.resources.wrapped_archetype_explorer
import simpmusic.composeapp.generated.resources.wrapped_archetype_explorer_desc
import simpmusic.composeapp.generated.resources.wrapped_archetype_omnivore
import simpmusic.composeapp.generated.resources.wrapped_archetype_omnivore_desc
import simpmusic.composeapp.generated.resources.wrapped_archetype_regular
import simpmusic.composeapp.generated.resources.wrapped_archetype_regular_desc
import org.jetbrains.compose.resources.StringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The Wrapped cards, drawn on the Figma frames' own 1080 x 1920 grid.
 *
 * Every coordinate below is copied from the Figma Make export ("Sonavia Wrapped Cards"), so a card
 * here lands where its frame does. The grid is scaled to fit the slot, and text positions are
 * baselines, like the SVG the design came from.
 */
@Immutable
internal class DS(
    /** dp per design unit. */
    val u: Float,
    val accent: Color,
    val density: Density,
) {
    fun px(v: Float): Float = v * u * density.density
}

private val Paper = WrappedPalette.Ivory
private val Muted = WrappedPalette.Dim
private val InkColor = WrappedPalette.Ink

/** Swap for the Syne font once it is added as a resource; until then the heaviest system weight. */
private val DisplayFamily: FontFamily? = null

private const val MARK_PATH = "M2 15h4l3-7 4 14 4-20 4 16 4-8 3 5h4"

@Composable
internal fun DesignCanvas(
    number: Int,
    accent: Color,
    content: @Composable DS.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val u = min(maxWidth.value / 1080f, maxHeight.value / 1920f)
        val density = LocalDensity.current
        val ds = remember(u, accent, density) { DS(u, accent, density) }
        Box(Modifier.size((1080 * u).dp, (1920 * u).dp)) {
            ds.Eyebrow(number)
            ds.content()
            ds.Footer()
        }
    }
}

@Composable
internal fun DS.Txt(
    text: String,
    x: Float,
    y: Float,
    size: Float,
    color: Color = Paper,
    weight: FontWeight = FontWeight.Medium,
    align: TextAlign = TextAlign.Center,
    spacing: Float = 0f,
    display: Boolean = false,
    fit: Float = 980f,
    glow: Boolean = false,
    wrapWidth: Float? = null,
    reveal: Animatable<Float, AnimationVector1D>? = null,
) {
    val style =
        TextStyle(
            color = color,
            fontSize = with(density) { px(size).toSp() },
            fontWeight = weight,
            letterSpacing = with(density) { px(spacing).toSp() },
            fontFamily = if (display) DisplayFamily else null,
            textAlign = if (wrapWidth != null) TextAlign.Center else TextAlign.Start,
            lineHeight = with(density) { px(size * 1.22f).toSp() },
            shadow = if (glow) Shadow(color.copy(alpha = 0.75f), Offset.Zero, px(46f)) else null,
        )
    Text(
        text = text,
        style = style,
        softWrap = wrapWidth != null,
        maxLines = if (wrapWidth != null) 6 else 1,
        overflow = TextOverflow.Clip,
        modifier =
            Modifier.fillMaxSize().layout { measurable, c ->
                val maxW = if (wrapWidth != null) px(wrapWidth).roundToInt() else Constraints.Infinity
                val p = measurable.measure(Constraints(maxWidth = maxW))
                val base = p[FirstBaseline].coerceAtLeast(0)
                val s = if (wrapWidth == null && fit > 0f && p.width > px(fit)) px(fit) / p.width else 1f
                val sw = p.width * s
                val anchor = px(x)
                val left =
                    when (align) {
                        TextAlign.Start -> anchor
                        TextAlign.End -> anchor - sw
                        else -> anchor - sw / 2f
                    }
                val top = px(y) - base * s
                layout(c.maxWidth, c.maxHeight) {
                    p.placeWithLayer(left.roundToInt(), top.roundToInt()) {
                        scaleX = s
                        scaleY = s
                        transformOrigin = TransformOrigin(0f, 0f)
                        val r = reveal?.value ?: 1f
                        alpha = r
                        translationY = (1f - r) * px(30f)
                    }
                }
            },
    )
}

@Composable
internal fun DS.Headline(
    lines: List<String>,
    y: Float,
    size: Float,
    color: Color = accent,
    reveal: Animatable<Float, AnimationVector1D>? = null,
) {
    lines.forEachIndexed { i, line ->
        Txt(
            line,
            x = 540f,
            y = y + i * size * 0.95f,
            size = size,
            color = color,
            weight = FontWeight.Black,
            spacing = -size * 0.043f,
            display = true,
            fit = 960f,
            reveal = reveal,
        )
    }
}

@Composable
internal fun DS.GlowNumber(
    value: String,
    y: Float,
    size: Float,
    reveal: Animatable<Float, AnimationVector1D>? = null,
) {
    Txt(
        value,
        x = 540f,
        y = y,
        size = size,
        color = accent,
        weight = FontWeight.Black,
        spacing = -size * 0.062f,
        display = true,
        fit = 960f,
        glow = true,
        reveal = reveal,
    )
}

@Composable
private fun DS.Eyebrow(number: Int) {
    Txt(
        "SONAVIA / ${number.toString().padStart(2, '0')}",
        x = 540f,
        y = 240f,
        size = 34f,
        color = accent,
        weight = FontWeight.ExtraBold,
        spacing = 8f,
    )
}

@Composable
private fun DS.Footer() {
    val mark = remember { PathParser().parsePathString(MARK_PATH).toPath() }
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        scale(k, k, Offset.Zero) {
            drawLine(accent.copy(alpha = 0.32f), Offset(84f, 1635f), Offset(996f, 1635f), strokeWidth = 2f)
            translate(84f, 1672f) {
                scale(1.55f, 1.55f, Offset.Zero) {
                    drawPath(mark, accent, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
    Txt("Sonavia", 148f, 1700f, 33f, accent, FontWeight.ExtraBold, align = TextAlign.Start)
    Txt("Jalur suara milikmu sendiri", 996f, 1700f, 32f, accent, align = TextAlign.End)
}

@Composable
internal fun DS.Art(
    url: String?,
    x: Float,
    y: Float,
    size: Float,
    round: Float = 15f,
    tilt: Float = 0f,
    reveal: Animatable<Float, AnimationVector1D>? = null,
) {
    val shape = RoundedCornerShape((round * u).dp)
    Box(
        Modifier
            .offset((x * u).dp, (y * u).dp)
            .size((size * u).dp)
            .graphicsLayer {
                rotationZ = tilt
                val r = reveal?.value ?: 1f
                alpha = r
                scaleX = 0.92f + 0.08f * r
                scaleY = 0.92f + 0.08f * r
            }.clip(shape)
            .background(Color(0xFF50362A))
            .border((2f * u).dp.coerceAtLeast(1.dp), Paper.copy(alpha = 0.25f), shape),
    ) {
        if (url != null) WrappedArtwork(url, Modifier.fillMaxSize())
    }
}

@Composable
private fun DS.Rule(
    y: Float,
    alpha: Float = 0.26f,
    x1: Float = 112f,
    x2: Float = 968f,
) {
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        drawLine(accent.copy(alpha = alpha), Offset(x1 * k, y * k), Offset(x2 * k, y * k), strokeWidth = max(1f, 2f * k))
    }
}

@Composable
private fun DS.ListRow(
    y: Float,
    index: Int,
    title: String,
    detail: String,
    artUrl: String?,
    showArt: Boolean,
    reveal: Animatable<Float, AnimationVector1D>? = null,
) {
    Rule(y + 70f)
    Txt((index + 1).toString().padStart(2, '0'), 116f, y + 9f, 43f, accent, FontWeight.ExtraBold, align = TextAlign.Start, reveal = reveal)
    if (showArt) Art(artUrl, 213f, y - 54f, 94f, reveal = reveal)
    val tx = if (showArt) 341f else 215f
    Txt(title, tx, y - 6f, 48f, Paper, FontWeight.ExtraBold, align = TextAlign.Start, fit = if (showArt) 600f else 740f, reveal = reveal)
    Txt(detail, tx, y + 41f, 34f, Muted, align = TextAlign.Start, fit = if (showArt) 600f else 740f, reveal = reveal)
}

@Composable
private fun DS.Bars(
    rows: List<Triple<String, Float, String>>,
    y: Float,
    step: Float,
    reveal: Animatable<Float, AnimationVector1D>,
) {
    val top = rows.maxOfOrNull { it.second }?.coerceAtLeast(0.0001f) ?: 1f
    rows.forEachIndexed { i, (name, value, label) ->
        val yy = y + i * step
        val winner = value >= top
        Txt(name, 110f, yy, 43f, if (winner) accent else Paper, FontWeight.ExtraBold, align = TextAlign.Start, reveal = reveal)
        Txt(label, 970f, yy, 38f, if (winner) accent else Muted, align = TextAlign.End, reveal = reveal)
        Canvas(Modifier.fillMaxSize()) {
            val k = px(1f)
            val r = 13f * k
            drawRoundRect(accent.copy(alpha = 0.16f), Offset(110f * k, (yy + 30f) * k), Size(860f * k, 26f * k), androidx.compose.ui.geometry.CornerRadius(r))
            drawRoundRect(
                accent.copy(alpha = if (winner) 1f else 0.48f),
                Offset(110f * k, (yy + 30f) * k),
                Size(860f * k * (value / top) * reveal.value, 26f * k),
                androidx.compose.ui.geometry.CornerRadius(r),
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Data helpers
// ---------------------------------------------------------------------------------------------

private fun List<String>?.joinedArtists(): String = this?.connectArtists()?.takeIf { it.isNotBlank() } ?: ""

private val MONTHS =
    listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")

private fun WrappedYear.coverUrls(): List<String> {
    val all =
        topTracks.mapNotNull { it.song.thumbnails } +
            topAlbums.mapNotNull { it.album.thumbnails } +
            topArtists.mapNotNull { it.artist.thumbnails }
    return all.filter { it.isNotBlank() }.distinct()
}

private fun titleCase(s: String): String =
    s.lowercase().split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

private fun archetypeName(a: WrappedArchetype): StringResource =
    when (a) {
        WrappedArchetype.THE_REGULAR -> Res.string.wrapped_archetype_regular
        WrappedArchetype.THE_EXPLORER -> Res.string.wrapped_archetype_explorer
        WrappedArchetype.THE_OMNIVORE -> Res.string.wrapped_archetype_omnivore
        WrappedArchetype.THE_DEVOTEE -> Res.string.wrapped_archetype_devotee
        WrappedArchetype.THE_DEEP_DIVER -> Res.string.wrapped_archetype_deep_diver
    }

private fun archetypeDesc(a: WrappedArchetype): StringResource =
    when (a) {
        WrappedArchetype.THE_REGULAR -> Res.string.wrapped_archetype_regular_desc
        WrappedArchetype.THE_EXPLORER -> Res.string.wrapped_archetype_explorer_desc
        WrappedArchetype.THE_OMNIVORE -> Res.string.wrapped_archetype_omnivore_desc
        WrappedArchetype.THE_DEVOTEE -> Res.string.wrapped_archetype_devotee_desc
        WrappedArchetype.THE_DEEP_DIVER -> Res.string.wrapped_archetype_deep_diver_desc
    }

@Composable
private fun archetypeFigure(w: WrappedYear): String {
    val s = w.stats
    val activeShare = s.activeDays.toFloat() / w.daysInYear.coerceAtLeast(1)
    return when (w.archetype) {
        WrappedArchetype.THE_REGULAR -> formatPercent(activeShare)
        WrappedArchetype.THE_EXPLORER -> formatPercent(s.fingerprint.discovery)
        WrappedArchetype.THE_OMNIVORE -> formatCount(s.distinctArtists)
        WrappedArchetype.THE_DEVOTEE -> formatPercent(s.fingerprint.concentration)
        WrappedArchetype.THE_DEEP_DIVER -> formatPercent(s.fingerprint.replay)
    }
}

private fun twoLines(name: String): List<String> {
    val words = name.split(" ")
    if (words.size < 2) return listOf(name)
    val cut = (words.size + 1) / 2
    return listOf(words.take(cut).joinToString(" "), words.drop(cut).joinToString(" "))
}

// ---------------------------------------------------------------------------------------------
// The cards
// ---------------------------------------------------------------------------------------------

@Composable
internal fun WrappedDesignCard(
    card: WrappedCard,
    wrapped: WrappedYear,
    number: Int,
) {
    val accent = card.accent()
    DesignCanvas(number, accent) {
        when (card) {
            WrappedCard.OPENING -> OpeningDesign(wrapped)
            WrappedCard.MINUTES -> MinutesDesign(wrapped)
            WrappedCard.FIRST_SONG -> FirstSongDesign(wrapped)
            WrappedCard.TOP_TRACK -> TopTrackDesign(wrapped)
            WrappedCard.TOP_TRACKS -> TopTracksDesign(wrapped)
            WrappedCard.TOP_ALBUMS -> TopAlbumsDesign(wrapped)
            WrappedCard.TOP_ARTISTS -> TopArtistsDesign(wrapped)
            WrappedCard.CLOCK -> ClockDesign(wrapped)
            WrappedCard.BIGGEST_DAY -> BiggestDayDesign(wrapped)
            WrappedCard.DECADES -> DecadesDesign(wrapped)
            WrappedCard.TYPE -> TypeDesign(wrapped)
            WrappedCard.SHARE -> SummaryDesign(wrapped)
        }
    }
}

@Composable
private fun DS.OpeningDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val year = rememberWrappedReveal(300)
    val lead = rememberWrappedReveal(800)
    Headline(listOf("Wrapped"), 440f, 145f, reveal = head)
    GlowNumber(w.year.toString(), 680f, 259f, reveal = year)
    Txt("Perjalanan musikmu sejak awal Sonavia", 540f, 790f, 41f, Paper, reveal = lead)
    val urls = w.coverUrls()
    val tilts = listOf(-10f, 4f, 11f, -7f, -3f, 9f, -13f, 3f, 8f)
    for (tile in 0 until 9) {
        val rev = rememberWrappedReveal(900 + tile * 90)
        val x = 201f + (tile % 3) * 231f
        val y = 909f + (tile / 3) * 202f
        Art(urls.getOrNull(tile % max(urls.size, 1)), x, y, 212f, tilt = tilts[tile], reveal = rev)
    }
}

@Composable
private fun DS.MinutesDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val cap = rememberWrappedReveal(900)
    Headline(listOf("Menit yang kamu", "dengarkan"), 514f, 96f, reveal = head)
    val minutes = rememberCountUp(wholeMinutes(w.stats.listenedSeconds), delayMillis = 400, durationMillis = 1500)
    GlowNumber(formatCount(minutes), 1125f, 253f)
    Txt("menit sejak kamu mulai", 540f, 1290f, 51f, Paper, reveal = cap)
    Txt("memakai Sonavia", 540f, 1357f, 51f, Paper, reveal = cap)
}

@Composable
private fun DS.FirstSongDesign(w: WrappedYear) {
    val first = w.firstSong ?: return
    val head = rememberWrappedReveal(100)
    val art = rememberWrappedReveal(350)
    val text = rememberWrappedReveal(800)
    Headline(listOf("Lagu pertamaku", "di Sonavia"), 402f, 97f, reveal = head)
    Art(first.song.thumbnails, 236f, 585f, 608f, reveal = art)
    Headline(listOf(first.song.title), 1327f, 100f, reveal = text)
    Txt(first.song.artistName.joinedArtists(), 540f, 1410f, 52f, Paper, reveal = text)
    val t = first.at
    val stamp = "${t.date.day} ${MONTHS[t.date.month.ordinal]}, ${t.hour.toString().padStart(2, '0')}.${t.minute.toString().padStart(2, '0')}"
    Txt(stamp, 540f, 1513f, 37f, Muted, reveal = text)
}

@Composable
private fun DS.TopTrackDesign(w: WrappedYear) {
    val top = w.topTracks.firstOrNull() ?: return
    val head = rememberWrappedReveal(100)
    val art = rememberWrappedReveal(350)
    val text = rememberWrappedReveal(800)
    Headline(listOf("Lagu teratasku"), 418f, 101f, reveal = head)
    Art(top.song.thumbnails, 252f, 513f, 576f, reveal = art)
    Headline(listOf(top.song.title), 1212f, 101f, reveal = text)
    Txt(top.song.artistName.joinedArtists(), 540f, 1283f, 48f, Paper, reveal = text)
    Txt("Total putar", 540f, 1390f, 37f, Muted, reveal = text)
    GlowNumber(formatCount(rememberCountUp(top.playCount.toLong(), delayMillis = 900)), 1546f, 147f)
}

@Composable
private fun DS.TopTracksDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    Headline(listOf("5 lagu", "teratasku"), 435f, 129f, reveal = head)
    w.topTracks.take(5).forEachIndexed { n, t ->
        val rev = rememberWrappedReveal(500 + n * 130)
        ListRow(737f + 177f * n, n, t.song.title, t.song.artistName.joinedArtists(), t.song.thumbnails, true, rev)
    }
}

@Composable
private fun DS.TopAlbumsDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    Headline(listOf("Album", "teratasku"), 383f, 111f, reveal = head)
    val albums = w.topAlbums.take(5)
    val xs = floatArrayOf(378f, 168f, 565f, 85f, 748f)
    val ys = floatArrayOf(590f, 622f, 634f, 576f, 581f)
    val tilts = floatArrayOf(4f, -13f, 15f, -23f, 21f)
    // Drawn back to front, the first album last and largest.
    listOf(4, 2, 3, 1, 0).forEachIndexed { order, n ->
        val album = albums.getOrNull(n) ?: return@forEachIndexed
        val rev = rememberWrappedReveal(300 + order * 120)
        Art(album.album.thumbnails, xs[n], ys[n], if (order == 4) 323f else 248f, tilt = tilts[n], reveal = rev)
    }
    albums.forEachIndexed { n, a ->
        val rev = rememberWrappedReveal(900 + n * 110)
        ListRow(990f + 128f * n, n, a.album.title, a.album.artistName.joinedArtists(), null, false, rev)
    }
}

@Composable
private fun DS.TopArtistsDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    Headline(listOf("Artis teratasku"), 425f, 98f, reveal = head)
    val artists = w.topArtists.take(5)
    listOf(0, 4, 1, 3, 2).forEach { n ->
        val a = artists.getOrNull(n) ?: return@forEach
        val rev = rememberWrappedReveal(300 + abs(2 - n) * 140)
        Collectible(n, a.artist.name, a.artist.thumbnails, (a.listenedSeconds / 60).toInt(), 92f + n * 175f, 560f + abs(2 - n) * 42f, rev)
    }
    artists.forEachIndexed { n, a ->
        val rev = rememberWrappedReveal(900 + n * 110)
        ListRow(1005f + n * 123f, n, a.artist.name, "${formatCount(a.listenedSeconds / 60)} menit didengarkan", null, false, rev)
    }
}

@Composable
private fun DS.Collectible(
    n: Int,
    name: String,
    url: String?,
    minutes: Int,
    x: Float,
    y: Float,
    reveal: Animatable<Float, AnimationVector1D>,
) {
    val sparkle = remember { PathParser().parsePathString("M156 35q0 16 15 16-15 0-15 16 0-16-15-16 15 0 15-16Z").toPath() }
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        scale(k, k, Offset.Zero) {
            translate(x, y) {
                rotate((n - 2) * 6f, Offset(99f, 170f)) {
                    val a = reveal.value
                    drawRoundRect(
                        Brush.linearGradient(
                            0f to Color(0xFFAC7667),
                            0.28f to Color(0xFFF6D9B2),
                            0.36f to Color(0xFFDDA990),
                            0.68f to Color(0xFFE4BC93),
                            1f to Color(0xFF986A67),
                            start = Offset.Zero,
                            end = Offset(198f, 340f),
                        ),
                        Offset(3f, 3f),
                        Size(192f, 334f),
                        androidx.compose.ui.geometry.CornerRadius(26f),
                        alpha = a,
                    )
                    drawRoundRect(accent.copy(alpha = a), Offset(3f, 3f), Size(192f, 334f), androidx.compose.ui.geometry.CornerRadius(26f), style = Stroke(3f))
                    drawRoundRect(Color(0xFF533428).copy(alpha = 0.48f * a), Offset(14f, 14f), Size(170f, 312f), androidx.compose.ui.geometry.CornerRadius(19f), style = Stroke(2f))
                    drawPath(sparkle, Paper.copy(alpha = a))
                }
            }
        }
    }
    // Portrait, name and minutes sit on the card but are drawn as upright layers over its tilt.
    val cx = x + 99f
    Art(url, x + 37f, y + 80f, 124f, round = 62f, tilt = (n - 2) * 6f, reveal = reveal)
    Txt(name, cx, y + 242f, 25f, InkColor, FontWeight.ExtraBold, fit = 160f, reveal = reveal)
    Txt(formatCount(minutes), cx, y + 280f, 28f, InkColor, FontWeight.ExtraBold, reveal = reveal)
    Txt("menit didengarkan", cx, y + 307f, 18f, InkColor, fit = 160f, reveal = reveal)
}

@Composable
private fun DS.ClockDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val ring = rememberWrappedReveal(300, 1200)
    val cap = rememberWrappedReveal(1100)
    Headline(listOf("Kapan kamu", "paling sering", "mendengarkan"), 348f, 89f, reveal = head)
    val hours = w.clock.playsByHour
    val peak = (hours.maxOrNull() ?: 1).coerceAtLeast(1)
    val peakHour = w.clock.peakHour
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        scale(k, k, Offset.Zero) {
            translate(540f, 940f) {
                for (r in listOf(105f, 185f, 265f, 330f)) {
                    drawCircle(accent.copy(alpha = 0.24f * ring.value), r, Offset.Zero, style = Stroke(2f))
                }
                for (i in 0 until 24) {
                    val v = (hours.getOrNull(i) ?: 0) * 100f / peak
                    val isPeak = i == peakHour
                    rotate(i * 15f, Offset.Zero) {
                        drawLine(
                            accent.copy(alpha = (if (isPeak) 1f else 0.41f + v / 230f) * ring.value),
                            Offset(0f, -114f),
                            Offset(0f, -114f - (v * 2.12f).coerceAtLeast(10f) * ring.value),
                            strokeWidth = if (isPeak) 27f else 17f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
    Txt("00", 540f, 577f, 36f, accent, reveal = ring)
    Txt("06", 915f, 953f, 36f, accent, reveal = ring)
    Txt("12", 540f, 1329f, 36f, accent, reveal = ring)
    Txt("18", 165f, 953f, 36f, accent, reveal = ring)
    val label = "${peakHour.toString().padStart(2, '0')}.00"
    Txt(label, 540f, 957f, 48f, Paper, FontWeight.ExtraBold, reveal = ring)
    Txt("Kamu paling aktif jam $label", 540f, 1472f, 49f, Paper, reveal = cap)
}

@Composable
private fun DS.BiggestDayDesign(w: WrappedYear) {
    val day = w.biggestDay ?: return
    val head = rememberWrappedReveal(100)
    val num = rememberWrappedReveal(300)
    val txt = rememberWrappedReveal(800)
    val bars = rememberWrappedReveal(1100, 1000)
    Headline(listOf("Hari terbesarmu"), 429f, 92f, reveal = head)
    GlowNumber(day.date.day.toString(), 828f, 295f, reveal = num)
    Txt(MONTHS[day.date.month.ordinal], 540f, 928f, 66f, accent, FontWeight.ExtraBold, reveal = txt)
    Txt("${formatCount(day.plays)} putar", 540f, 1118f, 89f, Paper, FontWeight.ExtraBold, reveal = txt)
    Bars(
        listOf(
            Triple("Hari terbesar", day.plays.toFloat(), "${formatCount(day.plays)} putar"),
            Triple("Hari biasa", day.typicalPlays.toFloat(), "${formatCount(day.typicalPlays)} putar"),
        ),
        1310f,
        142f,
        bars,
    )
}

@Composable
private fun DS.DecadesDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val bars = rememberWrappedReveal(500, 1100)
    Headline(listOf("Dekade", "favoritmu"), 469f, 123f, reveal = head)
    val rows =
        w.decades.sortedBy { it.decade }.take(6).map {
            val name =
                when {
                    it.decade < 1960 -> "Sebelum 1960"
                    it.decade >= 2000 -> "${it.decade}an"
                    else -> "${it.decade % 100}an"
                }
            Triple(name, it.share, formatPercent(it.share))
        }
    Bars(rows, 795f, 146f, bars)
}

@Composable
private fun DS.TypeDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val orb = rememberWrappedReveal(300, 1200)
    val txt = rememberWrappedReveal(1000)
    Headline(listOf("Tipe", "pendengarku"), 387f, 103f, reveal = head)
    Orb(orb)
    Headline(twoLines(titleCase(stringResource(archetypeName(w.archetype)))), 1327f, 93f, reveal = txt)
    Txt(stringResource(archetypeDesc(w.archetype), archetypeFigure(w)), 540f, 1515f, 39f, Paper, wrapWidth = 900f, reveal = txt)
}

@Composable
private fun DS.Orb(reveal: Animatable<Float, AnimationVector1D>) {
    val star = remember { PathParser().parsePathString("M0-23Q2-2 23 0 2 2 0 23-2 2-23 0-2-2 0-23Z").toPath() }
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        val a = reveal.value
        scale(k, k, Offset.Zero) {
            translate(540f, 905f) {
                drawCircle(
                    Brush.radialGradient(
                        0f to Color(0xFFF4D1AE),
                        0.27f to Color(0xFFBC826F),
                        0.54f to Color(0xFF5A3943),
                        0.8f to Color(0xFF221A20),
                        1f to Color(0xFFA66A63),
                        center = Offset(-230f * 0.36f, -230f * 0.56f),
                        radius = 230f * 1.5f,
                    ),
                    230f * (0.8f + 0.2f * a),
                    Offset.Zero,
                    alpha = a,
                )
                drawCircle(accent.copy(alpha = 0.64f * a), 230f * (0.8f + 0.2f * a), Offset.Zero, style = Stroke(2f))
                rotate(-26f, Offset.Zero) {
                    listOf(171f, 211f, 252f, 290f).forEachIndexed { i, r ->
                        val rx = r + 85f
                        val ry = r * 0.35f
                        drawOval(
                            Brush.linearGradient(
                                0f to Color(0xFF3A242D),
                                0.44f to Color(0xFFF2C1A2),
                                0.65f to Color(0xFFAD786A),
                                1f to Color(0xFF64404A),
                                start = Offset(-rx, 0f),
                                end = Offset(rx, 0f),
                            ),
                            Offset(-rx, -ry),
                            Size(rx * 2f, ry * 2f),
                            alpha = a,
                            style = Stroke(if (i == 2) 12f else 4f),
                        )
                    }
                }
                listOf(Triple(284f, -212f, 1.7f), Triple(-315f, 72f, 1f), Triple(230f, 196f, 1f), Triple(-214f, -244f, 1f)).forEach { (sx, sy, sc) ->
                    translate(sx, sy) { scale(sc, sc, Offset.Zero) { drawPath(star, accent.copy(alpha = a)) } }
                }
            }
        }
    }
}

@Composable
private fun DS.SummaryDesign(w: WrappedYear) {
    val head = rememberWrappedReveal(100)
    val art = rememberWrappedReveal(300)
    val cols = rememberWrappedReveal(800)
    Headline(listOf("Ringkasan ${w.year}"), 359f, 91f, reveal = head)
    Art(w.topTracks.firstOrNull()?.song?.thumbnails ?: w.coverUrls().firstOrNull(), 312f, 423f, 456f, reveal = art)
    Canvas(Modifier.fillMaxSize()) {
        val k = px(1f)
        drawLine(accent.copy(alpha = 0.4f), Offset(540f * k, 964f * k), Offset(540f * k, 1369f * k), strokeWidth = max(1f, 2f * k))
        drawLine(accent.copy(alpha = 0.4f), Offset(105f * k, 1390f * k), Offset(975f * k, 1390f * k), strokeWidth = max(1f, 2f * k))
    }
    Txt("Artis teratas", 105f, 994f, 44f, accent, FontWeight.ExtraBold, align = TextAlign.Start, reveal = cols)
    Txt("Lagu teratas", 585f, 994f, 44f, accent, FontWeight.ExtraBold, align = TextAlign.Start, reveal = cols)
    for (n in 0 until 5) {
        w.topArtists.getOrNull(n)?.let { Txt("${n + 1}. ${it.artist.name}", 105f, 1075f + n * 63f, 38f, Paper, align = TextAlign.Start, fit = 410f, reveal = cols) }
        w.topTracks.getOrNull(n)?.let { Txt("${n + 1}. ${it.song.title}", 585f, 1075f + n * 63f, 38f, Paper, align = TextAlign.Start, fit = 390f, reveal = cols) }
    }
    Txt("Menit didengarkan", 105f, 1459f, 36f, Muted, align = TextAlign.Start, reveal = cols)
    Txt(formatCount(wholeMinutes(w.stats.listenedSeconds)), 105f, 1530f, 65f, accent, FontWeight.ExtraBold, align = TextAlign.Start, reveal = cols)
    Txt("Tipe", 585f, 1459f, 36f, Muted, align = TextAlign.Start, reveal = cols)
    Txt(titleCase(stringResource(archetypeName(w.archetype))), 585f, 1530f, 40f, accent, FontWeight.ExtraBold, align = TextAlign.Start, fit = 390f, reveal = cols)
}
