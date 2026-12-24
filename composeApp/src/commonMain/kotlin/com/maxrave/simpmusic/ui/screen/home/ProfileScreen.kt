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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.viewModel.ProfileViewModel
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
    val colors = MaterialTheme.colorScheme
    val Bg = colors.background
    val Card = colors.surfaceContainerLow
    val Border = colors.outlineVariant
    val Ink = colors.onSurface
    val Muted = colors.onSurfaceVariant
    val Accent = colors.primary
    val signedIn = name != null
    val dayLabels = listOf("S", "S", "R", "K", "J", "S", "M")

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = Ink,
                fontSize = 30.sp,
                modifier = Modifier.clickable { navController.navigateUp() }.padding(end = 14.dp),
            )
            Text("Profil", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(76.dp).clip(CircleShape).background(Card).border(2.dp, Accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (thumb != null) {
                    AsyncImage(
                        model = thumb,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        (name ?: "S").take(1).uppercase(),
                        color = Accent,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(name ?: "Pendengar Sonavia", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (signedIn) "Masuk dengan akun Sonavia" else "Belum masuk. Masuk lewat Pengaturan",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }
        }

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
            Text("${state.streakDays} hari berturut-turut", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
        Spacer(Modifier.height(24.dp))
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
