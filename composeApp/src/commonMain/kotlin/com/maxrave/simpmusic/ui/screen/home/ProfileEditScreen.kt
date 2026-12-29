package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.data.account.SonaviaProfileRules
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedAvatar
import com.maxrave.simpmusic.ui.component.SonaviaAvatar
import com.maxrave.simpmusic.expect.ui.photoPickerResult
import com.maxrave.simpmusic.expect.ui.createAvatarJpeg
import com.maxrave.simpmusic.expect.ui.createCoverJpeg
import com.maxrave.simpmusic.ui.component.SonaviaCover
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedCover
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIconData
import com.maxrave.simpmusic.ui.component.SonaviaIconLayer
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.AccountDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.PublicProfileDestination
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.viewModel.SonaviaProfileViewModel
import com.maxrave.simpmusic.viewModel.UsernameAvailability
import org.koin.compose.viewmodel.koinViewModel

private enum class ProfileSheet { AVATAR, COVER, DISPLAY_NAME, USERNAME, DELETE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    navController: NavController,
    viewModel: SonaviaProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val profile = state.profile
    var sheet by remember { mutableStateOf<ProfileSheet?>(null) }
    var displayDraft by remember { mutableStateOf("") }
    var avatarDraft by remember { mutableStateOf(0) }
    var coverDraft by remember { mutableStateOf(0) }
    var cropForCover by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }
    var cropUri by remember { mutableStateOf<String?>(null) }
    var cropZoom by remember { mutableStateOf(1f) }
    var cropPanX by remember { mutableStateOf(0f) }
    var cropPanY by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()
    val photoPicker = photoPickerResult { uri -> cropUri = uri; cropZoom = 1f; cropPanX = 0f; cropPanY = 0f }

    LaunchedEffect(state.email) { if (state.email != null) viewModel.openProfile() }
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(state.message, state.busy, state.profile?.avatarStyle, state.profile?.coverStyle, state.profile?.displayName, state.profile?.username) {
        val saved = state.profile
        if (!state.busy && saved != null) {
            when (state.message) {
                "Avatar diperbarui." -> if (sheet == ProfileSheet.AVATAR && saved.avatarStyle == avatarDraft) sheet = null
                "Foto profil disimpan." -> if (sheet == ProfileSheet.AVATAR) sheet = null
                "Sampul diperbarui." -> if (sheet == ProfileSheet.COVER && saved.coverStyle == coverDraft) sheet = null
                "Sampul profil disimpan." -> if (sheet == ProfileSheet.COVER) sheet = null
                "Nama tampilan disimpan." -> if (sheet == ProfileSheet.DISPLAY_NAME && saved.displayName == SonaviaProfileRules.normalizedDisplayName(displayDraft)) sheet = null
                "Nama pengguna disimpan." -> if (sheet == ProfileSheet.USERNAME && saved.username == state.usernameDraft) sheet = null
            }
        }
    }
    Column(Modifier.fillMaxSize().background(colors.background)) {
        CenterAlignedTopAppBar(
            title = { Text("Ubah profil", fontFamily = FontFamily.Serif, fontSize = 25.sp) },
            navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Kembali", tint = colors.onSurface, modifier = Modifier.size(22.dp)) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onBackground),
        )
        if (state.email == null && !state.loading) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Masuk untuk mengatur profil", color = colors.onSurface, fontSize = 21.sp, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(18.dp))
                ProfileGoldButton("Masuk atau buat akun") { navController.navigate(AccountDestination) }
            }
        } else if (profile == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.message ?: "Memuat profil…", color = colors.onSurfaceVariant)
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SonaviaCover(state.uid, profile.coverStyle ?: profile.avatarStyle, 150.dp, revision = state.coverRevision)
                OutlinedButton(onClick = { coverDraft = profile.coverStyle ?: profile.avatarStyle; sheet = ProfileSheet.COVER }) { Text("Sampul", color = colors.primary) }
                SonaviaAvatar(state.uid, profile.username, profile.displayName, profile.avatarStyle, size = 124.dp)
                OutlinedButton(onClick = { avatarDraft = profile.avatarStyle; sheet = ProfileSheet.AVATAR }) {
                    Text("Ganti avatar", color = colors.primary)
                }
                Text(profile.displayName, color = colors.onBackground, fontSize = 25.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("@${profile.username}", color = colors.onSurfaceVariant)
                Text(state.email.orEmpty(), color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                ProfilePanel {
                    ProfileSettingRow("Nama tampilan", profile.displayName, icon = SonaviaIcons.Profile) {
                        displayDraft = profile.displayName
                        sheet = ProfileSheet.DISPLAY_NAME
                    }
                    ProfileDivider()
                    ProfileSettingRow("Nama pengguna", "@${profile.username}", symbol = "@") {
                        viewModel.onUsernameDraftChanged(profile.username)
                        sheet = ProfileSheet.USERNAME
                    }
                }
                ProfilePanel {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Tampilkan statistik di profil publik", color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                            Text("Tidak ada yang terlihat orang lain sebelum kamu menyalakannya.", color = colors.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Switch(checked = profile.public, onCheckedChange = viewModel::setPublic)
                    }
                    ProfileDivider()
                    ProfileSettingRow("Lihat profil publik", "Pratinjau milikmu", icon = SonaviaIcons.Eq) {
                        navController.navigate(PublicProfileDestination)
                    }
                }
                ProfilePanel {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        TextButton(onClick = { confirmSignOut = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Keluar", color = colors.error, style = MaterialTheme.typography.bodyLarge)
                        }
                        TextButton(onClick = { password = ""; showPassword = false; sheet = ProfileSheet.DELETE }, modifier = Modifier.fillMaxWidth()) {
                            Text("Hapus akun", color = colors.error, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                state.message?.let { Text(it, color = if (state.isError) colors.error else colors.primary, textAlign = TextAlign.Center) }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (state.accountDeleted) {
        AlertDialog(
            onDismissRequest = { navController.navigate(ProfileDestination) { popUpTo(ProfileEditDestinationRouteId) { inclusive = true } } },
            title = { Text("Akun dihapus.", fontFamily = FontFamily.Serif) },
            text = { Text("Lagu dan playlist di perangkat ini tetap ada.") },
            confirmButton = { TextButton(onClick = { navController.navigate(ProfileDestination) { popUpTo(ProfileEditDestinationRouteId) { inclusive = true } } }) { Text("Kembali ke Kamu") } },
        )
    }

    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Keluar dari Sonavia?") },
            text = { Text("Kamu bisa masuk lagi kapan saja.") },
            confirmButton = { TextButton(onClick = { confirmSignOut = false; viewModel.signOut(); navController.navigate(ProfileDestination) { popUpTo(ProfileDestination) { inclusive = false } } }) { Text("Keluar") } },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text("Batal") } },
        )
    }

    cropUri?.let { uri ->
        Dialog(onDismissRequest = { cropUri = null }) {
            Column(Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(22.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(if (cropForCover) "Atur sampul" else "Atur foto profil", fontFamily = FontFamily.Serif, fontSize = 22.sp, color = colors.onSurface)
                Box((if (cropForCover) Modifier.fillMaxWidth().height(112.dp) else Modifier.size(260.dp)).clip(if (cropForCover) RoundedCornerShape(12.dp) else CircleShape).border(2.dp, colors.primary, if (cropForCover) RoundedCornerShape(12.dp) else CircleShape).pointerInput(uri) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        cropZoom = (cropZoom * zoom).coerceIn(1f, 4f)
                        cropPanX = (cropPanX + pan.x / size.width * 2f).coerceIn(-1f, 1f)
                        cropPanY = (cropPanY + pan.y / size.height * 2f).coerceIn(-1f, 1f)
                    }
                }, contentAlignment = Alignment.Center) {
                    AsyncImage(model = uri, contentDescription = "Pratinjau foto", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().graphicsLayer {
                        scaleX = cropZoom; scaleY = cropZoom
                        translationX = cropPanX * size.width * .25f; translationY = cropPanY * size.height * .25f
                    })
                }
                Text("Geser dan cubit untuk menyesuaikan foto.", color = colors.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { cropUri = null }, modifier = Modifier.weight(1f)) { Text("Batal") }
                    ProfileGoldButton("Simpan", modifier = Modifier.weight(1f)) {
                        cropUri = null
                        scope.launch {
                            val jpeg = if (cropForCover) createCoverJpeg(uri, cropZoom, cropPanX, cropPanY) else createAvatarJpeg(uri, cropZoom, cropPanX, cropPanY)
                            if (jpeg == null) { if (cropForCover) viewModel.saveProfileCover(byteArrayOf()) else viewModel.saveProfileAvatar(byteArrayOf()) } else if (cropForCover) viewModel.saveProfileCover(jpeg) else viewModel.saveProfileAvatar(jpeg)
                        }
                    }
                }
            }
        }
    }

    when (sheet) {
        ProfileSheet.COVER -> ModalBottomSheet(onDismissRequest = { sheet = null }) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Sampul", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                Box(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(16.dp))) {
                    SonaviaCover(state.uid, coverDraft, 100.dp, modifier = Modifier.fillMaxSize(), revision = state.coverRevision)
                }
                OutlinedButton(onClick = { cropForCover = true; photoPicker.launch() }, modifier = Modifier.fillMaxWidth()) { Text("Pilih dari album") }
                (0..5).chunked(3).forEach { styles ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        styles.forEach { style ->
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).border(if (coverDraft == style) 3.dp else 1.dp, if (coverDraft == style) colors.primary else colors.outlineVariant, RoundedCornerShape(10.dp)).clickable { coverDraft = style }) {
                                SonaviaGeneratedCover(style, Modifier.fillMaxWidth(), 58.dp)
                            }
                        }
                    }
                }
                TextButton(onClick = { viewModel.removeProfileCover() }, enabled = !state.busy) { Text("Hapus sampul", color = colors.error) }
                if (state.message != null) Text(state.message.orEmpty(), color = if (state.isError) colors.error else colors.primary, textAlign = TextAlign.Center)
                ProfileGoldButton("Simpan sampul", enabled = !state.busy) { viewModel.saveCoverStyle(coverDraft) }
                Spacer(Modifier.height(10.dp))
            }
        }
        ProfileSheet.AVATAR -> ModalBottomSheet(onDismissRequest = { sheet = null }) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("Ganti avatar", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                OutlinedButton(onClick = { cropForCover = false; photoPicker.launch() }, modifier = Modifier.fillMaxWidth()) { Text("Pilih dari album") }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0..2).forEach { style ->
                        Box(Modifier.clip(CircleShape).border(if (avatarDraft == style) 3.dp else 1.dp, if (avatarDraft == style) colors.primary else colors.outlineVariant, CircleShape).clickable { avatarDraft = style }) {
                            SonaviaGeneratedAvatar(profile?.username.orEmpty(), profile?.displayName.orEmpty(), style, size = 76.dp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (3..5).forEach { style ->
                        Box(Modifier.clip(CircleShape).border(if (avatarDraft == style) 3.dp else 1.dp, if (avatarDraft == style) colors.primary else colors.outlineVariant, CircleShape).clickable { avatarDraft = style }) {
                            SonaviaGeneratedAvatar(profile?.username.orEmpty(), profile?.displayName.orEmpty(), style, size = 76.dp)
                        }
                    }
                }
                TextButton(onClick = { viewModel.removeProfileAvatar() }, enabled = !state.busy) { Text("Hapus foto", color = colors.error) }
                if (state.isError) Text(state.message.orEmpty(), color = colors.error, textAlign = TextAlign.Center)
                ProfileGoldButton("Simpan avatar", enabled = !state.busy) { viewModel.saveAvatar(avatarDraft) }
                Spacer(Modifier.height(12.dp))
            }
        }
        ProfileSheet.DISPLAY_NAME -> ModalBottomSheet(onDismissRequest = { sheet = null }) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Nama tampilan", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                OutlinedTextField(displayDraft, { displayDraft = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, supportingText = { Text("1 sampai 40 karakter") })
                if (state.isError) Text(state.message.orEmpty(), color = colors.error, textAlign = TextAlign.Center)
                ProfileGoldButton("Simpan", enabled = !state.busy && displayDraft.trim().length in 1..40 && displayDraft.trim() != profile?.displayName) {
                    viewModel.saveDisplayName(displayDraft)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        ProfileSheet.USERNAME -> ModalBottomSheet(onDismissRequest = { sheet = null }) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Nama pengguna", fontFamily = FontFamily.Serif, fontSize = 22.sp)
                OutlinedTextField(
                    value = state.usernameDraft, onValueChange = viewModel::onUsernameDraftChanged,
                    modifier = Modifier.fillMaxWidth(), singleLine = true, prefix = { Text("@") },
                    supportingText = {
                        val status = when (state.usernameAvailability) {
                            UsernameAvailability.AVAILABLE -> "Tersedia"
                            UsernameAvailability.TAKEN -> "Sudah dipakai"
                            UsernameAvailability.INVALID -> "Tidak valid"
                            UsernameAvailability.CHECKING -> "Memeriksa…"
                            UsernameAvailability.UNCHANGED -> "Nama pengguna saat ini"
                            UsernameAvailability.IDLE -> ""
                        }
                        Text(if (status.isNotBlank()) status else "3 sampai 20 karakter: huruf kecil, angka, titik, garis bawah",
                            color = when (state.usernameAvailability) {
                                UsernameAvailability.AVAILABLE -> colors.primary
                                UsernameAvailability.TAKEN, UsernameAvailability.INVALID -> colors.error
                                else -> colors.onSurfaceVariant
                            })
                    },
                )
                state.message?.let { Text(it, color = colors.error, fontSize = 12.sp) }
                ProfileGoldButton("Simpan", enabled = !state.busy && state.usernameAvailability == UsernameAvailability.AVAILABLE) {
                    viewModel.saveUsername()
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        ProfileSheet.DELETE -> ModalBottomSheet(onDismissRequest = { if (!state.busy) sheet = null }) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Hapus akun Sonavia?", fontFamily = FontFamily.Serif, fontSize = 24.sp, textAlign = TextAlign.Center)
                Text("Cadangan di awan dan akunmu dihapus permanen. Lagu dan playlist di perangkat ini tetap ada.", color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, label = { Text("Masukkan kata sandi") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = { SonaviaIcon(ProfileLockIcon, contentDescription = "Kata sandi", size = 18.dp, tint = colors.onSurfaceVariant) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            SonaviaIcon(if (showPassword) ProfileEyeIcon else ProfileEyeOffIcon, contentDescription = if (showPassword) "Sembunyikan kata sandi" else "Tampilkan kata sandi", size = 20.dp, tint = colors.onSurfaceVariant)
                        }
                    },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { sheet = null }, modifier = Modifier.weight(1f), enabled = !state.busy) { Text("Batal") }
                    ProfileGoldButton(if (state.busy) "Menghapus…" else "Hapus permanen", modifier = Modifier.weight(1f), enabled = password.isNotBlank() && !state.busy) {
                        viewModel.deleteAccount(password)
                    }
                }
                if (state.isError) Text(state.message.orEmpty(), color = colors.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
            }
        }
        null -> Unit
    }
}

@Composable
private fun ProfilePanel(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)).padding(16.dp)) { content() }
}

@Composable
private fun ProfileSettingRow(
    title: String,
    value: String,
    icon: SonaviaIconData? = null,
    symbol: String? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(colors.primary.copy(alpha = .12f)),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                SonaviaIcon(icon, contentDescription = null, size = 18.dp, tint = colors.primary, accent = colors.primary)
            } else {
                Text(symbol.orEmpty(), color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        Text(title, Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        Text(value, Modifier.widthIn(max = 116.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
        SonaviaIcon(SonaviaIcons.Chevron, contentDescription = null, modifier = Modifier.rotate(-90f), size = 18.dp, tint = colors.onSurfaceVariant)
    }
}

@Composable
private fun ProfileDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

@Composable
private fun ProfileGoldButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = CircleShape,
    ) { Text(label, color = LocalContentColor.current, fontWeight = FontWeight.SemiBold) }
}

private val ProfileEditDestinationRouteId = com.maxrave.simpmusic.ui.navigation.destination.home.ProfileEditDestination


private val ProfileLockIcon = SonaviaIconData(listOf(SonaviaIconLayer("M7 10V7a5 5 0 0 1 10 0v3M6 10h12v10H6zM12 14v2", accent = false, width = 1.75f)))
private val ProfileEyeIcon = SonaviaIconData(listOf(SonaviaIconLayer("M2.5 12s3.2-6 9.5-6 9.5 6 9.5 6-3.2 6-9.5 6-9.5-6-9.5-6zM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z", accent = false, width = 1.75f)))
private val ProfileEyeOffIcon = SonaviaIconData(listOf(SonaviaIconLayer("M3 3l18 18M10.6 6.2A10.8 10.8 0 0 1 12 6c6.3 0 9.5 6 9.5 6a16 16 0 0 1-3.1 3.7M6.2 6.9C3.8 8.5 2.5 12 2.5 12s3.2 6 9.5 6c1 0 2-.2 2.9-.5", accent = false, width = 1.75f)))
