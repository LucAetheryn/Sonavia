package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIconData
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.AccountDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileEditDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.PublicProfileDestination
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedAvatar
import com.maxrave.simpmusic.ui.component.SonaviaAvatar
import com.maxrave.simpmusic.ui.component.SonaviaCover
import com.maxrave.simpmusic.data.account.SonaviaProfileRules
import com.maxrave.simpmusic.ui.navigation.destination.home.InfoSonaviaDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ListenTogetherDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SpotifyLibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.viewModel.ProfileViewModel
import com.maxrave.simpmusic.viewModel.SonaviaProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Profil Sonavia. Nama dan foto mengikuti akun yang dipakai masuk; level dan rangkaian harian
 * dihitung lokal dari riwayat dengar. Tidak ada UID, leaderboard, atau paket berbayar.
 */
@Composable
fun ProfileScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val name by viewModel.accountName.collectAsStateWithLifecycle()
    val thumb by viewModel.accountThumbnail.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sonaviaProfileViewModel: SonaviaProfileViewModel = koinViewModel()
    val streakViewModel: com.maxrave.simpmusic.viewModel.StreakViewModel = koinViewModel()
    val streakStatus by streakViewModel.status.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) { streakViewModel.refresh() }
    val accountProfile by sonaviaProfileViewModel.state.collectAsStateWithLifecycle()
    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(accountProfile.email, currentEntry) {
        if (accountProfile.email != null) sonaviaProfileViewModel.loadExistingProfile()
    }
    val colors = MaterialTheme.colorScheme
    val Bg = colors.background
    val Card = colors.surfaceContainerLow
    val Border = colors.outlineVariant
    val Ink = colors.onSurface
    val Muted = colors.onSurfaceVariant
    val Accent = colors.primary
    val signedIn = name != null
    val sonaviaSignedIn = accountProfile.email != null
    val sonaviaDisplayName = accountProfile.profile?.displayName
        ?: accountProfile.email?.let(SonaviaProfileRules::displayNameFromEmail)
    val sonaviaUsername = accountProfile.profile?.username
        ?: accountProfile.email?.let(SonaviaProfileRules::usernameFromEmail)
    val dayLabels = listOf("S", "S", "R", "K", "J", "S", "M")

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg)
                .verticalScroll(rememberScrollState())
                .padding(bottom = innerPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (sonaviaSignedIn) {
            Box(Modifier.fillMaxWidth().height(208.dp + innerPadding.calculateTopPadding())) {
                SonaviaCover(accountProfile.uid, accountProfile.profile?.coverStyle ?: accountProfile.profile?.avatarStyle ?: 0, 160.dp + innerPadding.calculateTopPadding(),
                    modifier = Modifier.align(Alignment.TopCenter), revision = accountProfile.coverRevision)
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    SonaviaAvatar(accountProfile.uid, sonaviaUsername.orEmpty(), sonaviaDisplayName.orEmpty(), accountProfile.profile?.avatarStyle ?: 0, size = 96.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(sonaviaDisplayName.orEmpty(), color = Ink, fontSize = 26.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("@${sonaviaUsername.orEmpty()}", color = Muted, fontSize = 13.sp)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { navController.navigate(ProfileEditDestination) }, modifier = Modifier.weight(1f).fillMaxWidth().heightIn(min = 48.dp)) { Text("Ubah profil", maxLines = 1) }
                OutlinedButton(onClick = { navController.navigate(PublicProfileDestination) }, modifier = Modifier.weight(1f).fillMaxWidth().heightIn(min = 48.dp)) { Text("Profil publik", maxLines = 1) }
            }
        } else {
            Spacer(Modifier.height(innerPadding.calculateTopPadding()))
            Text("Masuk atau buat akun", color = Ink, fontSize = 24.sp, fontFamily = FontFamily.Serif, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp))
            Button(onClick = { navController.navigate(AccountDestination) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                Text("Masuk atau buat akun", color = colors.onPrimary)
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ProfileCard {
            Text("JALUR AKTIF", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            Text(
                if (signedIn) "Akun Sonavia terhubung" else "Mode tamu",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Text("Total ${state.totalMinutes} menit didengar", color = Muted, fontSize = 13.sp)
        }

        ProfileCard {
            Text("MINGGU INI", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("${state.weekMinutes} menit waktu dengar", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(state.weekTopSong ?: "Belum cukup data", color = if (state.weekTopSong == null) Muted else Ink, fontSize = 13.sp)
            Text(state.weekTopArtist ?: "Belum cukup data", color = if (state.weekTopArtist == null) Muted else Ink, fontSize = 13.sp)
        }
        ProfileCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("LEVEL PENDENGAR", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.height(4.dp))
                    Text("Level ${state.level}", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${state.minutesToNextLevel} menit lagi ke level berikutnya", color = Muted, fontSize = 12.sp)
                }
                Text(
                    "${(state.levelProgress * 100).toInt()}%",
                    color = Accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { state.levelProgress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = Accent,
                trackColor = Border,
            )
        }

        ProfileCard {
            Text("RANGKAIAN HARIAN", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(4.dp))
            Spacer(Modifier.height(8.dp))
            com.maxrave.simpmusic.ui.component.StreakCard(
                status = streakStatus,
                onRestore = streakViewModel::restore,
                ink = Ink,
                muted = Muted,
            )
            Spacer(Modifier.height(10.dp))
            Text("${state.activeDaysThisWeek}/7 hari aktif minggu ini", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                dayLabels.forEachIndexed { index, label ->
                    val done = state.weekDays[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier =
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (done) Accent else Bg)
                                    .border(1.5.dp, if (index == state.todayIndex) Accent else Border, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) Text("✓", color = Bg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(label, color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        ProfileCard {
            Text("JALAN PINTAS", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(4.dp))
            ProfileShortcut(SonaviaIcons.Profile, if (signedIn) "Akun Sonavia" else "Masuk atau buat akun", "Cadangkan dan pulihkan pustaka") {
                navController.navigate(AccountDestination)
            }
            ProfileShortcut(SonaviaIcons.Import, "Pustaka Spotify", "Salin playlist Spotify ke Sonavia") {
                navController.navigate(SpotifyLibraryDestination)
            }
            ProfileShortcut(SonaviaIcons.Together, "Dengarkan Bersama", "Satu lagu, satu posisi, bersama") {
                navController.navigate(ListenTogetherDestination)
            }
            ProfileShortcut(SonaviaIcons.Settings, "Setelan", "Pemutaran, tampilan, data, layanan") {
                navController.navigate(SettingsDestination)
            }
            ProfileShortcut(SonaviaIcons.Library, "Wrapped & statistik", "Riwayat dan ringkasan mendengarkan") {
                navController.navigate(WrappedDestination)
            }
            ProfileShortcut(SonaviaIcons.Note, "Info Sonavia", "Pembuat, lisensi, dan kredit") {
                navController.navigate(InfoSonaviaDestination)
            }
        }
        Spacer(Modifier.height(24.dp))
        }

    }
}

@Composable
private fun ProfileCard(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val Card = colors.surfaceContainerLow
    val Border = colors.outlineVariant
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Card)
                .border(1.dp, Border, RoundedCornerShape(20.dp))
                .padding(18.dp),
    ) {
        content()
    }
}

@Composable
private fun ProfileShortcut(
    icon: SonaviaIconData,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            SonaviaIcon(icon, contentDescription = null, size = 20.dp)
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        SonaviaIcon(SonaviaIcons.Chevron, contentDescription = null, size = 18.dp, modifier = Modifier.rotate(-90f))
    }
}
