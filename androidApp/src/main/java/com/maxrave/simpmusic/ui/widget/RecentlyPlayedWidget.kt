package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.graphics.Bitmap
import android.content.res.Configuration
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.maxrave.common.Config
import com.maxrave.domain.data.model.RecentlyPlayedTrack
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.R
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

/** Three most recent local playback events; artwork is read from Coil's cache only. */
class RecentlyPlayedWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private val songRepository by inject<SongRepository>()
    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    private suspend fun updateWidget(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(this@RecentlyPlayedWidget.javaClass).forEach { glanceId ->
            this@RecentlyPlayedWidget.update(context, glanceId)
        }
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val recentTracks = songRepository.getRecentlyPlayedTracks(3)

        serviceScope.launch {
            sharedViewModel.nowPlayingScreenData
                .map { it.nowPlayingTitle to it.artistName }
                .distinctUntilChanged()
                .drop(1)
                .collectLatest { updateWidget(context) }
        }

        provideContent {
            GlanceTheme {
                var artworkBitmaps by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }

                LaunchedEffect(recentTracks) {
                    val loaded = mutableMapOf<String, Bitmap>()
                    recentTracks.forEach { track ->
                        val artworkUrl = track.artwork
                        if (!artworkUrl.isNullOrBlank()) {
                            val request =
                                ImageRequest.Builder(context)
                                    .data(artworkUrl)
                                    .diskCacheKey(artworkUrl + "BIGGER")
                                    .memoryCachePolicy(CachePolicy.READ_ONLY)
                                    .diskCachePolicy(CachePolicy.READ_ONLY)
                                    .networkCachePolicy(CachePolicy.DISABLED)
                                    .allowHardware(false)
                                    .build()
                            val bitmap =
                                (SingletonImageLoader.get(context).execute(request) as? SuccessResult)
                                    ?.image
                                    ?.toBitmap()
                            if (bitmap != null) loaded[artworkUrl] = bitmap
                        }
                    }
                    artworkBitmaps = loaded
                }

                val palette = SonaviaWidgetTheme.forSystemDarkMode(
                    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES,
                )
                val timeZone = TimeZone.currentSystemDefault()
                val now = Clock.System.now()
                val localNow = now.toLocalDateTime(timeZone)

                Column(
                    modifier =
                        GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(palette.surface))
                            .cornerRadius(20.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().height(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Baru diputar",
                            style = TextStyle(
                                color = ColorProvider(palette.primaryText),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Text(
                            text = "HARI INI",
                            style = TextStyle(
                                color = ColorProvider(palette.accent),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }

                    if (recentTracks.isEmpty()) {
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Belum ada riwayat putar",
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 11.sp,
                                ),
                            )
                        }
                    } else {
                        recentTracks.forEach { track ->
                            Row(
                                modifier =
                                    GlanceModifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clickable {
                                            serviceScope.launch {
                                                songRepository.getSongById(track.videoId)
                                                    .firstOrNull()
                                                    ?.let { song ->
                                                        sharedViewModel.loadMediaItemFromTrack(
                                                            song.toTrack(),
                                                            Config.SONG_CLICK,
                                                        )
                                                    }
                                            }
                                        },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val bitmap = track.artwork?.let(artworkBitmaps::get)
                                if (bitmap != null) {
                                    Image(
                                        provider = ImageProvider(bitmap),
                                        contentDescription = "Sampul ${track.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = GlanceModifier.size(36.dp).cornerRadius(7.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = GlanceModifier.size(36.dp)
                                            .background(ColorProvider(palette.elevated))
                                            .cornerRadius(7.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            provider = ImageProvider(R.drawable.sonavia_logo_transparent),
                                            contentDescription = "Sampul ${track.title}",
                                            modifier = GlanceModifier.size(22.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = GlanceModifier.defaultWeight().padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = track.title.ifBlank { "Tanpa judul" },
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = ColorProvider(palette.primaryText),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    )
                                    Text(
                                        text = track.artist.ifBlank { "Artis tidak diketahui" },
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = ColorProvider(palette.secondaryText),
                                            fontSize = 9.sp,
                                        ),
                                    )
                                }
                                Spacer(GlanceModifier.width(6.dp))
                                Text(
                                    text = track.timeLabel(now, localNow, timeZone),
                                    style = TextStyle(
                                        color = ColorProvider(palette.secondaryText),
                                        fontSize = 8.sp,
                                    ),
                                )
                            }
                        }
                        if (recentTracks.size < 3) {
                            Text(
                                text = "Putar lagu lain untuk mengisi riwayat",
                                maxLines = 1,
                                modifier = GlanceModifier.padding(top = 2.dp),
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 8.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun RecentlyPlayedTrack.timeLabel(
    now: kotlin.time.Instant,
    localNow: LocalDateTime,
    timeZone: TimeZone,
): String {
    if (playedAt.date != localNow.date) {
        return "%02d:%02d".format(playedAt.hour, playedAt.minute)
    }
    val elapsed = now - playedAt.toInstant(timeZone)
    return when {
        elapsed < 2.minutes -> "Baru saja"
        elapsed < 60.minutes -> "${elapsed.inWholeMinutes.coerceAtLeast(2)} mnt lalu"
        else -> "%02d:%02d".format(playedAt.hour, playedAt.minute)
    }
}
