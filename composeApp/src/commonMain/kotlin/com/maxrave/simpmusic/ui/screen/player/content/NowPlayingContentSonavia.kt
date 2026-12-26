package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.component.PlaceholderArt
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.ui.component.SonaviaIcon
import com.maxrave.simpmusic.ui.component.SonaviaIconData
import com.maxrave.simpmusic.ui.component.SonaviaIcons
import com.maxrave.simpmusic.viewModel.UIEvent

/**
 * Sonavia's dedicated Now Playing composition (docs/design/screens/04-sedang-diputar).
 *
 * A separate layout rather than a theme override on one of the legacy player styles. Every icon
 * comes from the Sonavia set (SonaviaIcons); playback stays wired to the existing player events.
 */
@Composable
fun NowPlayingContentSonavia(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val colors = MaterialTheme.colorScheme
    var showSignalPath by remember { mutableStateOf(false) }
    if (showSignalPath) {
        SonaviaSignalPathDialog(
            qualityLabel = state.audioQualityLabel,
            format = state.audioFormat,
            audioOutputs = state.audioOutputs,
            activeAudioOutput = state.activeAudioOutput,
            onDismiss = { showSignalPath = false },
        )
    }

    // The player is composed for both compact portrait phones and wide/landscape windows.
    // Keep one set of controls and actions so both layouts operate on the same playback state.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        val isWide = maxWidth > maxHeight
        val artworkSize = if (isWide) {
            minOf(maxHeight - 32.dp, maxWidth * 0.42f).coerceAtLeast(180.dp)
        } else {
            minOf(maxWidth - 40.dp, maxHeight * 0.38f).coerceAtLeast(180.dp)
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SonaviaArtwork(state.screenData.thumbnailURL, artworkSize, colors.surfaceContainerLow, colors.outlineVariant)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SonaviaPlayerHeader(state.screenData.playlistName, actions.onDismiss, actions.onShowMoreSheet)
                    SonaviaTrackDetails(state, actions)
                    SonaviaProgress(state, actions) { showSignalPath = true }
                    SonaviaTransportControls(state, actions)
                    SonaviaPlayerUtilities(actions)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                SonaviaPlayerHeader(state.screenData.playlistName, actions.onDismiss, actions.onShowMoreSheet)
                SonaviaArtwork(state.screenData.thumbnailURL, artworkSize, colors.surfaceContainerLow, colors.outlineVariant)
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SonaviaTrackDetails(state, actions)
                    SonaviaProgress(state, actions) { showSignalPath = true }
                }
                SonaviaTransportControls(state, actions)
                SonaviaPlayerUtilities(actions)
            }
        }
    }
}

@Composable
private fun SonaviaPlayerHeader(
    playlistName: String?,
    onDismiss: () -> Unit,
    onMore: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onDismiss) {
            SonaviaIcon(SonaviaIcons.Chevron, contentDescription = "Tutup pemutar", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "SEDANG DIPUTAR",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            )
            Text(
                playlistName?.takeIf { it.isNotBlank() } ?: "Sonavia",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onMore) {
            SonaviaIcon(SonaviaIcons.More, contentDescription = "Lainnya", tint = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SonaviaArtwork(
    thumbnailUrl: String?,
    size: androidx.compose.ui.unit.Dp,
    surface: Color,
    border: Color,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(surface)
            .border(1.dp, border, shape),
    ) {
        PlaceholderArt(seed = thumbnailUrl)
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(thumbnailUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Sampul album",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().padding(1.dp).clip(RoundedCornerShape(19.dp)),
        )
    }
}

@Composable
private fun SonaviaTrackDetails(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                state.screenData.nowPlayingTitle,
                color = colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                state.screenData.artistName,
                color = colors.onSurfaceVariant,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = { actions.onUIEvent(UIEvent.ToggleLike) }) {
            SonaviaIcon(
                SonaviaIcons.Heart,
                contentDescription = if (state.likeStatus) "Hapus dari suka" else "Suka",
                tint = if (state.likeStatus) colors.primary else colors.onSurface,
                size = 28.dp,
            )
        }
    }
}

@Composable
private fun SonaviaProgress(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    onOpenSignalPath: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val duration = state.timelineState.total.coerceAtLeast(0L)
    val position = state.timelineState.current.coerceIn(0L, duration)
    val progress = (state.sliderValue / 100f).coerceIn(0f, 1f)
    Surface(
        modifier = Modifier.clickable(onClick = onOpenSignalPath),
        color = colors.surfaceContainerLow,
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(colors.primary))
            Text(
                "JALUR SINYAL · " + (state.audioQualityLabel ?: "belum terbaca"),
                color = colors.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                maxLines = 1,
            )
        }
    }
    Slider(
        value = progress,
        onValueChange = { actions.onSliderChange(it * 100f) },
        onValueChangeFinished = actions.onSliderChangeFinished,
        valueRange = 0f..1f,
        colors = SliderDefaults.colors(
            thumbColor = colors.primary,
            activeTrackColor = colors.primary,
            inactiveTrackColor = colors.surfaceContainerHighest,
        ),
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(formatSonaviaTime(position), color = colors.onSurfaceVariant, fontSize = 11.sp)
        Text(formatSonaviaTime(duration), color = colors.onSurfaceVariant, fontSize = 11.sp)
    }
}

@Composable
private fun SonaviaTransportControls(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val control = state.controllerState
    val ink = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TransportButton(SonaviaIcons.Shuffle, "Acak", if (control.isShuffle) accent else ink) {
            actions.onUIEvent(UIEvent.Shuffle)
        }
        TransportButton(SonaviaIcons.Prev, "Sebelumnya", ink, enabled = control.isPreviousAvailable) {
            actions.onUIEvent(UIEvent.Previous)
        }
        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = accent,
            onClick = { actions.onUIEvent(UIEvent.PlayPause) },
        ) {
            Box(contentAlignment = Alignment.Center) {
                SonaviaIcon(
                    if (control.isPlaying) SonaviaIcons.Pause else SonaviaIcons.Play,
                    contentDescription = if (control.isPlaying) "Jeda" else "Putar",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    accent = MaterialTheme.colorScheme.onPrimary,
                    size = 32.dp,
                )
            }
        }
        TransportButton(SonaviaIcons.Next, "Berikutnya", ink, enabled = control.isNextAvailable) {
            actions.onUIEvent(UIEvent.Next)
        }
        TransportButton(
            SonaviaIcons.Repeat,
            when (control.repeatState) {
                RepeatState.One -> "Ulangi satu lagu"
                RepeatState.All -> "Ulangi semua"
                else -> "Ulangi"
            },
            if (control.repeatState == RepeatState.None) ink else accent,
        ) { actions.onUIEvent(UIEvent.Repeat) }
    }
}

@Composable
private fun SonaviaPlayerUtilities(actions: NowPlayingContentActions) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PlayerUtilityAction("Lirik", SonaviaIcons.Lyrics, actions.onShowFullscreenLyrics, Modifier.weight(1f))
        PlayerUtilityAction("Antrean", SonaviaIcons.Queue, actions.onShowQueue, Modifier.weight(1f))
        PlayerUtilityAction("Keluaran", SonaviaIcons.Output, actions.onShowAudioOutput, Modifier.weight(1f))
        PlayerUtilityAction("Pewaktu", SonaviaIcons.Timer, actions.onShowSleepTimer, Modifier.weight(1f))
    }
}

@Composable
private fun TransportButton(
    icon: SonaviaIconData,
    label: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        SonaviaIcon(icon, contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = 0.35f), size = 28.dp)
    }
}

@Composable
private fun PlayerUtilityAction(
    label: String,
    icon: SonaviaIconData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            SonaviaIcon(icon, contentDescription = label, size = 20.dp, tint = MaterialTheme.colorScheme.onSurface)
            Text(label, fontSize = 11.sp)
        }
    }
}

private fun formatSonaviaTime(milliseconds: Long): String {
    val totalSeconds = milliseconds.coerceAtLeast(0L) / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
