package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.navigation.destination.login.SpotifyLoginDestination
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SpotifyLibraryViewModel
import com.maxrave.simpmusic.viewModel.SpotifyPlaylistItem
import org.koin.compose.viewmodel.koinViewModel

/** Pustaka Spotify dengan konfirmasi impor, progres, dan hasil yang mengikuti tema Sonavia. */
@Composable
fun SpotifyLibraryScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: SpotifyLibraryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var selectedPlaylist by remember { mutableStateOf<SpotifyPlaylistItem?>(null) }
    var showResult by remember { mutableStateOf(false) }

    LaunchedEffect(state.resultMessage) {
        showResult = state.resultMessage != null
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = innerPadding.calculateTopPadding())
            .padding(horizontal = 20.dp),
    ) {
        SettingTopBar(
            onBack = { navController.navigateUp() },
            windowInsets = WindowInsets(0),
            title = "Spotify",
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    SonaviaIcon(SonaviaIcons.Import, "Spotify", size = 22.dp)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Pindahkan playlist", style = typo().titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Salin playlist Spotify ke pustaka lokal Sonavia.",
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (state.fromCache) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Menampilkan daftar tersimpan", style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { viewModel.load() }, enabled = !state.loading && state.importing == null) {
                    Text("Perbarui")
                }
            }
        }

        state.resultMessage?.takeIf { !showResult }?.let {
            Text(it, style = typo().bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        }

        when {
            state.loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Text(
                        state.progress ?: "Memuat playlist Spotify…",
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 14.dp),
                    )
                }
            }

            !state.connected -> {
                Spacer(Modifier.height(12.dp))
                Text("Spotify belum terhubung", style = typo().titleMedium)
                Text(
                    state.error ?: "Hubungkan akun Spotify untuk melihat playlist dan mengimpornya ke Sonavia.",
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                Button(
                    onClick = { navController.navigate(SpotifyLoginDestination) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text("Hubungkan Spotify", color = LocalContentColor.current)
                }
            }

            state.error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Playlist belum dapat dimuat", style = typo().titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        Text(state.error.orEmpty(), style = typo().bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(top = 6.dp))
                        OutlinedButton(onClick = { viewModel.load() }, modifier = Modifier.padding(top = 12.dp)) {
                            Text("Coba lagi")
                        }
                    }
                }
            }

            else -> {
                Text("PLAYLIST ANDA", style = typo().labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.playlists, key = { it.id }) { playlist ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = state.importing == null) {
                                selectedPlaylist = playlist
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier.size(58.dp).clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (playlist.imageUrl != null) {
                                        AsyncImage(
                                            model = playlist.imageUrl,
                                            contentDescription = "Sampul ${playlist.name}",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                        )
                                    } else {
                                        SonaviaIcon(
                                            if (playlist.id == "liked") SonaviaIcons.Heart else SonaviaIcons.Note,
                                            null,
                                            size = 24.dp,
                                        )
                                    }
                                }
                                Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                                    Text(playlist.name, style = typo().bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val subtitle = listOfNotNull(playlist.owner, playlist.trackCount?.let { "$it lagu" }).joinToString(" · ")
                                    if (subtitle.isNotEmpty()) {
                                        Text(subtitle, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                                SonaviaIcon(SonaviaIcons.Import, "Pilih playlist", size = 20.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPlaylist?.let { playlist ->
        AlertDialog(
            onDismissRequest = { selectedPlaylist = null },
            title = { Text("Impor playlist?") },
            text = {
                Column {
                    Text(playlist.name, style = typo().titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        buildString {
                            append("Playlist ini akan dicocokkan dengan katalog Sonavia dan disimpan sebagai playlist lokal.")
                            playlist.trackCount?.let { append("\n\nSekitar $it lagu akan diproses.") }
                        },
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.importPlaylist(playlist)
                        selectedPlaylist = null
                    },
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Impor playlist", color = LocalContentColor.current) }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlaylist = null }) { Text("Batal") }
            },
            shape = RoundedCornerShape(24.dp),
        )
    }

    if (state.importing != null) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Mengimpor playlist") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator()
                    Text(state.importing.orEmpty(), style = typo().titleSmall, modifier = Modifier.padding(top = 14.dp))
                    Text(
                        state.progress ?: "Sedang memproses lagu…",
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        "Jangan tutup aplikasi sampai proses selesai.",
                        style = typo().labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            },
            confirmButton = {},
            shape = RoundedCornerShape(24.dp),
        )
    }

    if (showResult && state.resultMessage != null) {
        val failed = state.resultMessage!!.startsWith("Gagal:")
        AlertDialog(
            onDismissRequest = { showResult = false },
            title = { Text(if (failed) "Impor belum berhasil" else "Impor selesai") },
            text = {
                Text(
                    state.resultMessage.orEmpty(),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = { showResult = false }) { Text("Tutup") }
            },
            shape = RoundedCornerShape(24.dp),
        )
    }
}
