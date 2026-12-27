package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.data.account.ProfileVisibility
import com.maxrave.simpmusic.data.account.PublicSong
import com.maxrave.simpmusic.data.account.SonaviaProfile
import com.maxrave.simpmusic.ui.component.PlaceholderArt
import com.maxrave.simpmusic.ui.component.SettingHubCard
import com.maxrave.simpmusic.ui.component.SettingHubRow
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedAvatar
import com.maxrave.simpmusic.ui.component.SonaviaIcons

/**
 * Data sintetis khusus screenshot CI. Route ini tidak dipakai aplikasi normal dan tidak menulis
 * data contoh ke DataStore, riwayat dengar, atau Firestore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonaviaProfileCiPreview(kind: String) {
    val colors = MaterialTheme.colorScheme
    val profile = SonaviaProfile(
        displayName = "Nama Tampilan",
        username = "namapengguna",
        avatarStyle = 2,
        joinedAt = 1796083200000L,
        public = true,
        show = ProfileVisibility(true, true, true, true),
        streakDays = 0,
        minutes30d = 0,
        plays30d = 0,
        topSongs = listOf(PublicSong("Judul Lagu", "Nama Artis")),
        topArtists = listOf("Nama Artis"),
    )
    if (kind.startsWith("account-hub")) {
        Column(Modifier.fillMaxSize().background(colors.background).padding(20.dp)) {
            SettingHubCard {
                if (kind == "account-hub-in") {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        SonaviaGeneratedAvatar(profile.username, profile.displayName, profile.avatarStyle, size = 44.dp)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(profile.displayName, color = colors.onSurface)
                            Text("@${profile.username}", color = colors.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Text("›", color = colors.onSurfaceVariant, fontSize = 24.sp)
                    }
                    SettingHubRow(SonaviaIcons.Download, "Cadangkan sekarang", "belum pernah") {}
                    SettingHubRow(SonaviaIcons.Import, "Pulihkan dari akun", "Pulihkan pustaka perangkat ini") {}
                } else {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceContainerHighest),
                            contentAlignment = Alignment.Center,
                        ) {
                            SonaviaGeneratedAvatar("", "Pendengar Sonavia", 0, size = 34.dp)
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text("Masuk atau buat akun", color = colors.onSurface)
                            Text("Masuk untuk mengatur profil dan cadangan", color = colors.onSurfaceVariant, fontSize = 12.sp)
                        }
                        PreviewGoldButton("Masuk")
                    }
                }
            }
        }
        return
    }
    if (kind == "public-profile-off") {
        Column(Modifier.fillMaxSize().background(colors.background)) {
            CenterAlignedTopAppBar(
                title = { Text("Profil Publik", fontFamily = FontFamily.Serif, fontSize = 24.sp) },
                navigationIcon = { TextButton(onClick = {}) { Text("‹", fontSize = 28.sp) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onBackground),
            )
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Profil publikmu mati", fontFamily = FontFamily.Serif, fontSize = 24.sp, color = colors.onSurface)
            Text("Nyalakan di Profil untuk membagikan statistik", color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            PreviewGoldButton("Buka pengaturan profil")
            Text("Nyalakan statistik di Profil dulu", color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 20.dp))
            listOf("Rangkaian harian", "Waktu dengar", "Lagu andalan", "Artis andalan").forEach {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(it, Modifier.weight(1f), color = colors.onSurfaceVariant)
                    Switch(checked = false, onCheckedChange = {}, enabled = false)
                }
            }
            }
        }
        return
    }
    Column(Modifier.fillMaxSize().background(colors.background)) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    if (kind == "public-profile-on") "Profil Publik" else "Profil",
                    fontFamily = FontFamily.Serif,
                    fontSize = 25.sp,
                )
            },
            navigationIcon = { TextButton(onClick = {}) { Text("‹", fontSize = 28.sp) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onBackground),
        )
        if (kind == "public-profile-on") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PRATINJAU: BEGINI ORANG LAIN MELIHATNYA", color = colors.primary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                SonaviaGeneratedAvatar(profile.username, profile.displayName, profile.avatarStyle, size = 104.dp)
                Text(profile.displayName, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("@${profile.username}", color = colors.onSurfaceVariant)
                Text("Bergabung Desember 2026", color = colors.onSurfaceVariant, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                PreviewPanel("RANGKAIAN HARIAN") { Text("00 hari", color = colors.onSurface, fontFamily = FontFamily.Monospace) }
                PreviewPanel("SEBULAN TERAKHIR") {
                    Text("Waktu dengar     000 menit", color = colors.onSurface)
                    Text("Diputar          000 kali", color = colors.onSurface)
                }
                PreviewPanel("LAGU ANDALAN") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlaceholderArt("Judul Lagu", Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("Judul Lagu", color = colors.onSurface)
                            Text("Nama Artis", color = colors.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }
                }
                PreviewPanel("ARTIS ANDALAN") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SonaviaGeneratedAvatar("namaartis", "Nama Artis", 0, size = 48.dp)
                        Text("Nama Artis", color = colors.onSurface)
                    }
                }
                PreviewPanel("YANG TAMPIL") {
                    listOf("Rangkaian harian", "Waktu dengar", "Lagu andalan", "Artis andalan").forEach {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(it, Modifier.weight(1f), color = colors.onSurface)
                            Switch(checked = true, onCheckedChange = {})
                        }
                    }
                }
                PreviewGoldButton("Bagikan profil")
                Text("Hanya yang kamu nyalakan yang terlihat. Riwayat lengkapmu tetap di perangkat.", color = colors.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SonaviaGeneratedAvatar(profile.username, profile.displayName, profile.avatarStyle, size = 124.dp)
                OutlinedButton(onClick = {}) { Text("Ganti avatar", color = colors.primary) }
                Text(profile.displayName, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("@${profile.username}", color = colors.onSurfaceVariant)
                Text("nama@contoh.id", color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                PreviewPanel("PROFIL") {
                    Text("Nama tampilan                         Nama Tampilan", color = colors.onSurface)
                    Text("Nama pengguna                       @namapengguna", color = colors.onSurface)
                }
                PreviewPanel("PRIVASI") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Tampilkan statistik di profil publik", Modifier.weight(1f), color = colors.onSurface)
                        Switch(checked = false, onCheckedChange = {})
                    }
                    Text("Tidak ada yang terlihat orang lain sebelum kamu menyalakannya.", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    Text("Lihat profil publik     ›", color = colors.onSurface)
                }
                PreviewPanel("AKUN") {
                    Text("Keluar", color = colors.error)
                    Text("Hapus akun", color = colors.error)
                }
            }
        }
    }
    when (kind) {
        "profile-avatar" -> ModalBottomSheet(onDismissRequest = {}) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pilih avatar", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    (0..5).forEach { style ->
                        Box(Modifier.border(if (style == 2) 3.dp else 1.dp, if (style == 2) colors.primary else colors.outlineVariant, CircleShape).clickable {}) {
                            SonaviaGeneratedAvatar(profile.username, profile.displayName, style, size = 48.dp)
                        }
                    }
                }
                PreviewGoldButton("Simpan")
                Spacer(Modifier.height(20.dp))
            }
        }
        "profile-username" -> ModalBottomSheet(onDismissRequest = {}) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Nama pengguna", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                OutlinedTextField("namapengguna", {}, modifier = Modifier.fillMaxWidth(), prefix = { Text("@") }, singleLine = true)
                Text("Tersedia", color = colors.primary)
                Text("3 sampai 20 karakter: huruf kecil, angka, titik, garis bawah", color = colors.onSurfaceVariant, fontSize = 12.sp)
                PreviewGoldButton("Simpan")
                Spacer(Modifier.height(18.dp))
            }
        }
        "profile-delete" -> ModalBottomSheet(onDismissRequest = {}) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Hapus akun Sonavia?", fontFamily = FontFamily.Serif, fontSize = 24.sp)
                Text("Cadangan di awan dan akunmu dihapus permanen. Lagu dan playlist di perangkat ini tetap ada.", color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                OutlinedTextField("", {}, modifier = Modifier.fillMaxWidth(), label = { Text("Masukkan kata sandi") }, visualTransformation = PasswordVisualTransformation(), trailingIcon = { TextButton(onClick = {}) { Text("Lihat") } }, singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Batal") }
                    PreviewGoldButton("Hapus permanen", Modifier.weight(1f), enabled = false)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun PreviewPanel(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        content()
    }
}

@Composable
private fun PreviewGoldButton(label: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = {}, enabled = enabled, modifier = modifier, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), shape = CircleShape) {
        Text(label, color = LocalContentColor.current)
    }
}
