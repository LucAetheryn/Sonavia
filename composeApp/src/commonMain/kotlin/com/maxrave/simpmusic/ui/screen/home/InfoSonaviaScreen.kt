package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.component.HelpLinks
import com.maxrave.simpmusic.ui.navigation.destination.home.CreditDestination
import com.maxrave.simpmusic.utils.VersionManager
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.sonavia_logo_transparent

/**
 * Info Sonavia: pembuat, pembaruan, lisensi, kredit upstream, dan peringatan unduh resmi.
 * Kredit SimpMusic dan pustaka pihak ketiga tetap ditampilkan (kewajiban GPL-3.0).
 */
@Composable
fun InfoSonaviaScreen(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    val uri = LocalUriHandler.current
    val colors = MaterialTheme.colorScheme
    val Bg = colors.background
    val Card = colors.surfaceContainerLow
    val Border = colors.outlineVariant
    val Ink = colors.onSurface
    val Muted = colors.onSurfaceVariant
    val Accent = colors.primary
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
            Text("Info Sonavia", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }

        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Bg).border(1.dp, Border, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.sonavia_logo_transparent),
                        contentDescription = "Logo Sonavia",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(48.dp),
                    )
                    Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(9.dp).clip(CircleShape).background(Accent))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Sonavia", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Versi ${VersionManager.getVersionName()}", color = Muted, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text("Jalur suara milikmu sendiri.", color = Muted, fontSize = 12.sp)
                }
            }
        }

        InfoCard {
            Text("PEMBUAT", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            Text("Lucky Praditya", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("@LucAetheryn · pembuat dan pemilik Sonavia", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill("GitHub") { uri.openUri(HelpLinks.GITHUB_OWNER) }
                Pill("Repositori") { uri.openUri(HelpLinks.GITHUB_REPO) }
            }
        }

        InfoGroup {
            InfoRow("Cari versi baru", "Buka halaman rilis Sonavia di GitHub") { uri.openUri(HelpLinks.GITHUB_RELEASES) }
            InfoRow("Laporkan masalah", "Kirim laporan ke repositori Sonavia") { uri.openUri(HelpLinks.GITHUB_ISSUES) }
            InfoRow("Lisensi sumber terbuka", "Pustaka pihak ketiga dan kredit SimpMusic") { navController.navigate(CreditDestination) }
        }

        InfoCard {
            Text("KREDIT UPSTREAM", color = Muted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            Text(
                "Sonavia dibangun di atas SimpMusic oleh maxrave-dev dan kontributornya (GPL-3.0), serta pustaka sumber terbuka lain. Hak cipta upstream tetap milik penulis aslinya.",
                color = Ink,
                fontSize = 13.sp,
            )
        }

        InfoCard {
            Text("UNDUH RESMI", color = Accent, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            Text(
                "Sonavia gratis dan sumber terbuka. Jangan membayar siapa pun untuk aplikasi ini. Unduh hanya dari github.com/LucAetheryn/Sonavia.",
                color = Ink,
                fontSize = 13.sp,
            )
        }

        Text(
            "Sonavia tidak berafiliasi dengan, tidak didukung oleh, dan tidak diresmikan oleh YouTube, Google, Spotify, Tidal, atau Qobuz. Semua merek dagang milik pemiliknya masing-masing.",
            color = Muted,
            fontSize = 11.sp,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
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
    ) { content() }
}

@Composable
private fun InfoGroup(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val Card = colors.surfaceContainerLow
    val Border = colors.outlineVariant
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Card)
                .border(1.dp, Border, RoundedCornerShape(20.dp)),
    ) { content() }
}

@Composable
private fun InfoRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
 ) {
    val colors = MaterialTheme.colorScheme
    val Ink = colors.onSurface
    val Muted = colors.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text("›", color = Muted, fontSize = 22.sp)
    }
}

@Composable
private fun Pill(
    label: String,
    onClick: () -> Unit,
 ) {
    val colors = MaterialTheme.colorScheme
    val Ink = colors.onSurface
    val Bg = colors.background
    val Border = colors.outlineVariant
    Text(
        label,
        color = Ink,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier =
            Modifier
                .clip(CircleShape)
                .background(Bg)
                .border(1.dp, Border, CircleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
