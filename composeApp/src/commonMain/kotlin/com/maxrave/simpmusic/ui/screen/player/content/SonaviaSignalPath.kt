package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.data.entities.NewFormatEntity
import kotlin.math.roundToInt

/**
 * Jalur Sinyal: menjelaskan jalur suara lagu yang sedang diputar, dari sumber sampai keluaran.
 * Hanya angka yang benar-benar diterima pemutar yang ditampilkan. Yang belum terbaca (misalnya
 * mode keluaran perangkat) ditandai begitu dan tidak ditebak.
 */
@Composable
internal fun SonaviaSignalPathDialog(
    qualityLabel: String?,
    onDismiss: () -> Unit,
    format: NewFormatEntity? = null,
) {
    val ink = Color(0xFFE8EEF1)
    val muted = Color(0xFF8FA0AA)
    val accent = Color(0xFFFF6A45)
    val border = Color(0xFF223038)
    val codec = format?.codecs?.takeIf { it.isNotBlank() }?.uppercase()
    val container =
        format
            ?.mimeType
            ?.substringBefore(';')
            ?.substringAfter('/')
            ?.takeIf { it.isNotBlank() }
            ?.uppercase()
    val lossless = codec?.let { it.contains("FLAC") || it.contains("ALAC") || it.contains("PCM") }
    val classification =
        when (lossless) {
            true -> "Lossless"
            false -> "Terkompresi (lossy)"
            null -> "belum terbaca"
        }
    val steps =
        listOf(
            SignalStep("Sumber", listOf("YouTube Music" to null), true),
            SignalStep(
                "Format diterima",
                listOf(
                    "Wadah" to container,
                    "Codec" to codec,
                    "Bitrate" to format?.bitrate?.takeIf { it > 0 }?.let { "${(it / 1000.0).roundToInt()} kbps" },
                    "Sample rate" to format?.sampleRate?.takeIf { it > 0 }?.let { it.toKhz() },
                    "Jenis" to classification,
                ),
                format != null,
            ),
            SignalStep(
                "Normalisasi",
                listOf(
                    "Loudness lagu" to format?.loudnessDb?.let { "${(it * 10).roundToInt() / 10.0} dB" },
                    "Ukuran berkas" to format?.contentLength?.takeIf { it > 0 }?.let { "${(it / 10_485.76).roundToInt() / 100.0} MB" },
                ),
                format != null,
            ),
            SignalStep(
                "Pemrosesan",
                listOf("Efek" to "mengikuti pengaturan equalizer, crossfade, dan normalisasi"),
                true,
            ),
            SignalStep(
                "Keluaran",
                listOf("Perangkat" to "perangkat audio aktif di sistem", "Mode" to null),
                false,
            ),
        )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121C22),
        title = {
            Column {
                Text("Jalur sinyal", color = ink, fontWeight = FontWeight.Bold)
                Text(
                    qualityLabel ?: "kualitas belum terbaca",
                    color = muted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                steps.forEachIndexed { index, step ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(24.dp)) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (step.known) accent else Color(0xFF34434B)),
                            )
                            if (index < steps.lastIndex) {
                                Box(modifier = Modifier.width(1.dp).height(if (step.rows.size > 1) 20.dp * step.rows.size else 34.dp).background(border))
                            }
                        }
                        Column(modifier = Modifier.padding(bottom = 14.dp)) {
                            Text("${index + 1}  ${step.name}", color = ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            step.rows.forEach { (label, value) ->
                                Row {
                                    Text(label, color = muted, fontSize = 12.sp, modifier = Modifier.width(92.dp))
                                    Text(
                                        value ?: "belum terbaca",
                                        color = if (value == null) Color(0xFF55646E) else ink,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0B1216),
                    border = BorderStroke(1.dp, border),
                ) {
                    Text(
                        "Mode bit-perfect dan USB DAC belum tersedia, jadi keluaran selalu lewat mixer sistem.",
                        color = muted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = accent) }
        },
    )
}

private class SignalStep(
    val name: String,
    val rows: List<Pair<String, String?>>,
    val known: Boolean,
)

// 48000 → "48 kHz", 44100 → "44.1 kHz".
private fun Int.toKhz(): String {
    val tenths = (this + 50) / 100
    return if (tenths % 10 == 0) "${tenths / 10} kHz" else "${tenths / 10}.${tenths % 10} kHz"
}
