package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.component.SettingHubCard
import com.maxrave.simpmusic.ui.component.SettingHubRow
import com.maxrave.simpmusic.ui.component.SonaviaGeneratedAvatar
import com.maxrave.simpmusic.ui.component.SonaviaAvatar
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.data.account.SonaviaProfileRules
import com.maxrave.simpmusic.ui.navigation.destination.home.AccountDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ProfileEditDestination
import com.maxrave.simpmusic.viewModel.AccountViewModel
import com.maxrave.simpmusic.viewModel.SonaviaProfileViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun SonaviaAccountHubCard(
    navController: NavController,
    profileViewModel: SonaviaProfileViewModel = koinViewModel(),
    accountViewModel: AccountViewModel = koinViewModel(),
) {
    val profileState by profileViewModel.state.collectAsState()
    val accountState by accountViewModel.state.collectAsState()
    LaunchedEffect(profileState.email) {
        if (profileState.email != null) {
            profileViewModel.loadExistingProfile()
            accountViewModel.refreshBackupInfo()
        }
    }
    SettingHubCard {
        val profile = profileState.profile
        if (profileState.email != null) {
            Row(
                Modifier.fillMaxWidth().clickable { navController.navigate(ProfileEditDestination) }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SonaviaAvatar(
                    uid = profileState.uid,
                    username = profile?.username ?: SonaviaProfileRules.usernameFromEmail(profileState.email!!),
                    displayName = profile?.displayName ?: SonaviaProfileRules.displayNameFromEmail(profileState.email!!),
                    style = profile?.avatarStyle ?: 0,
                    size = 44.dp,
                )
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(profile?.displayName ?: SonaviaProfileRules.displayNameFromEmail(profileState.email.orEmpty()), color = MaterialTheme.colorScheme.onSurface)
                    Text(profile?.username?.let { "@$it" } ?: "@${SonaviaProfileRules.usernameFromEmail(profileState.email.orEmpty())}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                SonaviaIcon(SonaviaIcons.Chevron, contentDescription = null, modifier = Modifier.rotate(-90f), size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SettingHubRow(SonaviaIcons.Download, "Cadangkan sekarang", accountState.lastBackupAt?.let { "Terakhir dicadangkan: ${formatBackupDate(it)}" } ?: "belum pernah") {
                accountViewModel.backup()
            }
            SettingHubRow(SonaviaIcons.Import, "Pulihkan dari akun", "Tambahkan cadangan ke pustaka perangkat ini") {
                accountViewModel.restore()
            }
        } else {
            Row(
                Modifier.fillMaxWidth().clickable { navController.navigate(AccountDestination) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    SonaviaIcon(SonaviaIcons.Profile, contentDescription = null, size = 20.dp)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Masuk atau buat akun", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
                    Text("Masuk untuk mengatur profil dan cadangan", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Box(Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Masuk", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (accountState.message != null) {
            Text(accountState.message.orEmpty(), color = if (accountState.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp)
        }
    }
}

private fun formatBackupDate(epochMillis: Long): String {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${date.dayOfMonth} ${listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")[date.monthNumber - 1]} ${date.year}"
}
