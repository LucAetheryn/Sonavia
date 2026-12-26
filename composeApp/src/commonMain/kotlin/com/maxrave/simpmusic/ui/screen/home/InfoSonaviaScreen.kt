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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.component.HelpLinks
import com.maxrave.simpmusic.ui.navigation.destination.home.CreditDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WidgetDestination
import com.maxrave.simpmusic.utils.VersionManager
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.sonavia_logo_transparent

@Composable
fun InfoSonaviaScreen(innerPadding: PaddingValues, navController: NavController) {
    InfoSonaviaContent(
        innerPadding = innerPadding,
        onBack = { navController.navigateUp() },
        onWidget = { navController.navigate(WidgetDestination) },
        onCredits = { navController.navigate(CreditDestination) },
    )
}

/** Pratinjau offline CI memakai konten layar yang sama, tanpa membuka tautan atau mengubah data. */
@Composable
fun InfoSonaviaPreview() {
    InfoSonaviaContent(
        innerPadding = PaddingValues(0.dp),
        onBack = {},
        onWidget = {},
        onCredits = {},
    )
}

@Composable
private fun InfoSonaviaContent(
    innerPadding: PaddingValues,
    onBack: () -> Unit,
    onWidget: () -> Unit,
    onCredits: () -> Unit,
) {
    val uri = LocalUriHandler.current
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxSize().background(colors.background)
            .verticalScroll(rememberScrollState()).padding(innerPadding)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(colors.surface)
                    .border(1.dp, colors.primary.copy(alpha = 0.65f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Text("‹", color = colors.primary, fontSize = 28.sp) }
            Text("Info Sonavia", color = colors.onBackground, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        }

        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(
                    painter = painterResource(Res.drawable.sonavia_logo_transparent),
                    contentDescription = "Logo Sonavia",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(64.dp),
                )
                Box(Modifier.width(1.dp).height(64.dp).background(colors.primary.copy(alpha = 0.7f)))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Sonavia", color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 27.sp)
                    Text("Versi ${VersionManager.getVersionName()}", color = colors.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Box(Modifier.fillMaxWidth(0.7f).height(1.dp).background(colors.primary.copy(alpha = 0.6f)))
                    Text("Jalur suara milikmu sendiri.", color = colors.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }

        InfoCard {
            Text("P E M B U A T", color = colors.primary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape)
                        .border(1.5.dp, colors.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("LP", color = colors.primary, fontFamily = FontFamily.Serif, fontSize = 18.sp) }
                Column {
                    Text("Lucky Praditya", color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 21.sp)
                    Text("@LucAetheryn · pembuat dan pemilik Sonavia", color = colors.onSurfaceVariant, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill("GitHub") { uri.openUri(HelpLinks.GITHUB_OWNER) }
                Pill("Repositori") { uri.openUri(HelpLinks.GITHUB_REPO) }
            }
        }

        InfoGroup {
            InfoRow("Cari versi baru", "Dapatkan pembaruan terbaru Sonavia", "↻") { uri.openUri(HelpLinks.GITHUB_RELEASES) }
            InfoRow("Laporkan masalah", "Bantu kami memperbaiki Sonavia", "!") { uri.openUri(HelpLinks.GITHUB_ISSUES) }
            InfoRow("Lisensi sumber terbuka", "Lihat lisensi dan informasi pihak ketiga", "▤", onCredits)
            InfoRow("Widget", "Pratinjau dan cara menambahkan widget", "▦", onWidget)
        }

        InfoCard {
            Text("K R E D I T  U P S T R E A M", color = colors.primary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                buildAnnotatedString {
                    append("Sonavia dibangun di atas proyek sumber terbuka ")
                    withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.SemiBold)) { append("SimpMusic") }
                    append(" oleh ")
                    withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.SemiBold)) { append("maxrave-dev") }
                    append(" di bawah GPL-3.0. Hak cipta upstream tetap milik penulis aslinya.")
                },
                color = colors.onSurface,
                fontSize = 13.sp,
            )
        }

        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("↓", color = colors.primary, fontSize = 25.sp)
                Text(
                    "Aplikasi gratis, tidak pernah bayar, unduh hanya dari repositori resmi.",
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }

        Text(
            "ⓘ  Sonavia tidak berafiliasi dengan YouTube, Google, Spotify, Tidal, atau Qobuz.",
            color = colors.onSurfaceVariant,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(22.dp))
            .padding(18.dp),
    ) { content() }
}

@Composable
private fun InfoGroup(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(22.dp)),
    ) { content() }
}

@Composable
private fun InfoRow(title: String, subtitle: String, icon: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(11.dp))
                .background(colors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) { Text(icon, color = colors.primary, fontSize = 15.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = colors.onSurface, fontFamily = FontFamily.Serif, fontSize = 16.sp)
            Text(subtitle, color = colors.onSurfaceVariant, fontSize = 11.sp)
        }
        Text("›", color = colors.onSurfaceVariant, fontSize = 22.sp)
    }
}

@Composable
private fun Pill(label: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        label,
        color = colors.primary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(CircleShape)
            .border(1.dp, colors.primary.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 17.dp, vertical = 9.dp),
    )
}
