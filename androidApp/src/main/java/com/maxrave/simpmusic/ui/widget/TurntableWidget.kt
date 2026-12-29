package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.SizeMode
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
import coil3.request.error
import coil3.request.placeholder
import coil3.toBitmap
import com.maxrave.common.Config
import com.maxrave.simpmusic.MainActivity
import com.maxrave.simpmusic.R
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

open class TurntableWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact
    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch {
            sharedViewModel.controllerState.collectLatest { updateWidget(context) }
        }
        serviceScope.launch {
            sharedViewModel.nowPlayingScreenData.collectLatest { updateWidget(context) }
        }

        provideContent {
            GlanceTheme {
                val controller by sharedViewModel.controllerState.collectAsState()
                val track by sharedViewModel.nowPlayingScreenData.collectAsState()
                val darkMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
                val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)
                var artwork by remember { mutableStateOf<Bitmap?>(null) }
                LaunchedEffect(track.thumbnailURL) {
                    val request = ImageRequest.Builder(context)
                        .data(track.thumbnailURL)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .networkCachePolicy(CachePolicy.DISABLED)
                        .diskCacheKey(track.thumbnailURL + "BIGGER")
                        .placeholder(R.drawable.sonavia_logo_transparent)
                        .error(R.drawable.sonavia_logo_transparent)
                        .allowHardware(false)
                        .build()
                    artwork = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)
                        ?.image?.toBitmap()
                }

                val widgetSize = androidx.glance.LocalSize.current
                when {
                    widgetSize.width > widgetSize.height * 1.7f && widgetSize.width < 200.dp -> {
                        SonaviaWidgetCard(palette, contentPadding = 12.dp, contentPaddingVertical = 2.dp) {
                            Column(modifier = GlanceModifier.fillMaxSize()) {
                                Row(
                                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = GlanceModifier.size(33.dp)
                                            .background(ColorProvider(palette.elevated))
                                            .cornerRadius(8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        artwork?.let {
                                            Image(
                                                ImageProvider(it),
                                                contentDescription = track.nowPlayingTitle,
                                                contentScale = ContentScale.Crop,
                                                modifier = GlanceModifier.fillMaxSize().cornerRadius(8.dp),
                                            )
                                        } ?: Image(
                                            ImageProvider(R.drawable.sonavia_logo_transparent),
                                            contentDescription = "Sampul Sonavia",
                                            modifier = GlanceModifier.size(20.dp),
                                        )
                                    }
                                    Spacer(GlanceModifier.width(12.dp))
                                    Column(
                                        modifier = GlanceModifier.defaultWeight(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            track.nowPlayingTitle.ifBlank { "Tidak ada lagu" },
                                            maxLines = 1,
                                            style = TextStyle(
                                                color = ColorProvider(palette.primaryText),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                        )
                                        Text(
                                            track.artistName.ifBlank { "Sonavia" },
                                            maxLines = 1,
                                            style = TextStyle(
                                                color = ColorProvider(palette.secondaryText),
                                                fontSize = 11.sp,
                                            ),
                                        )
                                    }
                                }
                                Row(
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                        ImageProvider(R.drawable.sonavia_widget_signal),
                                        contentDescription = null,
                                        colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(palette.accent)),
                                        modifier = GlanceModifier.size(12.dp),
                                    )
                                    Spacer(GlanceModifier.width(5.dp))
                                    Text(
                                        "Diputar",
                                        style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 12.sp),
                                    )
                                    Spacer(GlanceModifier.defaultWeight())
                                    SonaviaWidgetPlayPause(
                                        controller.isPlaying,
                                        palette,
                                        if (controller.isPlaying) "Jeda" else "Putar",
                                    ) { sharedViewModel.onUIEvent(UIEvent.PlayPause) }
                                    Spacer(GlanceModifier.width(12.dp))
                                    Image(
                                        ImageProvider(R.drawable.rounded_fast_forward_24),
                                        contentDescription = "Berikutnya",
                                        colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(palette.primaryText)),
                                        modifier = GlanceModifier.size(48.dp).clickable {
                                            sharedViewModel.onUIEvent(UIEvent.Next)
                                        }.padding(16.dp),
                                    )
                                }
                            }
                        }
                    }
                    widgetSize.width > widgetSize.height * 1.7f -> {
                        SonaviaWidgetCard(palette, contentPadding = 12.dp, contentPaddingVertical = 10.dp) {
                            Row(
                                modifier = GlanceModifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = GlanceModifier.size(64.dp)
                                        .background(ColorProvider(palette.elevated))
                                        .cornerRadius(10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    artwork?.let {
                                        Image(
                                            ImageProvider(it),
                                            contentDescription = track.nowPlayingTitle,
                                            contentScale = ContentScale.Crop,
                                            modifier = GlanceModifier.fillMaxSize().cornerRadius(10.dp),
                                        )
                                    } ?: Image(
                                        ImageProvider(R.drawable.sonavia_logo_transparent),
                                        contentDescription = "Sampul Sonavia",
                                        modifier = GlanceModifier.size(28.dp),
                                    )
                                }
                                Spacer(GlanceModifier.width(12.dp))
                                Column(
                                    modifier = GlanceModifier.defaultWeight().fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = GlanceModifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(
                                            modifier = GlanceModifier.defaultWeight(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                track.nowPlayingTitle.ifBlank { "Tidak ada lagu diputar" },
                                                maxLines = 1,
                                                style = TextStyle(
                                                    color = ColorProvider(palette.primaryText),
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Medium,
                                                ),
                                            )
                                            Text(
                                                track.artistName.ifBlank { "Sonavia" },
                                                maxLines = 1,
                                                style = TextStyle(
                                                    color = ColorProvider(palette.secondaryText),
                                                    fontSize = 12.sp,
                                                ),
                                            )
                                        }
                                        Image(
                                            ImageProvider(R.drawable.rounded_fast_rewind_24),
                                            contentDescription = "Sebelumnya",
                                            colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(palette.primaryText)),
                                            modifier = GlanceModifier.size(48.dp).clickable {
                                                sharedViewModel.onUIEvent(UIEvent.Previous)
                                            }.padding(16.dp),
                                        )
                                        SonaviaWidgetPlayPause(
                                            controller.isPlaying,
                                            palette,
                                            if (controller.isPlaying) "Jeda" else "Putar",
                                        ) { sharedViewModel.onUIEvent(UIEvent.PlayPause) }
                                        Image(
                                            ImageProvider(R.drawable.rounded_fast_forward_24),
                                            contentDescription = "Berikutnya",
                                            colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(palette.primaryText)),
                                            modifier = GlanceModifier.size(48.dp).clickable {
                                                sharedViewModel.onUIEvent(UIEvent.Next)
                                            }.padding(16.dp),
                                        )
                                    }
                                    val timeline = sharedViewModel.timeline.value
                                    val total = timeline.total.coerceAtLeast(0L)
                                    val current = timeline.current.coerceIn(0L, total)
                                    val fraction = if (total > 0L) current.toFloat() / total.toFloat() else 0f
                                    SonaviaWidgetProgress(
                                        fraction,
                                        widgetSize.width - 102.dp,
                                        formatWidgetTime(current),
                                        formatWidgetTime(total),
                                        palette,
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        // Keep the existing distinct 2x2 cover widget behavior intact.
                        Box(
                            modifier = GlanceModifier.fillMaxSize()
                                .background(ColorProvider(palette.canvas))
                                .clickable(actionStartActivity<MainActivity>()),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            artwork?.let {
                                Image(
                                    ImageProvider(it),
                                    contentDescription = track.nowPlayingTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = GlanceModifier.fillMaxSize(),
                                )
                            } ?: Image(
                                ImageProvider(R.drawable.sonavia_logo_transparent),
                                contentDescription = "Sampul Sonavia",
                                modifier = GlanceModifier.fillMaxSize(),
                            )
                            Column(
                                modifier = GlanceModifier.fillMaxWidth()
                                    .background(ColorProvider(palette.surface))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    track.nowPlayingTitle.ifBlank { "Tidak ada lagu diputar" },
                                    maxLines = 1,
                                    style = TextStyle(color = ColorProvider(palette.primaryText), fontSize = 11.sp),
                                )
                                Text(
                                    track.artistName.ifBlank { "Sonavia" },
                                    maxLines = 1,
                                    style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 9.sp),
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        ImageProvider(R.drawable.rounded_fast_rewind_24),
                                        contentDescription = "Sebelumnya",
                                        modifier = GlanceModifier.size(40.dp).clickable {
                                            sharedViewModel.onUIEvent(UIEvent.Previous)
                                        }.padding(10.dp),
                                    )
                                    SonaviaWidgetPlayPause(
                                        controller.isPlaying,
                                        palette,
                                        if (controller.isPlaying) "Jeda" else "Putar",
                                    ) { sharedViewModel.onUIEvent(UIEvent.PlayPause) }
                                    Image(
                                        ImageProvider(R.drawable.rounded_fast_forward_24),
                                        contentDescription = "Berikutnya",
                                        modifier = GlanceModifier.size(40.dp).clickable {
                                            sharedViewModel.onUIEvent(UIEvent.Next)
                                        }.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun updateWidget(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(this@TurntableWidget.javaClass).forEach { glanceId ->
            this@TurntableWidget.update(context, glanceId)
        }
    }
}

private fun formatWidgetTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
