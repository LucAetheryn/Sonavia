package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.maxrave.simpmusic.expect.ui.cutOutSubject
import com.maxrave.simpmusic.expect.ui.decodeImageBitmap
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.Row as LayoutRow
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
    Kelilingi("Kelilingi"),
}

/** Per-card adjustments made by dragging or with the sliders. Position is a fraction of the canvas. */
private enum class PosterTab(val label: String) {
    Latar("Latar"),
    Susun("Susun"),
    Kartu("Kartu"),
    Teks("Teks & stiker"),
    Lagu("Lagu"),
}

private data class CardTweak(
    val dx: Float = 0f,
    val dy: Float = 0f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val lift: Float = 0.3f,
)

/** Backdrops for when there is no photo. */
private enum class PosterBackdrop(val label: String, val colors: List<Color>) {
    Malam("Malam", listOf(Color(0xFF2A2217), Color(0xFF0A0907))),
    Emas("Emas", listOf(Color(0xFFE0A13A), Color(0xFF8C4A14), Color(0xFF3A0F0A))),
    Senja("Senja", listOf(Color(0xFFE3A58F), Color(0xFF7A3B47), Color(0xFF1F1420))),
    Gading("Gading", listOf(Color(0xFFF4EBDD), Color(0xFFD8B77A), Color(0xFF8A6A3E))),
    Samudra("Samudra", listOf(Color(0xFF28466B), Color(0xFF14213A), Color(0xFF07090F))),
}

private data class CardSpot(val x: Float, val y: Float, val rotation: Float, val tiltY: Float = 0f)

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
            PosterArrangement.Kelilingi -> {
                // Cards on both sides of the middle, turned in toward it, leaving the centre free for a person.
                val left = i % 2 == 0
                CardSpot(
                    x = if (left) -0.05f + 0.03f * (i / 2) else free + 0.05f - 0.03f * (i / 2),
                    y = 0.05f + 0.66f * t,
                    rotation = if (left) -3f else 3f,
                    tiltY = if (left) 32f else -32f,
                )
            }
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
    var backdrop by remember { mutableStateOf(PosterBackdrop.Malam) }
    val tweaks = remember { mutableStateMapOf<String, CardTweak>() }
    var selected by remember { mutableStateOf<String?>(null) }
    var caption by remember { mutableStateOf("") }
    var subCaption by remember { mutableStateOf("") }
    var captionSize by remember { mutableFloatStateOf(0.5f) }
    val stickers = remember { mutableStateListOf<String>() }
    var arrangement by remember { mutableStateOf(PosterArrangement.Sebar) }
    var dark by remember { mutableFloatStateOf(0.35f) }
    var blur by remember { mutableFloatStateOf(0f) }
    var glow by remember { mutableFloatStateOf(0.30f) }
    var photo by remember { mutableStateOf<ImageBitmap?>(null) }
    var photoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var cutout by remember { mutableStateOf<ImageBitmap?>(null) }
    var cutting by remember { mutableStateOf(false) }
    var curve by remember { mutableFloatStateOf(0f) }
    var busy by remember { mutableStateOf(false) }
    val controller = rememberCaptureController()
    val fileName = remember { "Sonavia_poster_${Random.nextInt(100_000, 999_999)}.png" }

    val photoPicker =
        photoPickerResult { uri ->
            uri?.let { picked ->
                scope.launch {
                    val bytes = readLocalImageBytes(picked)
                    photoBytes = bytes
                    cutout = null
                    photo = bytes?.let { decodeImageBitmap(it) }
                }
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
                selected = null
                delay(80)
                val bytes = controller.captureAsync().await().toPngByteArray()
                val ok = bytes != null && saveImageToDevice(bytes, fileName)
                showToast(if (ok) "Poster disimpan" else "Gagal menyimpan poster", ToastGravity.Bottom)
                busy = false
            }
        }

    var tab by remember { mutableStateOf(PosterTab.Latar) }
    var ratioMenu by remember { mutableStateOf(false) }
    LaunchedEffect(selected) { if (selected != null) tab = PosterTab.Kartu }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Top bar stays put: the preview is what you are working on, so nothing scrolls it away.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.primary.copy(alpha = 0.65f), CircleShape)
                    .clickable { navController.navigateUp() },
                contentAlignment = Alignment.Center,
            ) {
                SonaviaIcon(SonaviaIcons.Chevron, "Kembali", modifier = Modifier.rotate(180f), size = 20.dp, tint = colors.primary)
            }
            Text("Poster lagu", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 24.sp, modifier = Modifier.weight(1f))
            Pill("Bagikan", selected = false) {
                if (!busy && chosen.isNotEmpty()) {
                    busy = true
                    scope.launch {
                        selected = null
                        delay(80)
                        val bytes = controller.captureAsync().await().toPngByteArray()
                        val ok = bytes != null && shareImage(bytes, fileName, "Bagikan poster")
                        if (!ok) showToast("Gagal membagikan poster", ToastGravity.Bottom)
                        busy = false
                    }
                }
            }
            Pill(if (busy) "Menyimpan…" else "Simpan", selected = true) {
                if (!busy && chosen.isNotEmpty()) {
                    busy = true
                    savePermission.requestIfNeeded()
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box {
                Pill(ratio.label + "  \u25BE", selected = false) { ratioMenu = true }
                DropdownMenu(expanded = ratioMenu, onDismissRequest = { ratioMenu = false }) {
                    PosterRatio.entries.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(if (r == ratio) "\u2713  " + r.label else "     " + r.label) },
                            onClick = {
                                ratio = r
                                ratioMenu = false
                            },
                        )
                    }
                }
            }
            Pill("Acak", selected = false, icon = SonaviaIcons.Shuffle) {
                arrangement = PosterArrangement.entries.random()
                style = PosterStyle.entries.random()
                seed += 1
            }
        }

        // The picture that gets saved, fitted into whatever room is left above the tool panel.
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val fitWidth = minOf(maxWidth, maxHeight * ratio.ratio)
            Box(
                modifier =
                    Modifier
                        .width(fitWidth)
                        .aspectRatio(ratio.ratio)
                        .clip(RoundedCornerShape(16.dp))
                        .capturable(controller),
            ) {
                PosterCanvas(
                    songs = chosen.toList(),
                    seed = seed,
                    style = style,
                    arrangement = arrangement,
                    backdrop = backdrop,
                    tweaks = tweaks,
                    selected = selected,
                    onSelect = { selected = it },
                    onMove = { id, ddx, ddy -> tweaks[id] = (tweaks[id] ?: CardTweak()).let { t -> t.copy(dx = t.dx + ddx, dy = t.dy + ddy) } },
                    caption = caption,
                    subCaption = subCaption,
                    captionSize = captionSize,
                    stickers = stickers.toList(),
                    photo = photo,
                    cutout = cutout,
                    curve = curve,
                    dark = dark,
                    blurAmount = blur,
                    glow = glow,
                )
            }
        }

        // Tool panel.
        Column(
            Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(colors.surface),
        ) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 6.dp)) {
                PosterTab.entries.forEach { t ->
                    Text(
                        t.label,
                        color = if (tab == t) colors.primary else colors.onSurfaceVariant,
                        fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 15.sp,
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (tab == t) colors.primary.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable { tab = t }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (tab) {
                    PosterTab.Latar -> {
                    Text("Latar", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PosterBackdrop.entries.forEach { b -> Pill(b.label, selected = backdrop == b && photo == null) { backdrop = b; photo = null } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("Pilih foto latar", selected = false) { photoPicker.launch() }
                        if (photo != null) Pill("Hapus foto", selected = false) { photo = null; photoBytes = null; cutout = null }
                    }
                    if (photo != null) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill(if (cutting) "Memotong…" else "Potong orang dari foto", selected = cutout != null) {
                                val bytes = photoBytes
                                if (!cutting && bytes != null) {
                                    cutting = true
                                    scope.launch {
                                        val result = cutOutSubject(bytes)
                            val bmp = result.getOrNull()?.let { decodeImageBitmap(it) }
                            if (bmp == null) {
                                val why = result.exceptionOrNull()?.message ?: "hasil kosong"
                                showToast("Gagal memotong: $why", ToastGravity.Bottom)
                            } else {
                                cutout = bmp
                            }
                            cutting = false
                                    }
                                }
                            }
                            if (cutout != null) Pill("Tanpa potong", selected = false) { cutout = null }
                        }
                    }

                        Labeled("Gelap", dark) { dark = it }
                        Labeled("Kabur", blur) { blur = it }
                    }
                    PosterTab.Susun -> {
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


                        Labeled("Lengkung kartu", curve) { curve = it }
                        Labeled("Cahaya kartu", glow) { glow = it }
                    }
                    PosterTab.Kartu -> {
                    val sel = chosen.firstOrNull { it.videoId == selected }
                    if (sel == null) {
                        Text("Ketuk kartu di poster untuk mengubahnya, seret untuk menggeser.", color = colors.onSurfaceVariant, fontSize = 13.sp)
                    } else {
                        val t = tweaks[sel.videoId] ?: CardTweak()
                        fun update(block: (CardTweak) -> CardTweak) {
                            tweaks[sel.videoId] = block(tweaks[sel.videoId] ?: CardTweak())
                        }
                        Text(sel.title, color = colors.primary, fontFamily = FontFamily.Serif, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill("Ganti lagu", selected = false) {
                                val next = library.firstOrNull { l -> chosen.none { it.videoId == l.videoId } }
                                val at = chosen.indexOf(sel)
                                if (next != null && at >= 0) {
                                    tweaks[next.videoId] = t
                                    tweaks.remove(sel.videoId)
                                    chosen[at] = next
                                    selected = next.videoId
                                } else {
                                    showToast("Tidak ada lagu lain di pustaka", ToastGravity.Bottom)
                                }
                            }
                            Pill("Ke depan", selected = false) {
                                chosen.remove(sel)
                                chosen.add(sel)
                            }
                            Pill("Luruskan", selected = false) { update { it.copy(rotation = 0f, tiltX = 0f, tiltY = 0f) } }
                            Pill("Kembalikan", selected = false) { tweaks.remove(sel.videoId) }
                            Pill("Hapus kartu", selected = false) {
                                chosen.remove(sel)
                                tweaks.remove(sel.videoId)
                                selected = null
                            }
                        }
                        Labeled("Lebar", (t.scale - 0.6f) / 0.9f) { v -> update { it.copy(scale = 0.6f + v * 0.9f) } }
                        Labeled("Putar", (t.rotation + 30f) / 60f) { v -> update { it.copy(rotation = v * 60f - 30f) } }
                        Labeled("Miring kiri-kanan", (t.tiltY + 45f) / 90f) { v -> update { it.copy(tiltY = v * 90f - 45f) } }
                        Labeled("Miring atas-bawah", (t.tiltX + 45f) / 90f) { v -> update { it.copy(tiltX = v * 90f - 45f) } }
                        Labeled("Tinggi melayang", t.lift) { v -> update { it.copy(lift = v) } }
                    }


                    }
                    PosterTab.Teks -> {
                    Text("Teks", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
                    PosterField(caption, "Judul (mis. Midnight Play)") { caption = it }
                    PosterField(subCaption, "Teks kecil di bawahnya") { subCaption = it }
                    Labeled("Ukuran teks", captionSize) { captionSize = it }
                    Text("Stiker", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 18.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("\u266A", "\u2605", "\u2726", "\u263E", "\u2665", "SONAVIA", "NOW PLAYING", "REPLAY").forEach { st ->
                            Pill(st, selected = st in stickers) { if (st in stickers) stickers.remove(st) else stickers.add(st) }
                        }
                    }


                    }
                    PosterTab.Lagu -> {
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

                    }
                }
            }
        }
    }
}

@Composable
private fun PosterCanvas(
    songs: List<SongEntity>,
    seed: Int,
    style: PosterStyle,
    arrangement: PosterArrangement,
    backdrop: PosterBackdrop,
    tweaks: Map<String, CardTweak>,
    selected: String?,
    onSelect: (String) -> Unit,
    onMove: (String, Float, Float) -> Unit,
    caption: String,
    subCaption: String,
    captionSize: Float,
    stickers: List<String>,
    photo: ImageBitmap?,
    cutout: ImageBitmap?,
    curve: Float,
    dark: Float,
    blurAmount: Float,
    glow: Float,
) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(backdrop.colors))) {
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
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val landscape = maxWidth > maxHeight
            val base =
                when (style) {
                    PosterStyle.Wide -> 0.66f
                    PosterStyle.Tall -> 0.40f
                    PosterStyle.Cover -> 0.36f
                }
            val w = if (landscape) base * 0.55f else base
            val spots = layoutFor(songs.size, seed, arrangement, w)
            songs.forEachIndexed { index, song ->
                val spot = spots[index]
                val tw = tweaks[song.videoId] ?: CardTweak()
                val isSel = selected == song.videoId
                val cardWidthDp = maxWidth * w * tw.scale
                Box(
                    Modifier
                        .offset(x = maxWidth * (spot.x + tw.dx), y = maxHeight * (spot.y + tw.dy))
                        .width(maxWidth * w * tw.scale)
                        .graphicsLayer {
                            rotationZ = spot.rotation + tw.rotation
                            rotationX = tw.tiltX
                            rotationY = tw.tiltY + spot.tiltY
                            cameraDistance = 16f * density.density
                            shadowElevation = tw.lift * 60f
                            shape = RoundedCornerShape(20.dp)
                            clip = false
                        }.then(if (isSel) Modifier.border(2.dp, Color.White, RoundedCornerShape(20.dp)) else Modifier)
                        .pointerInput(song.videoId) {
                            detectTapGestures { onSelect(song.videoId) }
                        }.pointerInput(song.videoId) {
                            detectDragGestures(
                                onDragStart = { onSelect(song.videoId) },
                            ) { change, drag ->
                                change.consume()
                                onMove(song.videoId, drag.x / widthPx, drag.y / heightPx)
                            }
                        },
                ) { CurvedCard(cardWidthDp, curve) { PosterCard(song, style, glow, index) } }
            }
            if (cutout != null) {
                // Same framing as the photo, drawn over the cards so the person stands in front of them.
                Image(
                    painter = BitmapPainter(cutout),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clipToBounds().scale(if (blurAmount > 0f) 1.12f else 1f),
                )
            }
            if (caption.isNotBlank() || subCaption.isNotBlank()) {
                Column(Modifier.align(Alignment.TopCenter).padding(top = 18.dp, start = 16.dp, end = 16.dp)) {
                    if (caption.isNotBlank()) {
                        Text(
                            caption.uppercase(),
                            color = Color.White,
                            fontSize = (16 + captionSize * 22f).sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (subCaption.isNotBlank()) {
                        Text(
                            subCaption,
                            color = Color(0xFFD8B77A),
                            fontSize = (10 + captionSize * 8f).sp,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            stickers.forEachIndexed { i, st ->
                Text(
                    st,
                    color = Color(0xFFD8B77A),
                    fontSize = if (st.length == 1) 34.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (st.length == 1) 0.sp else 2.sp,
                    modifier =
                        Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = maxWidth * (0.06f + 0.16f * (i % 5)), y = -(maxHeight * (0.08f + 0.05f * (i / 5))))
                            .rotate(if (i % 2 == 0) -8f else 7f),
                )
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
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.06f + glow * 0.22f), Color.White.copy(alpha = 0.02f + glow * 0.08f))))
            .border(
                1.2.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.35f + glow * 0.5f), Color(0xFFD8B77A).copy(alpha = 0.12f), Color.White.copy(alpha = 0.25f + glow * 0.4f))),
                shape,
            )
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

@Composable
private fun PosterField(
    value: String,
    hint: String,
    onChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        if (value.isEmpty()) Text(hint, color = colors.onSurfaceVariant, fontSize = 15.sp)
        BasicTextField(
            value = value,
            onValueChange = { onChange(it.take(60)) },
            singleLine = true,
            textStyle = TextStyle(color = colors.onSurface, fontSize = 15.sp),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Bends a card around a vertical axis by cutting it into slices that each lean a little more. */
@Composable
private fun CurvedCard(
    width: androidx.compose.ui.unit.Dp,
    curve: Float,
    content: @Composable () -> Unit,
) {
    if (curve < 0.02f) {
        content()
        return
    }
    val slices = 14
    val sliceWidth = width / slices
    val step = curve * 6f
    val density = LocalDensity.current.density
    LayoutRow {
        repeat(slices) { i ->
            val angle = (i - (slices - 1) / 2f) * step
            Box(
                Modifier
                    .width(sliceWidth)
                    .clipToBounds()
                    .graphicsLayer {
                        rotationY = angle
                        cameraDistance = 20f * density
                    },
            ) {
                Box(
                    Modifier
                        .wrapContentSize(Alignment.TopStart, unbounded = true)
                        .width(width)
                        .offset(x = -sliceWidth * i),
                ) { content() }
            }
        }
    }
}
