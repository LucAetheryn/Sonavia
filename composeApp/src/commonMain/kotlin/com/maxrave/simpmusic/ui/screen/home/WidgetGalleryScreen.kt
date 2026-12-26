package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.component.PlaceholderArt

@Composable
fun WidgetGalleryScreen(navController: NavController) {
    var showInstructions by remember { mutableStateOf(false) }
    WidgetGalleryContent(
        onBack = { navController.navigateUp() },
        onShowInstructions = { showInstructions = true },
    )
    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            title = { Text("Tambahkan widget Sonavia", fontFamily = FontFamily.Serif) },
            text = {
                Text("Tahan area kosong di layar beranda, pilih Widget, cari Sonavia, lalu seret ukuran widget yang kamu inginkan ke layar.")
            },
            confirmButton = {
                TextButton(onClick = { showInstructions = false }) {
                    Text("Mengerti", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
fun WidgetGalleryPreview() {
    WidgetGalleryContent(onBack = {}, onShowInstructions = {})
}

@Composable
private fun WidgetGalleryContent(onBack: () -> Unit, onShowInstructions: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(colors.surface)
                    .border(1.dp, colors.primary.copy(alpha = 0.7f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Text("‹", color = colors.primary, fontSize = 28.sp) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Widget", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 30.sp)
                Text("Tambahkan Sonavia ke layar beranda kamu.", color = colors.onSurfaceVariant, fontSize = 12.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WidgetPreviewCard("Pemutar kompak · 2×1", Modifier.weight(1f)) { CompactWidgetPreview() }
            WidgetPreviewCard("Pemutar lebar · 4×1", Modifier.weight(1f)) { WideWidgetPreview() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WidgetPreviewCard("Sampul besar · 2×2", Modifier.weight(1f)) { SquareWidgetPreview() }
            WidgetPreviewCard("Favorit", Modifier.weight(1f)) { FavoritesWidgetPreview() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WidgetPreviewCard("Insights", Modifier.weight(1f)) { InsightsWidgetPreview() }
            WidgetPreviewCard("Playlist", Modifier.weight(1f)) { PlaylistsWidgetPreview() }
        }

        Box(
            Modifier.fillMaxWidth().clip(CircleShape)
                .border(1.dp, colors.primary.copy(alpha = 0.75f), CircleShape)
                .clickable(onClick = onShowInstructions)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Lihat semua widget", color = colors.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(36.dp))
    }
}

@Composable
private fun WidgetPreviewCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 13.sp, maxLines = 1)
        content()
    }
}

@Composable
private fun CompactWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(9.dp))) { PlaceholderArt("kompak") }
        Column(Modifier.weight(1f)) {
            Text("Judul lagu", color = c.onSurface, fontSize = 11.sp, maxLines = 1)
            Text("Nama artis", color = c.onSurfaceVariant, fontSize = 9.sp, maxLines = 1)
        }
        Text("Ⅱ  ▶", color = c.primary, fontSize = 13.sp)
    }
}

@Composable
private fun WideWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(8.dp))) { PlaceholderArt("lebar") }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Judul lagu", color = c.onSurface, fontSize = 10.sp, maxLines = 1)
            Text("Nama artis", color = c.onSurfaceVariant, fontSize = 9.sp)
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(c.outlineVariant)) {
                Box(Modifier.fillMaxWidth(0.42f).height(3.dp).background(c.primary))
            }
        }
        Text("◀  Ⅱ  ▶", color = c.primary, fontSize = 11.sp)
    }
}

@Composable
private fun SquareWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))) { PlaceholderArt("sampul") }
        Text("Judul lagu", color = c.onSurface, fontSize = 11.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Nama artis", color = c.onSurfaceVariant, fontSize = 9.sp, modifier = Modifier.weight(1f))
            Text("▶", color = c.primary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun FavoritesWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("♥", color = c.primary, fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text("Favorit", color = c.onSurface, fontFamily = FontFamily.Serif, fontSize = 13.sp)
        }
        repeat(3) { i ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("0${i + 1}", color = c.primary, fontSize = 9.sp)
                Spacer(Modifier.width(5.dp))
                Column(Modifier.weight(1f)) {
                    Text("Judul lagu", color = c.onSurface, fontSize = 9.sp, maxLines = 1)
                    Text("Nama artis", color = c.onSurfaceVariant, fontSize = 8.sp)
                }
                Text("▶", color = c.primary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun InsightsWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("Wrapped / Insights", color = c.onSurface, fontFamily = FontFamily.Serif, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Putar", "Waktu", "Hari").forEach { label ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(c.surface).padding(5.dp)) {
                    Text("---", color = c.primary, fontFamily = FontFamily.Serif, fontSize = 13.sp)
                    Text(label, color = c.onSurfaceVariant, fontSize = 8.sp)
                }
            }
        }
        Text("Ringkasan mendengarkan", color = c.onSurfaceVariant, fontSize = 9.sp)
    }
}

@Composable
private fun PlaylistsWidgetPreview() {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surfaceContainerHigh).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("Playlist", color = c.onSurface, fontFamily = FontFamily.Serif, fontSize = 13.sp)
        repeat(3) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(26.dp).clip(RoundedCornerShape(6.dp))) { PlaceholderArt("playlist-$it") }
                Column(Modifier.weight(1f)) {
                    Text("Nama playlist", color = c.onSurface, fontSize = 9.sp, maxLines = 1)
                    Text("Daftar lagu", color = c.onSurfaceVariant, fontSize = 8.sp)
                }
                Text("▶", color = c.primary, fontSize = 10.sp)
            }
        }
    }
}
