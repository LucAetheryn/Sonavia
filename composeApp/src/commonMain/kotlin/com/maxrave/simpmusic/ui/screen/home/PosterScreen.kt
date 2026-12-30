package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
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
import kotlin.random.Random

private const val MAX_SONGS = 5

private enum class PosterRatio(val label: String, val ratio: Float) {
    Story("9:16", 9f / 16f),
    Portrait("4:5", 4f / 5f),
    Square("1:1", 1f),
}

private data class CardSpot(val x: Float, val y: Float, val rotation: Float)

/** Where each card sits, as fractions of the free space. A new seed gives a new arrangement. */
private fun layoutFor(
    count: Int,
    seed: Int,
): List<CardSpot> {
    val random = Random(seed)
    return List(count) { i ->
        val t = if (count == 1) 0.35f else i / (count - 1f)
        val side = if ((i + seed) % 2 == 0) 0.04f else 0.50f
        CardSpot(
            x = (side + random.nextFloat() * 0.08f).coerceIn(0f, 0.58f),
            y = 0.05f + 0.60f * t + random.nextFloat() * 0.03f,
            rotation = (random.nextFloat() - 0.5f) * 14f,
        )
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
                    .fillMaxWidth(if (ratio == PosterRatio.Story) 0.72f else 1f)
                    .align(Alignment.CenterHorizontally)
                    .aspectRatio(ratio.ratio)
                    .clip(RoundedCornerShape(20.dp))
                    .capturable(controller),
        ) {
            PosterCanvas(chosen.toList(), seed, photo, dark, blur, glow)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PosterRatio.entries.forEach {
                Pill(it.label, selected = ratio == it) { ratio = it }
            }
            Pill("Acak desain", selected = false, icon = SonaviaIcons.Shuffle) { seed += 1 }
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
            val cardWidth = maxWidth * 0.42f
            val spots = layoutFor(songs.size, seed)
            songs.forEachIndexed { index, song ->
                val spot = spots[index]
                Box(
                    Modifier
                        .offset(x = maxWidth * spot.x, y = maxHeight * spot.y)
                        .width(cardWidth)
                        .rotate(spot.rotation),
                ) { PosterCard(song, glow) }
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
    glow: Float,
) {
    Column(
        modifier =
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f + glow * 0.34f))
                .border(1.dp, Color.White.copy(alpha = 0.18f + glow * 0.3f), RoundedCornerShape(18.dp))
                .padding(8.dp),
    ) {
        AsyncImage(
            model = song.thumbnails,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.height(6.dp))
        Text(song.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            song.artistName?.joinToString(", ").orEmpty(),
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
