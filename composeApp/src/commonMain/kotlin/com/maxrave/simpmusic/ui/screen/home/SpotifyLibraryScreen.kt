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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.navigation.destination.login.SpotifyLoginDestination
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.SpotifyLibraryViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Pustaka Spotify: playlist akun yang terhubung; ketuk satu untuk mengimpornya ke pustaka lokal. */
@Composable
fun SpotifyLibraryScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: SpotifyLibraryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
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
        state.importing?.let {
            Text("Mengimpor \"$it\"", style = typo().titleSmall, modifier = Modifier.padding(top = 8.dp))
            Text(state.progress.orEmpty(), style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (state.fromCache) {
            Text("Daftar tersimpan", style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            OutlinedButton(onClick = { viewModel.load() }, modifier = Modifier.padding(vertical = 4.dp)) { Text("Perbarui dari Spotify") }
        }
        state.resultMessage?.let {
            Text(it, style = typo().bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
        }
        when {
            state.loading -> Text(state.progress ?: "Memuat playlist…", style = typo().bodyMedium, modifier = Modifier.padding(top = 16.dp))

            !state.connected -> {
                Spacer(Modifier.height(16.dp))
                Text("Spotify belum terhubung", style = typo().titleMedium)
                Text(
                    "Hubungkan akun Spotify untuk melihat playlist Anda di sini dan mengimpornya ke Sonavia.",
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                Button(
 colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
onClick = { navController.navigate(SpotifyLoginDestination) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Hubungkan Spotify", color = LocalContentColor.current)
                }
            }

            state.error != null -> {
                Spacer(Modifier.height(16.dp))
                Text(state.error.orEmpty(), style = typo().bodyMedium, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { viewModel.load() }, modifier = Modifier.padding(top = 12.dp)) { Text("Coba lagi") }
            }

            else ->
                LazyColumn(
                    contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.playlists, key = { it.id }) { p ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = state.importing == null) { viewModel.importPlaylist(p) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (p.imageUrl != null) {
                                    AsyncImage(p.imageUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                } else {
                                    SonaviaIcon(if (p.id == "liked") SonaviaIcons.Heart else SonaviaIcons.Note, null, size = 24.dp)
                                }
                            }
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(p.name, style = typo().bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sub = listOfNotNull(p.owner, p.trackCount?.let { "$it lagu" }).joinToString(" · ")
                                if (sub.isNotEmpty()) {
                                    Text(sub, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            SonaviaIcon(SonaviaIcons.Import, "Impor", size = 20.dp)
                        }
                    }
                }
        }
    }
}
