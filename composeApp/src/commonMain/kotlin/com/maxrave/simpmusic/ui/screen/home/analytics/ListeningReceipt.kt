package com.maxrave.simpmusic.ui.screen.home.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.extension.now
import com.maxrave.simpmusic.ui.component.EntryCard
import com.maxrave.simpmusic.ui.component.ShareImageSheet
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsCardMaxWidth
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.poppinsFontFamily
import com.maxrave.simpmusic.viewModel.AnalyticsUiState
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.receipt_amount
import simpmusic.composeapp.generated.resources.receipt_auth_code
import simpmusic.composeapp.generated.resources.receipt_card
import simpmusic.composeapp.generated.resources.receipt_cardholder
import simpmusic.composeapp.generated.resources.receipt_date
import simpmusic.composeapp.generated.resources.receipt_entry_subtitle
import simpmusic.composeapp.generated.resources.receipt_entry_title
import simpmusic.composeapp.generated.resources.receipt_item
import simpmusic.composeapp.generated.resources.receipt_item_count
import simpmusic.composeapp.generated.resources.receipt_order
import simpmusic.composeapp.generated.resources.receipt_order_anonymous
import simpmusic.composeapp.generated.resources.receipt_paper
import simpmusic.composeapp.generated.resources.receipt_qty
import simpmusic.composeapp.generated.resources.receipt_share_title
import simpmusic.composeapp.generated.resources.receipt_thanks
import simpmusic.composeapp.generated.resources.receipt_total
import simpmusic.composeapp.generated.resources.space_mono_regular
import kotlin.math.roundToInt

/** One printed row: how many times it was played, what it was, and how long it runs. */
internal data class ReceiptLine(val quantity: String, val plays: Int, val item: String, val amount: String, val totalSeconds: Long)

/** Everything the listening receipt prints, worked out from what the Analytics screen shows. */
internal data class ListeningReceipt(
    val period: String,
    val orderNumber: Long,
    val name: String?,
    val printedOn: LocalDate,
    val lines: List<ReceiptLine>,
    val amountHeader: String,
    val totalLabel: String,
    val totalValue: String,
    val lineLimit: Int,
    val seed: Int,
) {
    val itemCount: Int get() = lines.sumOf { it.plays }
    val totalSeconds: Long get() = lines.sumOf { it.totalSeconds.coerceAtLeast(0) }
    val authCode: String get() = (seed.toUInt() % 1_000_000u).toString().padStart(6, '0')
}


@Composable
private fun ReceiptChoices(
    kind: ReceiptKind, onKind: (ReceiptKind) -> Unit,
    paperTheme: ReceiptPaperTheme, onPaperTheme: (ReceiptPaperTheme) -> Unit,
    lineLimit: Int, onLineLimit: (Int) -> Unit,
    period: String, onPeriod: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReceiptChoice("Lagu", kind == ReceiptKind.TRACKS, Modifier.weight(1f)) { onKind(ReceiptKind.TRACKS) }
            ReceiptChoice("Artis", kind == ReceiptKind.ARTISTS, Modifier.weight(1f)) { onKind(ReceiptKind.ARTISTS) }
            ReceiptChoice("Album", kind == ReceiptKind.ALBUMS, Modifier.weight(1f)) { onKind(ReceiptKind.ALBUMS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("7d" to "7 hari", "4w" to "4 minggu", "6m" to "6 bulan").forEach { (key, label) ->
                ReceiptChoice(label, period == key, Modifier.weight(1f)) { onPeriod(key) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReceiptChoice("Tahun ini", period == "ytd", Modifier.weight(1f)) { onPeriod("ytd") }
            ReceiptChoice("Semua waktu", period == "all", Modifier.weight(1f)) { onPeriod("all") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(5, 10, 20).forEach { count -> ReceiptChoice("$count baris", lineLimit == count, Modifier.weight(1f)) { onLineLimit(count) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ReceiptChoice("Putih", paperTheme == ReceiptPaperTheme.WHITE, Modifier.weight(1f)) { onPaperTheme(ReceiptPaperTheme.WHITE) }
            ReceiptChoice("Ivory", paperTheme == ReceiptPaperTheme.IVORY, Modifier.weight(1f)) { onPaperTheme(ReceiptPaperTheme.IVORY) }
            ReceiptChoice("Gelap", paperTheme == ReceiptPaperTheme.DARK, Modifier.weight(1f)) { onPaperTheme(ReceiptPaperTheme.DARK) }
        }
    }
}

@Composable
private fun ReceiptChoice(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(if (selected) colors.primaryContainer else colors.surfaceContainerHigh).clickable(onClick = onClick).padding(horizontal = 7.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
    }
}

/**
 * The receipt as an image to save or send. It prints the period the screen is showing, so a
 * listener who stepped back three weeks gets the receipt for those weeks.
 */
@Composable
internal fun ShareReceiptSheet(
    uiState: AnalyticsUiState,
    accountName: String?,
    seedColor: Color,
    onDismiss: () -> Unit,
    onPeriodChange: (LocalDate, LocalDate) -> Unit,
) {
    var kind by remember { mutableStateOf(ReceiptKind.TRACKS) }
    var paperTheme by remember { mutableStateOf(ReceiptPaperTheme.WHITE) }
    var lineLimit by remember { mutableStateOf(10) }
    var period by remember(uiState.dayRange, uiState.customRange, uiState.periodStart, uiState.periodEnd) { mutableStateOf(when { uiState.customRange?.lengthInDays == 7 -> "7d"; uiState.customRange?.lengthInDays == 28 -> "4w"; uiState.customRange?.lengthInDays?.let { it in 180..184 } == true -> "6m"; uiState.customRange?.start?.year == 2000 -> "all"; uiState.customRange?.let { it.start.month == kotlinx.datetime.Month.JANUARY && it.start.day == 1 && it.end.year == it.start.year } == true -> "ytd"; uiState.dayRange == com.maxrave.simpmusic.viewModel.AnalyticsUiState.DayRange.THIS_YEAR -> "ytd"; uiState.dayRange == com.maxrave.simpmusic.viewModel.AnalyticsUiState.DayRange.LAST_7_DAYS -> "7d"; else -> "" }) }
    val receipt = listeningReceipt(uiState, accountName, kind, lineLimit)
    ShareImageSheet(
        title = stringResource(Res.string.receipt_share_title),
        seedColor = seedColor,
        fileNamePrefix = "Sonavia_receipt",
        onDismiss = onDismiss,
    ) { captureModifier ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReceiptChoices(kind, { kind = it }, paperTheme, { paperTheme = it }, lineLimit, { lineLimit = it }, period) { selected ->
                period = selected
                val today = now().date
                val (start, end) = receiptPeriodRange(selected, today)
                onPeriodChange(start, end)
            }
            ListeningReceiptPaper(receipt, paperTheme, Modifier.shadow(16.dp).then(captureModifier))
        }
    }
}

/**
 * The receipt's own card on the Analytics page, stacked above Wrapped's in the same shell. Its
 * picture is the real receipt for this period, shrunk and coming out of a dark slot like paper out
 * of a till, so the card shows what a tap prints before anyone taps it.
 */
@Composable
internal fun ReceiptEntryCard(
    uiState: AnalyticsUiState,
    accountName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val receipt = listeningReceipt(uiState, accountName)
    EntryCard(
        title = stringResource(Res.string.receipt_entry_title),
        subtitle = stringResource(Res.string.receipt_entry_subtitle, receipt.period),
        discIcon = SimpIcons.Share,
        onClick = onClick,
        modifier = modifier,
    ) {
        Box(
            // The miniature is decoration: read out, it would be the whole receipt line by line.
            modifier = Modifier.fillMaxSize().background(SlotColor).clearAndSetSemantics {},
            contentAlignment = Alignment.TopCenter,
        ) {
            ListeningReceiptPaper(
                receipt = receipt,
                // Laid out at full size, then scaled from its top edge: the type, rules and barcode
                // stay the receipt's own instead of a second, simplified drawing of it.
                modifier =
                    Modifier
                        .wrapContentSize(align = Alignment.TopCenter, unbounded = true)
                        .requiredWidth(ShareLyricsCardMaxWidth)
                        .graphicsLayer {
                            scaleX = THUMBNAIL_SCALE
                            scaleY = THUMBNAIL_SCALE
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            translationY = THUMBNAIL_TOP.toPx()
                        },
            )
        }
    }
}

@Composable
internal fun SonaviaReceiptPreview(kindName: String, themeName: String) {
    val kind = when (kindName) {
        "artists" -> ReceiptKind.ARTISTS
        "albums" -> ReceiptKind.ALBUMS
        else -> ReceiptKind.TRACKS
    }
    val theme = when (themeName) {
        "ivory" -> ReceiptPaperTheme.IVORY
        "dark" -> ReceiptPaperTheme.DARK
        else -> ReceiptPaperTheme.WHITE
    }
    val rows = when (kind) {
        ReceiptKind.TRACKS -> listOf(
            ReceiptLine("8", 8, "Lagu Senja - Artis A", "5:42:18", 20_538L),
            ReceiptLine("6", 6, "Langit Pagi - Artis B", "3:14:09", 11_649L),
            ReceiptLine("4", 4, "Ruang Sunyi - Artis C", "1:06:32", 3_992L),
        )
        ReceiptKind.ARTISTS -> listOf(
            ReceiptLine("1", 18, "Artis A", "18", 0L),
            ReceiptLine("2", 12, "Artis B", "12", 0L),
            ReceiptLine("3", 9, "Artis C", "9", 0L),
        )
        ReceiptKind.ALBUMS -> listOf(
            ReceiptLine("1", 8, "Album Pertama - Artis A", "8", 0L),
            ReceiptLine("2", 6, "Album Kedua - Artis B", "6", 0L),
            ReceiptLine("3", 4, "Album Ketiga - Artis C", "4", 0L),
        )
    }
    val receipt = ListeningReceipt(
        period = "7 HARI TERAKHIR",
        orderNumber = 42L,
        name = "SONAVIA LISTENER",
        printedOn = now().date,
        lines = rows,
        amountHeader = if (kind == ReceiptKind.TRACKS) "DUR." else "PLAYS",
        totalLabel = if (kind == ReceiptKind.TRACKS) "TOTAL TIME" else "TOTAL PLAYS",
        totalValue = if (kind == ReceiptKind.TRACKS) receiptTotal(rows.sumOf { it.totalSeconds }) else rows.sumOf { it.plays }.toString(),
        lineLimit = 5,
        seed = 0x534F4E41,
    )
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).background(MaterialTheme.colorScheme.background).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ListeningReceiptPaper(receipt = receipt, paperTheme = theme)
    }
}

@Composable
private fun listeningReceipt(uiState: AnalyticsUiState, accountName: String?, kind: ReceiptKind = ReceiptKind.TRACKS, lineLimit: Int = 10): ListeningReceipt {
    val allLines = when (kind) {
        ReceiptKind.TRACKS -> uiState.topTracks.data.orEmpty().map { (played, song) ->
            val plays = played.playCount.coerceAtLeast(0)
            ReceiptLine(plays.toString(), plays, receiptDisplayName(song.title, song.artistName.orEmpty()), receiptTotal(played.totalListeningTime), played.totalListeningTime.coerceAtLeast(0))
        }
        ReceiptKind.ARTISTS -> uiState.topArtists.data.orEmpty().mapIndexed { index, (played, artist) ->
            ReceiptLine((index + 1).toString(), played.playCount, artist.name, played.playCount.toString(), 0L)
        }
        ReceiptKind.ALBUMS -> uiState.topAlbums.data.orEmpty().mapIndexed { index, (played, album) ->
            ReceiptLine((index + 1).toString(), played.playCount, listOf(album.title, album.artistName.orEmpty().joinToString(", ")).filter { it.isNotBlank() }.joinToString(" - "), played.playCount.toString(), 0L)
        }
    }
    val top = allLines.take(lineLimit.coerceIn(5, 20))
    val start = uiState.periodStart
    val end = uiState.periodEnd
    // At the present the range's own name says it. Once the navigator has stepped back, "Last 30
    // days" would name the wrong thirty, so the receipt prints the span the navigator shows.
    // A custom range has no name of its own, so it always prints its dates.
    val period =
        if (start != null && end != null && (uiState.customRange != null || uiState.periodOffset != 0)) {
            formatPeriodSpan(start, end)
        } else {
            stringResource(uiState.dayRange.labelRes())
        }
    val printedOn = remember { now().date }
    return ListeningReceipt(
        period = period,
        orderNumber = uiState.stats.data?.plays ?: top.sumOf { it.plays.toLong() },
        name = accountName,
        printedOn = printedOn,
        lines = top,
        amountHeader = if (kind == ReceiptKind.TRACKS) "DUR." else "PLAYS",
        totalLabel = if (kind == ReceiptKind.TRACKS) "TOTAL TIME" else "TOTAL PLAYS",
        totalValue = if (kind == ReceiptKind.TRACKS) receiptTotal(top.sumOf { it.totalSeconds }) else top.sumOf { it.plays }.toString(),
        lineLimit = lineLimit,
        seed = fnv1a(top.joinToString("|") { it.item }),
    )
}

private val FEATURING = Regex("""\s*[(\[](feat\.?|ft\.?|featuring)\s[^)\]]*[)\]]""", RegexOption.IGNORE_CASE)

/** `Song (feat. A, B & C)` → `Song`: the guest list is what pushes a title past its two rows. */
internal fun String.withoutFeaturing(): String = replace(FEATURING, "").trim().ifBlank { this }

internal fun receiptDisplayName(title: String, artists: List<String>): String =
    listOf(title.withoutFeaturing(), artists.joinToString(", ")).filter { it.isNotBlank() }.joinToString(" - ")

internal fun receiptTotalPlays(lines: List<ReceiptLine>): Int = lines.sumOf { it.plays }

internal fun receiptTotalListeningSeconds(lines: List<ReceiptLine>): Long = lines.sumOf { it.totalSeconds.coerceAtLeast(0) }

/** `3:20`, the price column. A song whose length was never stored prints as dashes. */
internal fun receiptClock(seconds: Int): String =
    if (seconds <= 0) "--:--" else "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

/** `3:17:23` — hours always shown, as the total line of a Receiptify receipt prints them. */
internal fun receiptTotal(seconds: Long): String =
    "${seconds / 3600}:${(seconds / 60 % 60).toString().padStart(2, '0')}:${(seconds % 60).toString().padStart(2, '0')}"

/** 32-bit FNV-1a, so one list of songs hashes the same on every device and every run. */
private fun fnv1a(text: String): Int {
    var hash = 0x811C9DC5.toInt()
    for (char in text) {
        hash = (hash xor char.code) * 0x01000193
    }
    return hash
}

/**
 * The barcode's bars as (x, width) in dp: xorshift32 off [seed], bars one to four units wide with
 * a one-unit gap, roughly three in five of them drawn. It is not a real symbology — it only has to
 * look like one, and look the same every time the same songs are printed.
 */
private fun barcodeBars(
    seed: Int,
    width: Int,
): List<Pair<Int, Int>> {
    var state = seed
    fun next(): Float {
        state = state xor (state shl 13)
        state = state xor (state ushr 17)
        state = state xor (state shl 5)
        return (state.toUInt() % 1000u).toInt() / 1000f
    }
    val bars = mutableListOf<Pair<Int, Int>>()
    var x = 0
    while (x < width) {
        val barWidth = 1 + (next() * 3.2f).toInt()
        if (next() > 0.42f) bars += x to barWidth
        x += barWidth + 1
    }
    return bars
}

/** The printed receipt itself — every size here is the approved mock's, in dp and sp. */
@Composable
private fun ListeningReceiptPaper(receipt: ListeningReceipt, paperTheme: ReceiptPaperTheme = ReceiptPaperTheme.WHITE, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val isLightSurface = colors.surface.luminance() > 0.5f
    val paperColor = when (paperTheme) {
        ReceiptPaperTheme.WHITE -> colors.surface
        ReceiptPaperTheme.IVORY -> lerp(colors.surface, Color(0xFFFFF0D6), 0.72f)
        ReceiptPaperTheme.DARK -> if (isLightSurface) colors.inverseSurface else colors.surface
    }
    val ink = when (paperTheme) {
        ReceiptPaperTheme.DARK -> if (isLightSurface) colors.inversePrimary else colors.tertiary
        else -> colors.onSurface
    }
    val scan = imageResource(Res.drawable.receipt_paper)
    val mono =
        TextStyle(
            fontFamily = FontFamily(Font(Res.font.space_mono_regular)),
            fontSize = 16.sp,
            lineHeight = 20.sp,
            color = ink,
        )
    val order = receipt.orderNumber.toString().padStart(4, '0')
    val date = receipt.printedOn
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .widthIn(max = ShareLyricsCardMaxWidth)
                .paper(scan, paperColor, paperTheme == ReceiptPaperTheme.WHITE)
                .padding(start = 20.dp, top = 40.dp, end = 20.dp, bottom = 16.dp),
    ) {
        Text(
            text = "SONAVIA",
            modifier = Modifier.fillMaxWidth(),
            style =
                TextStyle(
                    fontFamily = poppinsFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    lineHeight = 40.sp,
                    color = ink,
                    textAlign = TextAlign.Center,
                ),
        )
        Text(
            text = receipt.period.uppercase(),
            modifier = Modifier.fillMaxWidth().padding(top = 11.dp),
            style =
                TextStyle(
                    fontFamily = poppinsFontFamily(),
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = ink,
                    textAlign = TextAlign.Center,
                ),
        )
        Spacer(modifier = Modifier.height(36.dp))
        val orderLine =
            if (receipt.name != null) {
                stringResource(Res.string.receipt_order, order, receipt.name)
            } else {
                stringResource(Res.string.receipt_order_anonymous, order)
            }
        Text(text = orderLine.uppercase(), style = mono)
        Text(
            text =
                stringResource(
                    Res.string.receipt_date,
                    weekdayFullName(date.dayOfWeek),
                    monthFullName(date.month),
                    date.day,
                    date.year,
                ).uppercase(),
            style = mono,
        )
        DashedRule(ink)
        if (receipt.lines.isEmpty()) {
            Text("Belum cukup data", modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), style = mono.copy(textAlign = TextAlign.Center))
        } else {
            ReceiptRow(qty = if (receipt.amountHeader == "DUR.") stringResource(Res.string.receipt_qty) else "NO.", item = stringResource(Res.string.receipt_item), amount = receipt.amountHeader, style = mono)
            DashedRule(ink)
            receipt.lines.forEach { line -> ReceiptRow(qty = line.quantity, item = line.item, amount = line.amount, style = mono) }
            if (receipt.lines.size < receipt.lineLimit) {
                Text("Dengarkan lebih banyak untuk memenuhi struk.", style = mono.copy(fontSize = 11.sp, lineHeight = 14.sp), modifier = Modifier.padding(top = 8.dp))
            }
            DashedRule(ink)
            SumRow(stringResource(Res.string.receipt_item_count), receipt.itemCount.toString(), mono)
            SumRow(receipt.totalLabel, receipt.totalValue, mono)
        }
        DashedRule(ink)
        Text(
            text = stringResource(Res.string.receipt_card, date.year).uppercase(),
            modifier = Modifier.padding(top = 14.dp),
            style = mono,
        )
        Text(text = stringResource(Res.string.receipt_auth_code, receipt.authCode).uppercase(), style = mono)
        if (receipt.name != null) {
            Text(text = stringResource(Res.string.receipt_cardholder, receipt.name).uppercase(), style = mono)
        }
        Text(
            text = stringResource(Res.string.receipt_thanks).uppercase(),
            modifier = Modifier.fillMaxWidth().padding(top = 26.dp),
            style = mono.copy(textAlign = TextAlign.Center),
        )
        Barcode(
            seed = receipt.seed,
            ink = ink,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 4.dp),
        )
        Text(
            text = "Sonavia",
            modifier = Modifier.fillMaxWidth(),
            style = mono.copy(fontSize = 14.sp, lineHeight = 18.sp, textAlign = TextAlign.Center),
        )
    }
}

/** QTY, ITEM and AMT in fixed columns; the item wraps to two rows and is cut after that. */
@Composable
private fun ReceiptRow(
    qty: String,
    item: String,
    amount: String,
    style: TextStyle,
) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp)) {
        Text(text = qty.uppercase(), modifier = Modifier.width(40.dp), style = style, maxLines = 1)
        Text(
            text = item.uppercase(),
            modifier = Modifier.weight(1f),
            style = style,
            maxLines = RECEIPT_ITEM_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = amount,
            modifier = Modifier.width(80.dp),
            style = style.copy(textAlign = TextAlign.End),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun SumRow(
    label: String,
    value: String,
    style: TextStyle,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label.uppercase(), style = style)
        Text(text = value, style = style)
    }
}

@Composable
private fun DashedRule(ink: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).height(1.5.dp)) {
        drawLine(
            color = ink,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.5.dp.toPx(), 3.dp.toPx())),
        )
    }
}

@Composable
private fun Barcode(seed: Int, ink: Color, modifier: Modifier = Modifier) {
    val bars = remember(seed) { barcodeBars(seed, BARCODE_WIDTH) }
    Canvas(modifier = modifier.size(BARCODE_WIDTH.dp, BARCODE_HEIGHT.dp)) {
        val unit = 1.dp.toPx()
        bars.forEach { (x, barWidth) ->
            drawRect(color = ink, topLeft = Offset(x * unit, 0f), size = Size(barWidth * unit, size.height))
        }
    }
}

/**
 * The scanned sheet, laid edge to edge across the receipt and repeated down its length, so a long
 * receipt is more paper rather than stretched paper. The flat grey under it shows only until the
 * scan is decoded; the clip keeps the last tile from running past the receipt's bottom edge.
 */
private fun Modifier.paper(scan: ImageBitmap, paperColor: Color, texture: Boolean): Modifier = drawBehind {
    drawRect(paperColor)
    if (texture) {
        val width = size.width.roundToInt()
        val tileHeight = (size.width * scan.height / scan.width).roundToInt().coerceAtLeast(1)
        clipRect { var y = 0; while (y < size.height) { drawImage(image = scan, dstOffset = IntOffset(0, y), dstSize = IntSize(width, tileHeight)); y += tileHeight } }
    }
}

enum class ReceiptKind { TRACKS, ARTISTS, ALBUMS }
enum class ReceiptPaperTheme { WHITE, IVORY, DARK }

internal fun receiptPeriodRange(key: String, today: LocalDate): Pair<LocalDate, LocalDate> = when (key) {
    "7d" -> today.minus(DatePeriod(days = 6)) to today
    "4w" -> today.minus(DatePeriod(days = 27)) to today
    "6m" -> today.minus(DatePeriod(months = 6)) to today
    "ytd" -> LocalDate(today.year, 1, 1) to today
    else -> LocalDate(2000, 1, 1) to today
}

internal const val RECEIPT_ITEM_MAX_LINES = 2
private const val BARCODE_WIDTH = 210
private const val BARCODE_HEIGHT = 42

/** 340dp × 0.17 ≈ 58dp: the slip sits inside the card's 68dp picture with a margin either side. */
private const val THUMBNAIL_SCALE = 0.17f
private val THUMBNAIL_TOP = 8.dp
private val SlotColor = Color(0xFF141414)
