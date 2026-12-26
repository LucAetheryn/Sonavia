package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.domain.data.entities.NewFormatEntity
import com.maxrave.domain.data.player.AudioOutput
import com.maxrave.domain.data.player.AudioOutputKind
import kotlin.math.roundToInt

/**
 * Jalur Sinyal reports stream metadata and the output route confirmed by the active backend.
 * Missing platform data is shown as unknown; it is never inferred from the device model.
 */
@Composable
internal fun SonaviaSignalPathDialog(
    qualityLabel: String?,
    onDismiss: () -> Unit,
    format: NewFormatEntity? = null,
    audioOutputs: List<AudioOutput> = emptyList(),
    activeAudioOutput: AudioOutput? = null,
) {
    val colors = MaterialTheme.colorScheme
    val codec = format?.codecs?.takeIf { it.isNotBlank() }?.uppercase()
    val container =
        format?.mimeType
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
    val confirmedOutput = activeAudioOutput ?: audioOutputs.firstOrNull { it.isActive }
    val outputKind =
        when (confirmedOutput?.kind) {
            AudioOutputKind.DEVICE_SPEAKER -> "Speaker perangkat"
            AudioOutputKind.WIRED -> "Kabel"
            AudioOutputKind.BLUETOOTH -> "Bluetooth"
            AudioOutputKind.USB -> "USB / DAC"
            AudioOutputKind.HDMI -> "HDMI"
            AudioOutputKind.OTHER -> "Perangkat audio lain"
            null -> null
        }
    val steps =
        listOf(
            SignalStep(
                "Sumber",
                listOf("Stream" to if (format != null) "format diterima pemutar" else null),
                format != null,
            ),
            SignalStep(
                "Format diterima",
                listOf(
                    "Wadah" to container,
                    "Codec" to codec,
                    "Bitrate" to format?.bitrate?.takeIf { it > 0 }?.let { "${(it / 1000.0).roundToInt()} kbps" },
                    "Sample rate" to format?.sampleRate?.takeIf { it > 0 }?.let { it.toKhz() },
                    "Jenis" to if (lossless == null) null else classification,
                ),
                format != null,
            ),
            SignalStep(
                "Pemrosesan",
                listOf("Rantai audio" to "diproses oleh backend pemutar; status efek mengikuti setelan"),
                true,
            ),
            SignalStep(
                "Keluaran aktif",
                listOf(
                    "Perangkat" to confirmedOutput?.name?.takeIf { it.isNotBlank() },
                    "Jenis" to outputKind,
                    "Sample rate masuk AudioTrack" to confirmedOutput?.audioTrackSampleRateHz?.let { it.toKhz() },
                    "Format masuk AudioTrack" to confirmedOutput?.audioTrackEncoding,
                    "Bit depth masuk AudioTrack" to confirmedOutput?.audioTrackBitDepth?.let { "$it-bit" },
                    "Kanal masuk AudioTrack" to confirmedOutput?.audioTrackChannelCount?.let { it.toString() },
                    "Format sink / DAC" to "Tidak diekspos Android pada jalur ini",
                ),
                confirmedOutput != null,
            ),
        )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Column {
                Text("Jalur sinyal", color = colors.onSurface)
                Text(
                    qualityLabel ?: "Kualitas stream belum terbaca",
                    color = colors.onSurfaceVariant,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                steps.forEachIndexed { index, step ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(24.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (step.known) colors.primary else colors.outlineVariant),
                            )
                            if (index < steps.lastIndex) {
                                Box(
                                    modifier =
                                        Modifier
                                            .width(1.dp)
                                            .height(if (step.rows.size > 1) 20.dp * step.rows.size else 34.dp)
                                            .background(colors.outlineVariant),
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(bottom = 14.dp)) {
                            Text(
                                "${index + 1}  ${step.name}",
                                color = colors.onSurface,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(4.dp))
                            step.rows.forEach { (label, value) ->
                                Row {
                                    Text(
                                        label,
                                        color = colors.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        modifier = Modifier.width(92.dp),
                                    )
                                    Text(
                                        value ?: "belum dilaporkan",
                                        color = if (value == null) colors.onSurfaceVariant else colors.onSurface,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    Text(
                        "Nilai AudioTrack adalah format yang diserahkan aplikasi ke Android, bukan bukti format fisik DAC. Android tidak melaporkan hasil mixer/resampler untuk jalur umum ini; bit-perfect tetap belum terverifikasi.",
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = colors.primary)
            }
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
