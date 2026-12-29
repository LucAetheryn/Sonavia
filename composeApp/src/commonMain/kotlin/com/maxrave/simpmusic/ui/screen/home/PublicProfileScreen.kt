package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.data.account.ProfileVisibility
import com.maxrave.simpmusic.data.account.SonaviaProfile
import com.maxrave.simpmusic.ui.component.PlaceholderArt
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedAvatar
import com.maxrave.simpmusic.ui.component.SonaviaAvatar
import com.maxrave.simpmusic.ui.component.SonaviaCover
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.component.ShareImageSheet
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileEditDestination
import com.maxrave.simpmusic.viewModel.SonaviaProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    navController: NavController,
    viewModel: SonaviaProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val profile = state.profile
    var share by remember { mutableStateOf(false) }
    LaunchedEffect(state.email) { if (state.email != null) viewModel.openProfile() }
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(width = 36.dp, height = 4.dp).clip(CircleShape).background(colors.outlineVariant))
        }
        CenterAlignedTopAppBar(
            title = { Text("Profil Publik", fontFamily = FontFamily.Serif, fontSize = 24.sp) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Kembali", tint = colors.onSurface, modifier = Modifier.size(22.dp)) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onBackground),
        )
        if (profile == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.message ?: "Memuat profil…", color = colors.onSurfaceVariant) }
        } else if (!profile.public) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Profil publikmu mati", fontFamily = FontFamily.Serif, fontSize = 24.sp, color = colors.onSurface)
                Text("Nyalakan di Profil untuk membagikan statistik", color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                Button(onClick = { navController.navigate(ProfileEditDestination) }, colors = ButtonDefaults.buttonColors(containerColor = colors.primary)) {
                    Text("Buka pengaturan profil", color = LocalContentColor.current)
                }
                PublicProfilePanel("YANG TAMPIL") {
                    Text("Nyalakan statistik di Profil dulu", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    PublicProfileToggle("Rangkaian harian", false, enabled = false) {}
                    PublicProfileToggle("Waktu dengar", false, enabled = false) {}
                    PublicProfileToggle("Lagu andalan", false, enabled = false) {}
                    PublicProfileToggle("Artis andalan", false, enabled = false) {}
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.clip(CircleShape).border(1.dp, colors.primary.copy(alpha = .72f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Pratinjau: begini orang lain melihatnya", color = colors.primary, style = MaterialTheme.typography.labelSmall)
                }
                Box(Modifier.fillMaxWidth().height(210.dp)) {
                    SonaviaCover(state.uid, profile.coverStyle ?: profile.avatarStyle, 160.dp, modifier = Modifier.align(Alignment.TopCenter))
                    Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                        SonaviaAvatar(state.uid, profile.username, profile.displayName, profile.avatarStyle, size = 96.dp)
                        Text(profile.displayName, color = colors.onSurface, fontSize = 24.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                        Text("@${profile.username}", color = colors.onSurfaceVariant)
                    }
                }
                Text(com.maxrave.simpmusic.data.account.SonaviaProfileRules.joinedMonthYear(profile.joinedAt), color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                if (profile.show.streak) PublicProfilePanel("RANGKAIAN HARIAN") {
                    Text(profile.streakDays?.let { "$it hari" } ?: "Belum cukup data", fontFamily = FontFamily.Monospace, fontSize = 20.sp, color = colors.onSurface)
                }
                if (profile.show.minutes) PublicProfilePanel("SEBULAN TERAKHIR") {
                    PublicProfileValue("Waktu dengar", profile.minutes30d?.let { "$it menit" } ?: "Belum cukup data")
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant.copy(alpha = .7f)))
                    PublicProfileValue("Diputar", profile.plays30d?.let { "$it kali" } ?: "Belum cukup data")
                }
                if (profile.show.topSongs) PublicProfilePanel("LAGU ANDALAN") {
                    if (profile.topSongs.isEmpty()) Text("Belum cukup data", color = colors.onSurfaceVariant)
                    profile.topSongs.take(5).forEachIndexed { index, song ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text((index + 1).toString(), color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace)
                            if (song.thumbnail != null) {
                                AsyncImage(model = song.thumbnail, contentDescription = song.title, contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                            } else PlaceholderArt(song.title, Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = colors.onSurface, maxLines = 2)
                                Text(song.artist, color = colors.onSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (profile.show.topArtists) PublicProfilePanel("ARTIS ANDALAN") {
                    if (profile.topArtists.isEmpty()) Text("Belum cukup data", color = colors.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        profile.topArtists.take(5).forEachIndexed { artistIndex, artist ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                val artistImage = profile.topArtistImages.getOrNull(artistIndex)?.takeIf { it.isNotBlank() }
                                if (artistImage != null) {
                                    AsyncImage(model = artistImage, contentDescription = artist, contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(48.dp).clip(CircleShape).border(1.dp, colors.primary.copy(alpha = .6f), CircleShape))
                                } else SonaviaGeneratedAvatar(artist, artist, 0, size = 48.dp)
                                Text(artist, color = colors.onSurfaceVariant, fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                PublicProfilePanel("YANG TAMPIL") {
                    if (!profile.public) Text("Nyalakan statistik di Profil dulu", color = colors.onSurfaceVariant)
                    PublicProfileToggle("Rangkaian harian", profile.show.streak, enabled = !state.busy) { viewModel.setVisibility(profile.show.copy(streak = it)) }
                    PublicProfileToggle("Waktu dengar", profile.show.minutes, enabled = !state.busy) { viewModel.setVisibility(profile.show.copy(minutes = it)) }
                    PublicProfileToggle("Lagu andalan", profile.show.topSongs, enabled = !state.busy) { viewModel.setVisibility(profile.show.copy(topSongs = it)) }
                    PublicProfileToggle("Artis andalan", profile.show.topArtists, enabled = !state.busy) { viewModel.setVisibility(profile.show.copy(topArtists = it)) }
                }
                state.message?.let {
                    Text(it, color = if (state.isError) colors.error else colors.primary, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
                Button(onClick = { share = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = colors.primary), shape = CircleShape) {
                    Text("Bagikan profil", color = LocalContentColor.current)
                }
                Text("Hanya yang kamu nyalakan yang terlihat. Riwayat lengkapmu tetap di perangkat.", color = colors.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
    if (share && profile != null) {
        ShareImageSheet(
            title = "Bagikan profil",
            seedColor = colors.primary,
            fileNamePrefix = "sonavia-profile",
            onDismiss = { share = false },
            shareText = "@${profile.username} di Sonavia",
            image = { capture ->
                ProfileShareCard(profile, capture, state.uid)
            },
        )
    }
}

@Composable
private fun PublicProfilePanel(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        content()
    }
}

@Composable
private fun PublicProfileValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
        Text(value, Modifier.widthIn(max = 148.dp), color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace, fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
    }
}

@Composable
private fun PublicProfileToggle(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun ProfileShareCard(profile: SonaviaProfile, modifier: Modifier = Modifier, uid: String? = null) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.width(320.dp).clip(RoundedCornerShape(26.dp)).background(colors.surfaceContainerLow)
        .border(1.dp, colors.primary, RoundedCornerShape(26.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SONAVIA", color = colors.primary, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        SonaviaCover(uid, profile.coverStyle ?: profile.avatarStyle, 112.dp)
        SonaviaAvatar(uid, profile.username, profile.displayName, profile.avatarStyle, size = 92.dp)
        Text(profile.displayName, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("@${profile.username}", color = colors.onSurfaceVariant)
        if (profile.show.streak) Text("Rangkaian: ${profile.streakDays ?: "—"} hari", color = colors.onSurface)
        if (profile.show.minutes) Text("Waktu dengar: ${profile.minutes30d ?: "—"} menit", color = colors.onSurface)
        if (profile.show.topSongs && profile.topSongs.isNotEmpty()) Text("Lagu: ${profile.topSongs.first().title}", color = colors.onSurface)
        if (profile.show.topArtists && profile.topArtists.isNotEmpty()) Text("Artis: ${profile.topArtists.first()}", color = colors.onSurface)
    }
}
