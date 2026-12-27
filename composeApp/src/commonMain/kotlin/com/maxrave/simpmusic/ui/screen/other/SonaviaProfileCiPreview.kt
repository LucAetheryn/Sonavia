package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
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
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedCover
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIconData
import com.maxrave.simpmusic.ui.component.SonaviaIconLayer
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew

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
        topSongs = (1..5).map { PublicSong("Judul Lagu $it", "Nama Artis $it") },
        topArtists = (1..5).map { "Nama Artis $it" },
    )
    if (kind == "profile-cover-sheet") {
        ModalBottomSheet(onDismissRequest = {}) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Sampul", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                Box(Modifier.fillMaxWidth().aspectRatio(3f).height(120.dp).clip(RoundedCornerShape(16.dp))) {
                    SonaviaGeneratedCover(2, Modifier.fillMaxSize(), 120.dp)
                }
                OutlinedButton(onClick = {}) { Text("Pilih dari album") }
                (0..5).chunked(3).forEach { styles -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    styles.forEach { style -> Box(Modifier.weight(1f)) { SonaviaGeneratedCover(style, Modifier, 56.dp) } }
                } }
                TextButton(onClick = {}) { Text("Hapus sampul", color = colors.error) }
                PreviewGoldButton("Simpan sampul")
            }
        }
        return
    }
    if (kind == "profile-kamu-in" || kind == "profile-kamu-cover-photo" || kind == "profile-kamu-out") {
        val signedIn = kind != "profile-kamu-out"
        Column(Modifier.fillMaxSize().background(colors.background).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (signedIn) {
                Box(Modifier.fillMaxWidth().height(224.dp)) {
                    SonaviaGeneratedCover(2, Modifier.fillMaxWidth().height(160.dp))
                    if (kind == "profile-kamu-cover-photo") Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                        drawRect(Brush.linearGradient(listOf(Color(0xFF8B765B), Color(0xFFF1E6D2), Color(0xFF6D5140))))
                        repeat(5) { drawLine(Color.White.copy(alpha = .28f), Offset(0f, size.height * (.2f + it * .16f)), Offset(size.width, size.height * (.16f + it * .16f)), 2.dp.toPx()) }
                    }
                    Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                        SonaviaGeneratedAvatar(profile.username, profile.displayName, profile.avatarStyle, size = 96.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(profile.displayName, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 25.sp)
                        Text("@${profile.username}", color = colors.onSurfaceVariant)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PreviewGoldButton("Ubah profil", Modifier.weight(1f).fillMaxWidth().height(48.dp))
                    PreviewGoldButton("Profil publik", Modifier.weight(1f).fillMaxWidth().height(48.dp))
                }
            } else {
                Spacer(Modifier.height(32.dp))
                Text("Masuk atau buat akun", color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 24.sp)
                PreviewGoldButton("Masuk atau buat akun")
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PreviewPanel("JALUR AKTIF") { Text("Mode tamu", color = colors.onSurface) }
                PreviewPanel("LEVEL PENDENGAR") { Text("Level 1", color = colors.onSurface) }
                PreviewPanel("RANGKAIAN HARIAN") { Text("Belum cukup data", color = colors.onSurfaceVariant) }
                PreviewPanel("JALAN PINTAS") { Text("Wrapped & statistik", color = colors.onSurface) }
            }
        }
        return
    }
    if (kind == "profile-cover-photo") {
        Column(Modifier.fillMaxSize().background(colors.background).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Foto sampul contoh", fontFamily = FontFamily.Serif, fontSize = 24.sp, color = colors.onSurface)
            Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                drawRect(Brush.linearGradient(listOf(colors.primary, colors.tertiary, colors.surfaceContainerHigh)))
                repeat(6) { drawLine(colors.onSurface.copy(alpha = .22f), Offset(0f, size.height * (.12f + it * .15f)), Offset(size.width, size.height * (.18f + it * .15f)), 2.dp.toPx()) }
            }
        }
        return
    }
    if (kind == "profile-avatar-photo") {
        Column(Modifier.fillMaxSize().background(colors.background).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("Foto avatar contoh", fontFamily = FontFamily.Serif, fontSize = 24.sp, color = colors.onSurface)
            Canvas(Modifier.size(180.dp).clip(CircleShape)) {
                drawRect(Brush.linearGradient(listOf(colors.primary, colors.tertiary, colors.surfaceContainerHigh)))
                drawCircle(colors.onSurface.copy(alpha = .16f), radius = size.minDimension * .47f, center = Offset(size.width * .5f, size.height * .5f))
                drawCircle(colors.onSurface.copy(alpha = .92f), radius = size.minDimension * .31f, center = Offset(size.width * .5f, size.height * .47f))
                drawOval(colors.surfaceContainerHighest, topLeft = Offset(size.width * .20f, size.height * .06f), size = androidx.compose.ui.geometry.Size(size.width * .60f, size.height * .48f))
                drawCircle(colors.surfaceContainerHigh, radius = size.minDimension * .21f, center = Offset(size.width * .5f, size.height * .48f))
                drawOval(colors.primary, topLeft = Offset(size.width * .13f, size.height * .70f), size = androidx.compose.ui.geometry.Size(size.width * .74f, size.height * .42f))
            }
            Text("Dibuat dari Canvas untuk screenshot CI; tidak memakai gambar eksternal.", color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        return
    }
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
                        SonaviaIcon(SonaviaIcons.Chevron, contentDescription = null, modifier = Modifier.rotate(-90f), size = 18.dp, tint = colors.onSurfaceVariant)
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
                            Text("Masuk atau buat akun", color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
                            Text("Masuk untuk mengatur profil dan cadangan", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        Box(Modifier.clip(CircleShape).background(colors.primary).padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text("Masuk", color = colors.onPrimary, style = MaterialTheme.typography.labelSmall)
                        }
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
                navigationIcon = { IconButton(onClick = {}) { Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Kembali", tint = colors.onSurface, modifier = Modifier.size(22.dp)) } },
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
            navigationIcon = { IconButton(onClick = {}) { Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Kembali", tint = colors.onSurface, modifier = Modifier.size(22.dp)) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onBackground),
        )
        if (kind == "public-profile-on") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.clip(CircleShape).border(1.dp, colors.primary.copy(alpha = .72f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Pratinjau: begini orang lain melihatnya", color = colors.primary, style = MaterialTheme.typography.labelSmall)
                }
                SonaviaGeneratedAvatar(profile.username, profile.displayName, profile.avatarStyle, size = 104.dp)
                Text(profile.displayName, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("@${profile.username}", color = colors.onSurfaceVariant)
                Text("Bergabung Desember 2026", color = colors.onSurfaceVariant, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                PreviewPanel("RANGKAIAN HARIAN") { Text("00 hari", color = colors.onSurface, fontFamily = FontFamily.Monospace) }
                PreviewPanel("SEBULAN TERAKHIR") {
                    PreviewProfileValue("Waktu dengar", "1.234 menit")
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant.copy(alpha = .7f)))
                    PreviewProfileValue("Diputar", "256 kali")
                }
                PreviewPanel("LAGU ANDALAN") {
                    profile.topSongs.take(5).forEachIndexed { index, song ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text((index + 1).toString(), color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace)
                            PlaceholderArt(song.title, Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.artist, color = colors.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                PreviewPanel("ARTIS ANDALAN") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        profile.topArtists.take(5).forEach { artist ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                SonaviaGeneratedAvatar(artist, artist, 0, size = 42.dp)
                                Text(artist, color = colors.onSurfaceVariant, fontSize = 9.sp, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                            }
                        }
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
                    PreviewProfileSettingRow("Nama tampilan", "Nama Tampilan", icon = SonaviaIcons.Profile)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant))
                    PreviewProfileSettingRow("Nama pengguna", "@namapengguna", symbol = "@")
                }
                PreviewPanel("PRIVASI") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Tampilkan statistik di profil publik", Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = false, onCheckedChange = {})
                    }
                    Text("Tidak ada yang terlihat orang lain sebelum kamu menyalakannya.", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant))
                    PreviewProfileSettingRow("Lihat profil publik", "Pratinjau milikmu", icon = SonaviaIcons.Eq)
                }
                PreviewPanel("AKUN") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Keluar", color = colors.error, style = MaterialTheme.typography.bodyLarge)
                        Text("Hapus akun", color = colors.error, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
    when (kind) {
        "profile-avatar", "profile-avatar-sheet" -> ModalBottomSheet(onDismissRequest = {}) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Ganti avatar", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                OutlinedButton(onClick = {}) { Text("Pilih dari album") }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                    (0..5).forEach { style ->
                        Box(Modifier.border(if (style == 2) 3.dp else 1.dp, if (style == 2) colors.primary else colors.outlineVariant, CircleShape).clickable {}) {
                            SonaviaGeneratedAvatar(profile.username, profile.displayName, style, size = 48.dp)
                        }
                    }
                }
                TextButton(onClick = {}) { Text("Hapus foto", color = colors.error) }
                PreviewGoldButton("Simpan avatar")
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
                OutlinedTextField("contoh-kata-sandi", {}, modifier = Modifier.fillMaxWidth(), label = { Text("Masukkan kata sandi") }, leadingIcon = { SonaviaIcon(PreviewLockIcon, contentDescription = "Kata sandi", size = 18.dp, tint = colors.onSurfaceVariant) }, visualTransformation = PasswordVisualTransformation(), trailingIcon = { IconButton(onClick = {}) { SonaviaIcon(PreviewEyeIcon, contentDescription = "Tampilkan kata sandi", size = 20.dp, tint = colors.onSurfaceVariant) } }, singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Batal") }
                    PreviewGoldButton("Hapus permanen", Modifier.weight(1f), enabled = true)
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


@Composable
private fun PreviewProfileSettingRow(title: String, value: String, icon: com.maxrave.simpmusic.ui.component.SonaviaIconData? = null, symbol: String? = null) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(colors.primary.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
            if (icon != null) SonaviaIcon(icon, contentDescription = null, size = 18.dp, tint = colors.primary, accent = colors.primary) else Text(symbol.orEmpty(), color = colors.primary, fontWeight = FontWeight.Bold)
        }
        Text(title, Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        Text(value, Modifier.widthIn(max = 116.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
        SonaviaIcon(SonaviaIcons.Chevron, contentDescription = null, modifier = Modifier.rotate(-90f), size = 18.dp, tint = colors.onSurfaceVariant)
    }
}

@Composable
private fun PreviewProfileValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
        Text(value, Modifier.widthIn(max = 148.dp), color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace, fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
    }
}

private val PreviewLockIcon = SonaviaIconData(listOf(SonaviaIconLayer("M7 10V7a5 5 0 0 1 10 0v3M6 10h12v10H6zM12 14v2", accent = false, width = 1.75f)))
private val PreviewEyeIcon = SonaviaIconData(listOf(SonaviaIconLayer("M2.5 12s3.2-6 9.5-6 9.5 6 9.5 6-3.2 6-9.5 6-9.5-6-9.5-6zM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z", accent = false, width = 1.75f)))
