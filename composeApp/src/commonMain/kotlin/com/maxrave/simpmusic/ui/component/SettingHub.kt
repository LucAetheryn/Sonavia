package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.theme.typo

/** True di halaman satu bagian Setelan: grup di dalamnya langsung terbuka, tanpa perlu diketuk. */
val LocalSettingSectionPage = compositionLocalOf { false }


/** Kartu polos (tanpa judul grup) untuk daftar bagian di halaman utama Setelan. */
@Composable
fun SettingHubCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .clip(SettingGroupShape)
                .background(settingGroupBackground()),
        content = content,
    )
}

/** Satu baris bagian: ikon Sonavia, judul, ringkasan, panah. */
@Composable
fun SettingHubRow(
    icon: SonaviaIconData,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
            Text(title, style = typo().bodyLarge, color = MaterialTheme.colorScheme.onBackground)
            if (subtitle != null) {
                Text(subtitle, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SonaviaIcon(
            SonaviaIcons.Chevron,
            contentDescription = null,
            size = 18.dp,
            modifier = Modifier.rotate(-90f),
        )
    }
}
