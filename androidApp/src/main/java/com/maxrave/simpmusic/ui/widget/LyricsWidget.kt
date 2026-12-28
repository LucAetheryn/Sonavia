package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maxrave.common.Config
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/** 4x2 lyric surface; only the active timestamped line is emphasized. */
class LyricsWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private suspend fun updateWidget(context: Context) {
        val manager = androidx.glance.appwidget.GlanceAppWidgetManager(context)
        manager.getGlanceIds(this@LyricsWidget.javaClass).forEach { glanceId ->
            this@LyricsWidget.update(context, glanceId)
        }
    }

    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch {
            // Rebuild only when the track, its lyrics or the active line changes (never per tick).
            combine(
                sharedViewModel.nowPlayingScreenData,
                sharedViewModel.timeline,
            ) { screen, timeline ->
                val payload = screen.lyricsData?.lyrics
                val lines = payload?.lines.orEmpty()
                val synced =
                    payload?.syncType.equals("LINE_SYNCED", ignoreCase = true) ||
                        payload?.syncType.equals("SYLLABLE_SYNCED", ignoreCase = true)
                val index =
                    if (lines.isEmpty() || !synced || timeline.current < 0L) {
                        0
                    } else {
                        lines.indexOfLast {
                            (it.startTimeMs.toLongOrNull() ?: Long.MAX_VALUE) <= timeline.current
                        }.coerceAtLeast(0)
                    }
                Triple(screen.nowPlayingTitle, lines.size, index)
            }.distinctUntilChanged().collectLatest { updateWidget(context) }
        }

        provideContent {
            GlanceTheme {
                val screen by sharedViewModel.nowPlayingScreenData.collectAsState()
                val timeline by sharedViewModel.timeline.collectAsState()
                val widgetSize = LocalSize.current
                val darkMode =
                    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)
                val lyricPayload = screen.lyricsData?.lyrics
                val lines = lyricPayload?.lines.orEmpty()
                val hasTrack = screen.nowPlayingTitle.isNotBlank()
                val isSynced =
                    lyricPayload?.syncType.equals("LINE_SYNCED", ignoreCase = true) ||
                        lyricPayload?.syncType.equals("SYLLABLE_SYNCED", ignoreCase = true)
                val currentIndex =
                    if (lines.isEmpty()) {
                        -1
                    } else if (!isSynced || timeline.current < 0L) {
                        0
                    } else {
                        lines.indexOfLast {
                            (it.startTimeMs.toLongOrNull() ?: Long.MAX_VALUE) <= timeline.current
                        }.coerceAtLeast(0)
                    }
                val previousLine = lines.getOrNull(currentIndex - 1)?.words.orEmpty()
                val activeLine = lines.getOrNull(currentIndex)?.words.orEmpty()
                val nextLine = lines.getOrNull(currentIndex + 1)?.words.orEmpty()
                val progress =
                    (if (timeline.total > 0L) {
                        timeline.current.coerceIn(0L, timeline.total).toFloat() / timeline.total
                    } else {
                        0f
                    }).coerceIn(0f, 1f)
                val progressTrackWidth =
                    (widgetSize.width - 32.dp - 8.dp - 84.dp).coerceAtLeast(1.dp)

                Column(
                    modifier =
                        GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(palette.surface))
                            .cornerRadius(24.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "LIRIK",
                            style = TextStyle(
                                color = ColorProvider(palette.secondaryText),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        if (isSynced) {
                            Text(
                                text = "● SINKRON",
                                style = TextStyle(
                                    color = ColorProvider(palette.accent),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    Spacer(GlanceModifier.defaultWeight())
                    if (lines.isNotEmpty()) {
                        Column(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = previousLine.ifBlank { " " },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 10.sp,
                                ),
                            )
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = GlanceModifier.width(3.dp).height(24.dp)
                                        .background(ColorProvider(palette.accent))
                                        .cornerRadius(2.dp),
                                ) {}
                                Spacer(GlanceModifier.width(9.dp))
                                Text(
                                    text = activeLine.ifBlank { "…" },
                                    maxLines = 2,
                                    style = TextStyle(
                                        color = ColorProvider(palette.primaryText),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            Text(
                                text = nextLine.ifBlank { " " },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 10.sp,
                                ),
                            )
                        }
                    } else {
                        Column(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (hasTrack) "Lirik belum tersedia" else "Belum ada yang diputar",
                                maxLines = 2,
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 13.sp,
                                ),
                            )
                        }
                    }
                    Spacer(GlanceModifier.defaultWeight())

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                GlanceModifier
                                    .fillMaxWidth()
                                    .defaultWeight()
                                    .height(3.dp)
                                    .background(ColorProvider(palette.border))
                                    .cornerRadius(2.dp),
                        ) {
                            Box(
                                modifier =
                                    GlanceModifier
                                        .width(progressTrackWidth * progress)
                                        .height(3.dp)
                                        .background(ColorProvider(palette.accent))
                                        .cornerRadius(2.dp),
                            ) {}
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        Text(
                            text = "${timeline.current.coerceAtLeast(0L).asClock()} / ${timeline.total.coerceAtLeast(0L).asClock()}",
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

private fun Long.asClock(): String {
    val seconds = this / 1_000L
    return "%d:%02d".format(seconds / 60L, seconds % 60L)
}
