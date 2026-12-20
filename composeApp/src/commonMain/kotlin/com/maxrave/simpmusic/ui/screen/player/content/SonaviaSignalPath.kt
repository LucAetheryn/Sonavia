package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Signal Path Inspector (versi awal): menjelaskan jalur suara lagu yang sedang diputar.
 * Hanya menampilkan angka yang benar-benar diketahui dari format yang diterima pemutar;
 * langkah yang datanya belum tersedia ditandai "belum terbaca" dan tidak ditebak.
 */
@Composable
internal fun SonaviaSignalPathDialog(
    qualityLabel: String?,
    onDismiss: () -> Unit,
) {
    val ink = Color(0xFFE8EEF1)
    val muted = Color(0xFF8FA0AA)
    val accent = Color(0xFFFF6A45)
    val steps =
        listOf(
            Triple("1", "Sumber", "YouTube Music"),
            Triple("2", "Format diterima", qualityLabel ?: "belum terbaca"),
            Triple("3", "Pemrosesan", "sesuai pengaturan equalizer, crossfade, dan normalisasi"),
            Triple("4", "Keluaran", "perangkat audio aktif (nama dan mode belum terbaca)"),
        )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121C22),
        title = { Text("Jalur sinyal", color = ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                steps.forEach { (number, name, detail) ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            number,
                            color = accent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(name, color = ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(detail, color = muted, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "Versi awal. Penampil lengkap (decoder, sample rate keluaran, mode bit-perfect) menyusul bersama dukungan USB DAC.",
                    color = muted,
                    fontSize = 11.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = accent) }
        },
    )
}
