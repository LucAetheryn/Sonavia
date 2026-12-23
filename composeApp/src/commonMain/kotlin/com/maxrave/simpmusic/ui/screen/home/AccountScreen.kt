package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.AccountViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Akun Sonavia: masuk atau buat akun (email + kata sandi), cadangkan dan pulihkan pustaka.
 * Formulir hanya muncul bila pemilik sudah mengisi SonaviaCloudConfig.
 */
@Composable
fun AccountScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = innerPadding.calculateTopPadding())
                .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingTopBar(
            onBack = { navController.navigateUp() },
            windowInsets = WindowInsets(0),
            title = "Akun Sonavia",
        )
        when {
            !state.configured -> {
                Text("Akun belum aktif", style = typo().titleMedium)
                Text(
                    "Fitur akun butuh proyek Firebase milik pemilik aplikasi. Selama itu belum diisi, " +
                        "Sonavia tetap berfungsi penuh tanpa akun, dan pustaka tersimpan di perangkat ini.",
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            state.email == null -> {
                Text("Masuk atau buat akun", style = typo().titleMedium)
                Text(
                    "Akun dipakai untuk mencadangkan suka dan playlist Anda. Tidak diperlukan untuk memutar musik.",
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata sandi (min. 6 karakter)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
 colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),

                    onClick = { viewModel.signIn(email, password) },
                    enabled = !state.busy && email.isNotBlank() && password.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Masuk", color = LocalContentColor.current) }
                OutlinedButton(
                    onClick = { viewModel.signUp(email, password) },
                    enabled = !state.busy && email.isNotBlank() && password.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Buat akun") }
            }

            else -> {
                Text(state.email.orEmpty(), style = typo().titleMedium)
                Text(
                    "Cadangan berisi lagu yang Anda sukai dan playlist lokal. Token YouTube dan Spotify tidak ikut.",
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
 colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),

                    onClick = { viewModel.backup() },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Cadangkan sekarang", color = LocalContentColor.current) }
                OutlinedButton(
                    onClick = { viewModel.restore() },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Pulihkan dari akun") }
                Text(
                    "Memulihkan menambahkan isi cadangan ke pustaka ini; playlist dengan nama yang sama akan terduplikasi.",
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { viewModel.signOut() },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Keluar") }
            }
        }
        if (state.busy) Text("Memproses…", style = typo().bodyMedium)
        state.message?.let {
            Text(
                it,
                style = typo().bodyMedium,
                color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(120.dp))
    }
}
