package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.data.io.readLocalImageBytes
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.simpmusic.expect.saveImageToDevice
import com.maxrave.simpmusic.expect.shareImage
import com.maxrave.simpmusic.expect.ui.decodeImageBitmap
import com.maxrave.simpmusic.expect.ui.photoPickerResult
import com.maxrave.simpmusic.expect.ui.rememberSaveImagePermission
import com.maxrave.simpmusic.expect.ui.toPngByteArray
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIconData
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.component.capture.capturable
import com.maxrave.simpmusic.ui.component.capture.rememberCaptureController
import com.maxrave.simpmusic.viewModel.PosterViewModel
import kotlinx.coroutines.launch
import multiplatform.network.cmptoast.ToastGravity
import multiplatform.network.cmptoast.showToast
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_SONGS = 8

private enum class PosterRatio(val label: String, val ratio: Float) {
    Story("9:16 Story", 9f / 16f),
    Pin("2:3 Pin", 2f / 3f),
    Camera("3:4 Kamera", 3f / 4f),
    Feed("4:5 Feed", 4f / 5f),
    Square("1:1 Persegi", 1f),
    Wide43("4:3 Mendatar", 4f / 3f),
    Film("3:2 Film", 3f / 2f),
    Video("16:9 Video", 16f / 9f),
    Link("1.91:1 Tautan", 1.91f),
}

/** How a card looks. Wide is a full mini player, Tall a portrait one, Cover is the artwork alone. */
private enum class PosterStyle(val label: String) {
    Wide("Pemutar lebar"),
    Tall("Pemutar tegak"),
    Cover("Sampul"),
}

/** Ready-made arrangements; each one places the cards, Sebar also reshuffles with every seed. */
private enum class PosterArrangement(val label: String) {
    Sebar("Sebar"),
    Tangga("Tangga"),
    Tumpuk("Tumpuk"),
    Lengkung("Lengkung"),
    Kolom("Kolom"),
    Orbit("Orbit"),
}

private data class CardSpot(val x: Float, val y: Float, val rotation: Float)

/** Where each card sits, as fractions of the canvas. [w] is the card width fraction. */
private fun layoutFor(
    count: Int,
    seed: Int,
    arrangement: PosterArrangement,
    w: Float,
): List<CardSpot> {
    val random = Random(seed)
    val free = 1f - w
    return List(count) { i ->
        val t = if (count == 1) 0.4f else i / (count - 1f)
        val wave = t * 2f - 1f
        when (arrangement) {
            PosterArrangement.Sebar -> {
                val side = if ((i + seed) % 2 == 0) 0.04f else free - 0.04f
                CardSpot(
                    x = (side + random.nextFloat() * 0.06f).coerceIn(0f, free),
                    y = 0.06f + 0.62f * t + random.nextFloat() * 0.03f,
                    rotation = (random.nextFloat() - 0.5f) * 14f,
                )
            }
            PosterArrangement.Tangga -> CardSpot(0.04f + (free - 0.08f) * t, 0.07f + 0.62f * t, -4f)
            PosterArrangement.Tumpuk ->
                CardSpot(free / 2f + (random.nextFloat() - 0.5f) * 0.06f, 0.18f + 0.07f * i, if (i % 2 == 0) -6f else 6f)
            PosterArrangement.Lengkung -> CardSpot(free / 2f + free * 0.42f * sin(PI.toFloat() * wave / 1.4f), 0.07f + 0.64f * t, 10f * wave)
            PosterArrangement.Kolom -> CardSpot(free / 2f, 0.06f + 0.66f * t, 0f)
            PosterArrangement.Orbit ->
                CardSpot(if (i % 2 == 0) 0.03f else free - 0.03f, 0.06f + 0.64f * t, if (i % 2 == 0) -9f - 2f * i else 9f + 2f * i)
        }
    }
}

/** Poster lagu: up to five songs as floating cards over a photo, saved or shared as one picture. */
@Composable
fun PosterScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: PosterViewModel = koinViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val library by viewModel.songs.collectAsState()
    val chosen = remember { mutableStateListOf<SongEntity>() }
    var ratio by remember { mutableStateOf(PosterRatio.Story) }
    var seed by remember { mutableIntStateOf(1) }
    var style by remember { mutableStateOf(PosterStyle.Wide) }
    var arrangement by remember { mutableStateOf(PosterArrangement.Sebar) }
    var dark by remember { mutableFloatStateOf(0.35f) }
    var blur by remember { mutableFloatStateOf(0f) }
    var glow by remember { mutableFloatStateOf(0.30f) }
    var photo by remember { mutableStateOf<ImageBitmap?>(null) }
    var busy by remember { mutableStateOf(false) }
    val controller = rememberCaptureController()
    val fileName = remember { "Sonavia_poster_${Random.nextInt(100_000, 999_999)}.png" }

    val photoPicker =
        photoPickerResult { uri ->
            uri?.let { picked ->
                scope.launch { photo = readLocalImageBytes(picked)?.let { decodeImageBitmap(it) } }
            }
        }

    LaunchedEffect(library) {
        // Start with something on the poster instead of an empty frame.
        if (chosen.isEmpty()) chosen.addAll(library.take(3))
    }

    val savePermission =
        rememberSaveImagePermission { granted ->
            if (!granted) {
                showToast("Izin menyimpan gambar ditolak", ToastGravity.Bottom)
                busy = false
                return@rememberSaveImagePermission
            }
            scope.launch {
                val bytes = controller.captureAsync().await().toPngByteArray()
                val ok = bytes != null && saveImageToDevice(bytes, fileName)
                showToast(if (ok) "Poster disimpan" else "Gagal menyimpan poster", ToastGravity.Bottom)
                busy = false
            }
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.primary.copy(alpha = 0.65f), CircleShape)
                    .clickable { navController.navigateUp() },
                contentAlignment = Alignment.Center,
            ) {
                SonaviaIcon(SonaviaIcons.Chevron, "Kembali", modifier = Modifier.rotate(180f), size = 22.dp, tint = colors.primary)
            }
            Text("Poster lagu", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        }

        // The picture that gets saved. Sized by the chosen ratio; everything inside scales with it.
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(if (ratio.ratio < 0.7f) 0.72f else 1f)
                    .align(Alignment.CenterHorizontally)
                    .aspectRatio(ratio.ratio)
                    .clip(RoundedCornerShape(20.dp))
                    .capturable(controller),
        ) {
            PosterCanvas(chosen.toList(), seed, style, arrangement, photo, dark, blur, glow)
        }

        Text("Ukuran", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PosterRatio.entries.forEach { Pill(it.label, selected = ratio == it) { ratio = it } }
        }
        Text("Bentuk kartu", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PosterStyle.entries.forEach { Pill(it.label, selected = style == it) { style = it } }
        }
        Text("Susunan", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PosterArrangement.entries.forEach { Pill(it.label, selected = arrangement == it) { arrangement = it; seed += 1 } }
            Pill("Acak", selected = false, icon = SonaviaIcons.Shuffle) {
                arrangement = PosterArrangement.entries.random()
                style = PosterStyle.entries.random()
                seed += 1
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Pilih foto latar", selected = false) { photoPicker.launch() }
            if (photo != null) Pill("Hapus foto", selected = false) { photo = null }
        }

        Labeled("Gelap", dark) { dark = it }
        Labeled("Kabur", blur) { blur = it }
        Labeled("Cahaya kartu", glow) { glow = it }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(if (busy) "Menyimpan…" else "Simpan", selected = true) {
                if (!busy && chosen.isNotEmpty()) {
                    busy = true
                    savePermission.requestIfNeeded()
                }
            }
            Pill("Bagikan", selected = false) {
                if (!busy && chosen.isNotEmpty()) {
                    busy = true
                    scope.launch {
                        val bytes = controller.captureAsync().await().toPngByteArray()
                        val ok = bytes != null && shareImage(bytes, fileName, "Bagikan poster")
                        if (!ok) showToast("Gagal membagikan poster", ToastGravity.Bottom)
                        busy = false
                    }
                }
            }
        }

        Text(
            "Lagu di poster (${chosen.size}/$MAX_SONGS)",
            color = colors.onBackground,
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
        )
        if (library.isEmpty()) {
            Text("Belum ada lagu di pustaka. Putar atau sukai beberapa lagu dulu.", color = colors.onSurfaceVariant, fontSize = 14.sp)
        }
        library.take(80).forEach { song ->
            val on = chosen.any { it.videoId == song.videoId }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (on) colors.primary.copy(alpha = 0.14f) else colors.surface)
                        .clickable {
                            if (on) {
                                chosen.removeAll { it.videoId == song.videoId }
                            } else if (chosen.size < MAX_SONGS) {
                                chosen.add(song)
                            } else {
                                showToast("Maksimal $MAX_SONGS lagu", ToastGravity.Bottom)
                            }
                        }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    model = song.thumbnails,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
                )
                Column(Modifier.weight(1f)) {
                    Text(song.title, color = colors.onSurface, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        song.artistName?.joinToString(", ").orEmpty(),
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (on) {
                    SonaviaIcon(SonaviaIcons.Check, "Dipilih", size = 22.dp, tint = colors.primary)
                } else {
                    Text("+", color = colors.primary, fontSize = 20.sp)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PosterCanvas(
    songs: List<SongEntity>,
    seed: Int,
    style: PosterStyle,
    arrangement: PosterArrangement,
    photo: ImageBitmap?,
    dark: Float,
    blurAmount: Float,
    glow: Float,
) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF2A2217), Color(0xFF0A0907))))) {
        if (photo != null) {
            Image(
                painter = BitmapPainter(photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .scale(if (blurAmount > 0f) 1.12f else 1f)
                        .blur((blurAmount * 24f).dp),
            )
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dark)))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val landscape = maxWidth > maxHeight
            val base =
                when (style) {
                    PosterStyle.Wide -> 0.66f
                    PosterStyle.Tall -> 0.40f
                    PosterStyle.Cover -> 0.36f
                }
            val w = if (landscape) base * 0.55f else base
            val cardWidth = maxWidth * w
            val spots = layoutFor(songs.size, seed, arrangement, w)
            songs.forEachIndexed { index, song ->
                val spot = spots[index]
                Box(
                    Modifier
                        .offset(x = maxWidth * spot.x, y = maxHeight * spot.y)
                        .width(cardWidth)
                        .rotate(spot.rotation),
                ) { PosterCard(song, style, glow, index) }
            }
            Text(
                "SONAVIA",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun PosterCard(
    song: SongEntity,
    style: PosterStyle,
    glow: Float,
    index: Int,
) {
    val shape = RoundedCornerShape(20.dp)
    val card =
        Modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f + glow * 0.34f), Color.White.copy(alpha = 0.04f + glow * 0.14f))))
            .border(1.dp, Color(0xFFD8B77A).copy(alpha = 0.25f + glow * 0.5f), shape)
            .padding(10.dp)
    val artist = song.artistName?.joinToString(", ").orEmpty()
    val progress = 0.25f + (index * 0.17f) % 0.6f
    when (style) {
        PosterStyle.Cover ->
            Column(card) {
                AsyncImage(song.thumbnails, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp)))
                Spacer(Modifier.height(6.dp))
                Text(song.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        PosterStyle.Tall ->
            Column(card) {
                AsyncImage(song.thumbnails, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1.15f).clip(RoundedCornerShape(12.dp)))
                Spacer(Modifier.height(8.dp))
                Text(song.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(artist, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                PosterProgress(progress)
                Spacer(Modifier.height(6.dp))
                PosterControls(Modifier.fillMaxWidth().height(18.dp))
            }
        PosterStyle.Wide ->
            Column(card) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(song.thumbnails, null, contentScale = ContentScale.Crop, modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)))
                    Column(Modifier.weight(1f)) {
                        Text(song.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artist, color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.height(8.dp))
                PosterProgress(progress)
                Spacer(Modifier.height(6.dp))
                PosterControls(Modifier.fillMaxWidth().height(20.dp))
            }
    }
}

@Composable
private fun PosterProgress(fraction: Float) {
    Canvas(Modifier.fillMaxWidth().height(6.dp)) {
        val y = size.height / 2f
        drawLine(Color.White.copy(alpha = 0.28f), Offset(0f, y), Offset(size.width, y), strokeWidth = 3.dp.toPx())
        drawLine(Color.White.copy(alpha = 0.9f), Offset(0f, y), Offset(size.width * fraction, y), strokeWidth = 3.dp.toPx())
        drawCircle(Color.White, 4.dp.toPx(), Offset(size.width * fraction, y))
    }
}

/** Previous, pause, next: drawn, not glyphs, so they look the same on every device. */
@Composable
private fun PosterControls(modifier: Modifier) {
    Canvas(modifier) {
        val h = size.height
        val cy = h / 2f
        val cx = size.width / 2f
        val white = Color.White
        fun tri(x: Float, dir: Float): Path =
            Path().apply {
                moveTo(x, cy - h * 0.3f)
                lineTo(x + dir * h * 0.5f, cy)
                lineTo(x, cy + h * 0.3f)
                close()
            }
        val gap = size.width * 0.22f
        drawPath(tri(cx - gap + h * 0.25f, -1f), white)
        drawPath(tri(cx - gap + h * 0.55f, -1f), white)
        drawPath(tri(cx + gap - h * 0.55f, 1f), white)
        drawPath(tri(cx + gap - h * 0.25f, 1f), white)
        drawCircle(white, h * 0.5f, Offset(cx, cy))
        val bar = Color(0xFF14110E)
        drawLine(bar, Offset(cx - h * 0.1f, cy - h * 0.2f), Offset(cx - h * 0.1f, cy + h * 0.2f), strokeWidth = h * 0.1f)
        drawLine(bar, Offset(cx + h * 0.1f, cy - h * 0.2f), Offset(cx + h * 0.1f, cy + h * 0.2f), strokeWidth = h * 0.1f)
    }
}

@Composable
private fun Pill(
    text: String,
    selected: Boolean,
    icon: SonaviaIconData? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier =
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.primary else colors.surface)
            .border(1.dp, colors.primary.copy(alpha = 0.6f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        val tint = if (selected) colors.onPrimary else colors.primary
        if (icon != null) SonaviaIcon(icon, null, size = 16.dp, tint = tint)
        Text(text, color = tint, fontSize = 14.sp)
    }
}

@Composable
private fun Labeled(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = colors.onBackground, fontSize = 14.sp)
            Text("${(value * 100).toInt()}%", color = colors.onSurfaceVariant, fontSize = 13.sp)
        }
        Slider(value = value, onValueChange = onChange)
    }
}
