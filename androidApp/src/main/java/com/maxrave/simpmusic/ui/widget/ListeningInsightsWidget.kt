package com.maxrave.simpmusic.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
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
import com.maxrave.common.Config
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.R
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/** Compact 2x2 listening summary; every value and bar comes from the local analytics database. */
class ListeningInsightsWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact
    private val analyticsRepository by inject<AnalyticsRepository>()
    private val songRepository by inject<SongRepository>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch { refresh(context) }
        provideContent {
            GlanceTheme {
                var weeklyMinutes by remember { mutableStateOf<Long?>(null) }
                var dailyPlays by remember { mutableStateOf(List(7) { 0 }) }
                var discovered by remember { mutableStateOf<SongEntity?>(null) }
                var discoveredArt by remember { mutableStateOf<Bitmap?>(null) }

                LaunchedEffect(Unit) {
                    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                    val year = analyticsRepository.getListeningYear(now.year)
                    val days = (0..6).map { offset -> now.date.minus(DatePeriod(days = 6 - offset)) }
                    dailyPlays = days.map { year.playsByDay[it] ?: 0 }
                    val period = analyticsRepository.getPeriodStats(
                        LocalDateTime(days.first(), LocalTime(0, 0)),
                        now,
                    )
                    weeklyMinutes = period.listenedSeconds / 60
                    val top = analyticsRepository.queryTopPlayedSongsLastXDays(7).firstOrNull().orEmpty().firstOrNull()
                    if (top != null) {
                        discovered = songRepository.getSongsByListVideoId(listOf(top.videoId)).firstOrNull()?.firstOrNull()
                        discoveredArt = discovered?.let { context.loadBitmap(it.thumbnails, "INSIGHT-${it.videoId}", 160) }
                    }
                }

                val palette = SonaviaWidgetTheme.forSystemDarkMode(
                    (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                        android.content.res.Configuration.UI_MODE_NIGHT_YES,
                )
                SonaviaWidgetCard(palette, contentPadding = 14.dp, contentPaddingVertical = 12.dp) {
                    SonaviaWidgetHeader("Wawasan", R.drawable.sonavia_widget_signal, palette)
                    Row(
                        modifier = GlanceModifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            weeklyMinutes?.toString() ?: "—",
                            style = TextStyle(color = ColorProvider(palette.primaryText), fontSize = 30.sp, fontWeight = FontWeight.Bold),
                        )
                        Spacer(GlanceModifier.width(6.dp))
                        Text("menit", style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 13.sp))
                    }
                    Text(
                        "Didengar minggu ini",
                        style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 11.sp),
                    )
                    val maxPlays = (dailyPlays.maxOrNull() ?: 0).coerceAtLeast(1)
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().height(34.dp).padding(top = 2.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        dailyPlays.forEachIndexed { index, count ->
                            if (index > 0) Spacer(GlanceModifier.width(4.dp))
                            val barHeight = 10.dp + (20.dp * (count.toFloat() / maxPlays.toFloat()))
                            // Weighted columns keep all seven bars (and today's orange bar) visible at any widget width.
                            Box(
                                modifier = GlanceModifier.defaultWeight().height(barHeight)
                                    .background(ColorProvider(if (index == 6) palette.accent else palette.chartBar))
                                    .cornerRadius(4.dp),
                            ) {}
                        }
                    }
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (discoveredArt != null) {
                            Image(
                                provider = ImageProvider(discoveredArt!!),
                                contentDescription = discovered?.title ?: "Lagu baru ditemukan",
                                contentScale = ContentScale.Crop,
                                modifier = GlanceModifier.size(32.dp).cornerRadius(8.dp),
                            )
                        } else {
                            Box(
                                modifier = GlanceModifier.size(32.dp).background(ColorProvider(palette.elevated)).cornerRadius(8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    provider = ImageProvider(R.drawable.sonavia_logo_transparent),
                                    contentDescription = "Sampul lagu",
                                    modifier = GlanceModifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = GlanceModifier.defaultWeight().padding(start = 8.dp)) {
                            Text("Baru ditemukan", style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 10.sp))
                            Text(
                                discovered?.let { "${it.title} · ${it.artistName?.joinToString().orEmpty()}" } ?: "Belum ada lagu",
                                maxLines = 1,
                                style = TextStyle(color = ColorProvider(palette.primaryText), fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            )
                        }
                    }
                }
            }
        }
    }

    suspend fun refresh(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(this@ListeningInsightsWidget.javaClass).forEach { glanceId ->
            this@ListeningInsightsWidget.update(context, glanceId)
        }
    }
}