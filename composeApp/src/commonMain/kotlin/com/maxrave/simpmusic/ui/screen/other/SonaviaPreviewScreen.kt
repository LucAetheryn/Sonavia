package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.animation.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.data.player.GenericCastState
import com.maxrave.domain.mediaservice.handler.ControlState
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.extension.GradientAngle
import com.maxrave.simpmusic.extension.GradientOffset
import com.maxrave.simpmusic.ui.icon.KeyboardArrowDown
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentSonavia
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.ui.screen.player.content.SliderHandover
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData

/**
 * Layar pratinjau berisi data contoh. Dipakai CI (emulator tanpa internet) untuk memotret layar yang
 * biasanya butuh lagu yang sedang diputar. Tidak membaca atau menulis data pengguna.
 */
@Composable
fun SonaviaPreviewScreen(kind: String) {
    when (kind) {
        "receipt-tracks-white" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("tracks", "white")
        "receipt-tracks-ivory" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("tracks", "ivory")
        "receipt-tracks-dark" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("tracks", "dark")
        "receipt-artists-white" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("artists", "white")
        "receipt-artists-ivory" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("artists", "ivory")
        "receipt-artists-dark" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("artists", "dark")
        "receipt-albums-white" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("albums", "white")
        "receipt-albums-ivory" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("albums", "ivory")
        "receipt-albums-dark" -> com.maxrave.simpmusic.ui.screen.home.analytics.SonaviaReceiptPreview("albums", "dark")
        "widget" -> com.maxrave.simpmusic.ui.screen.home.WidgetGalleryPreview()
        "bersama" -> com.maxrave.simpmusic.ui.screen.home.ListenTogetherPreview()
        "analytics" -> com.maxrave.simpmusic.ui.screen.home.analytics.AnalyticsOverviewPreview()
        "info" -> com.maxrave.simpmusic.ui.screen.home.InfoSonaviaPreview()
        "profile", "profile-avatar", "profile-avatar-sheet", "profile-avatar-photo", "profile-cover-sheet", "profile-cover-photo", "profile-kamu-in", "profile-kamu-cover-photo", "profile-kamu-out", "profile-username", "profile-delete", "public-profile-on", "public-profile-off", "account-hub-in", "account-hub-out" -> SonaviaProfileCiPreview(kind)
        "player" -> SonaviaPlayerPreview()
        "jalur" -> {
            SonaviaPlayerPreview()
            com.maxrave.simpmusic.ui.screen.player.content.SonaviaSignalPathDialog(
                qualityLabel = "128 kbps · 48 kHz",
                format = previewFormat(),
                onDismiss = {},
            )
        }
        else -> SonaviaPlayerPreview()
    }
}

private fun previewFormat() =
    com.maxrave.domain.data.entities.NewFormatEntity(
        videoId = "contoh",
        itag = 251,
        mimeType = "audio/webm; codecs=\"opus\"",
        codecs = "opus",
        bitrate = 128_000,
        sampleRate = 48_000,
        contentLength = 3_400_000L,
        loudnessDb = -2.4f,
        lengthSeconds = 214,
        playbackTrackingVideostatsPlaybackUrl = null,
        playbackTrackingAtrUrl = null,
        playbackTrackingVideostatsWatchtimeUrl = null,
        cpn = null,
    )

@Composable
private fun SonaviaPlayerPreview() {
    val pager = rememberPagerState(pageCount = { 1 })
    val state =
        NowPlayingContentState(
            screenData =
                NowPlayingScreenData(
                    playlistName = "Jalur Malam",
                    nowPlayingTitle = "Lampu Kota",
                    artistName = "Contoh Artis",
                    isVideo = false,
                    thumbnailURL = null,
                ),
            controllerState =
                ControlState(
                    isPlaying = true,
                    isShuffle = true,
                    repeatState = RepeatState.All,
                    isLiked = true,
                    isNextAvailable = true,
                    isPreviousAvailable = true,
                    isCrossfading = false,
                    volume = 0.8f,
                ),
            timelineState = TimeLine(current = 84_000L, total = 214_000L, bufferedPercent = 60, loading = false),
            timelineFlow = kotlinx.coroutines.flow.MutableStateFlow(TimeLine(84_000L, 214_000L, 60, false)),
            likeStatus = true,
            youTubeLikePending = false,
            castState = GenericCastState.NOT_CASTING,
            shouldShowVideo = false,
            isUserLoggedIn = false,
            artworkQueue = emptyList(),
            currentOrderIndex = 0,
            artworkPagerState = pager,
            startColor = remember { Animatable(Color(0xFF0A0907)) },
            endColor = remember { Animatable(Color(0xFF0A0907)) },
            spotShadowColor = Color.Transparent,
            gradientOffset = GradientOffset(GradientAngle.CW45),
            crossfadeLight = remember { mutableStateOf(Color.Transparent) },
            outgoingCover = null,
            incomingCover = null,
            sliderValue = 84f / 214f * 100f,
            sliderHandover = remember { SliderHandover() },
            currentLyricLineIndex = 0,
            showControlLayout = true,
            controlLayoutAlpha = 1f,
            showHideMiddleLayout = true,
            shouldShowToolbar = true,
            isInPipMode = false,
            mainScrollState = remember { ScrollState(0) },
            isExpanded = true,
            dismissIcon = SimpIcons.KeyboardArrowDown,
            audioQualityLabel = "128 kbps · 48 kHz",
            audioFormat = previewFormat(),
        )
    val noop: () -> Unit = {}
    val actions =
        NowPlayingContentActions(
            onUIEvent = {},
            onSeekToQueueIndex = {},
            onArtworkBitmap = {},
            onSliderChange = {},
            onSliderChangeFinished = noop,
            onToggleControls = noop,
            onNavigateToArtist = noop,
            onOpenListenTogether = noop,
            onAddToYouTubeLiked = noop,
            onShowMoreSheet = noop,
            onShowQueue = noop,
            onShowInfo = noop,
            onShowAudioOutput = noop,
            onShowSleepTimer = noop,
            onShowAddToPlaylist = noop,
            onShowComments = noop,
            onWriteComment = {},
            onShowFullscreenLyrics = noop,
            onShowVoteDialog = noop,
            onLyricsOffsetChange = {},
            onEnterFullscreenVideo = noop,
            onDismiss = noop,
            onToolbarVisibilityChange = {},
            onMoveQueueItem = { _, _ -> },
            onRemoveQueueItem = {},
            onQueueItemMore = { _, _ -> },
        )
    NowPlayingContentSonavia(state = state, actions = actions)
}
