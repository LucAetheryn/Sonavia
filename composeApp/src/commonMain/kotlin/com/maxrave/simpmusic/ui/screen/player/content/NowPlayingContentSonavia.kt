package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.PlayPauseButton
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.viewModel.UIEvent

/**
 * Sonavia's dedicated Now Playing composition.
 *
 * This is intentionally a separate layout rather than a theme override on one of the legacy
 * player styles: artwork, metadata, transport, timeline and utility actions have their own
 * hierarchy and spacing, while playback remains connected to the existing player actions.
 */
@Composable
fun NowPlayingContentSonavia(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val ink = Color(0xFFE8EEF1)
    val muted = Color(0xFF8FA0AA)
    val surface = Color(0xFF121C22)
    val accent = Color(0xFFFF6A45)
    val duration = state.timelineState.total.coerceAtLeast(0L)
    val position = state.timelineState.current.coerceIn(0L, duration.coerceAtLeast(0L))
    val progress = if (duration > 0L) position.toFloat() / duration.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1216))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = actions.onDismiss) {
                Text("‹", color = ink, fontSize = 32.sp, textAlign = TextAlign.Center)
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("SEDANG DIPUTAR", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text("Sonavia", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = actions.onShowMoreSheet) {
                Text("···", color = ink, fontSize = 24.sp)
            }
        }

        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(state.screenData.thumbnailURL)
                .crossfade(true)
                .build(),
            contentDescription = "Sampul album",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp)),
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        state.screenData.nowPlayingTitle,
                        color = ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        state.screenData.artistName,
                        color = muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { actions.onUIEvent(UIEvent.ToggleLike) }) {
                    Text("♡", color = ink, fontSize = 28.sp)
                }
            }

            Spacer(Modifier.height(14.dp))
            Slider(
                value = progress,
                onValueChange = { actions.onSliderChange(it * duration.toFloat()) },
                onValueChangeFinished = actions.onSliderChangeFinished,
                valueRange = 0f..1f,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = Color(0xFF34434B),
                ),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatSonaviaTime(position), color = muted, fontSize = 11.sp)
                Text(formatSonaviaTime(duration), color = muted, fontSize = 11.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { actions.onUIEvent(UIEvent.Backward) }) {
                Icon(SimpIcons.SkipPrevious, contentDescription = "Sebelumnya", tint = ink, modifier = Modifier.size(30.dp))
            }
            PlayPauseButton(
                isPlaying = state.controllerState.isPlaying,
                modifier = Modifier.size(68.dp),
                tint = Color(0xFF0B1216),
            ) {
                actions.onUIEvent(UIEvent.PlayPause)
            }
            IconButton(onClick = { actions.onUIEvent(UIEvent.Forward) }) {
                Icon(SimpIcons.SkipNext, contentDescription = "Berikutnya", tint = ink, modifier = Modifier.size(30.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlayerUtilityAction(
                label = "Lirik",
                icon = SimpIcons.Lyrics,
                onClick = actions.onShowFullscreenLyrics,
                modifier = Modifier.weight(1f),
            )
            PlayerUtilityAction(
                label = "Antrean",
                icon = SimpIcons.QueueMusic,
                onClick = actions.onShowQueue,
                modifier = Modifier.weight(1f),
            )
            PlayerUtilityAction(
                label = "Info",
                icon = SimpIcons.PlayArrow,
                onClick = actions.onShowInfo,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.audioQualityLabel?.let {
                Surface(color = surface, shape = CircleShape) {
                    Text(it, color = muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }
            Surface(color = surface, shape = CircleShape) {
                Text("SUMBER AUDIO", color = muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
            }
        }
    }
}

@Composable
private fun PlayerUtilityAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF121C22),
        contentColor = Color(0xFFE8EEF1),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(label, fontSize = 11.sp)
        }
    }
}

private fun formatSonaviaTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L)
    return "%02d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}
