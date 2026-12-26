package com.maxrave.simpmusic.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.LocalSize
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.GlanceAppWidgetManager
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
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.sp
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.request.error
import coil3.request.placeholder
import coil3.toBitmap
import com.kmpalette.rememberPaletteState
import com.maxrave.common.Config
import com.maxrave.simpmusic.MainActivity
import com.maxrave.simpmusic.R
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/**
 * A compact 2x2 widget: the artwork fills the tile with previous / play / next on a translucent
 * bar over its lower edge.
 *
 * The bar and the disc behind play are drawable backgrounds, not shapes painted into the
 * artwork. Two reasons: a drawable keeps its alpha through RemoteViews where a colour
 * background would come out opaque, and it scales with the layout — painting into the bitmap
 * tied it to the artwork's own scale, so resizing the widget pulled it away from the buttons.
 */
open class TurntableWidget :
    GlanceAppWidget(),
    KoinComponent {
    // Exact, not the default Single: with Single the composition is laid out against the
    // XML min sizes and the launcher then squeezes that rendering into whatever cells it
    // actually granted — non-uniformly on grids whose cells have a different aspect, which
    // is how every square in these widgets came out a rectangle on some launchers. Exact
    // re-composes per granted size, so the layout works with the truth.
    override val sizeMode: SizeMode = SizeMode.Exact

    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        serviceScope.launch {
            val controllerJob =
                launch {
                    sharedViewModel.controllerState.collectLatest { updateWidget(context) }
                }
            val nowPlayingJob =
                launch {
                    sharedViewModel.nowPlayingScreenData.collectLatest { updateWidget(context) }
                }
            controllerJob.join()
            nowPlayingJob.join()
        }

        provideContent {
            GlanceTheme {
                val controllerState by sharedViewModel.controllerState.collectAsState()
                val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsState()

                val paletteState = rememberPaletteState()
                var artwork by remember { mutableStateOf<Bitmap?>(null) }

                // Kept apart from [artwork] on purpose: the palette has to come from the
                // untouched cover. Running it on a cropped or round-cornered copy reads the
                // transparent corners as part of the image and lands on a different colour.
                var rawArtwork by remember { mutableStateOf<Bitmap?>(null) }
                var bgColor by remember { mutableStateOf(Color.Black) }

                val thumbUrl by remember { derivedStateOf { screenDataState.thumbnailURL } }
                var timelineState by remember { mutableStateOf(sharedViewModel.timeline.value) }

                LaunchedEffect(bgColor) { updateWidget(context) }

                // The shared timeline is sampled once per second so the launcher gets real playback
                // progress without inheriting the player's much faster internal polling cadence.
                LaunchedEffect(Unit) {
                    sharedViewModel.timeline.sample(1_000).collectLatest { timelineState = it }
                }

                LaunchedEffect(rawArtwork) {
                    rawArtwork?.asImageBitmap()?.let { paletteState.generate(it) }
                }

                LaunchedEffect(Unit) {
                    snapshotFlow { paletteState.palette }
                        .distinctUntilChanged()
                        .collectLatest { bgColor = it.getColorFromPalette() }
                }

                LaunchedEffect(thumbUrl) {
                    val request =
                        ImageRequest
                            .Builder(context)
                            .data(thumbUrl)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            // Shared cache key across the widgets so they all read the identical
                            // decoded bitmap; a separate key can hand back a differently scaled
                            // copy, which is enough for the palette to pick another colour.
                            .diskCacheKey(thumbUrl + "BIGGER")
                            .placeholder(R.drawable.holder)
                            .error(R.drawable.holder)
                            .allowHardware(false)
                            .build()
                    val loaded =
                        (SingletonImageLoader.get(context).execute(request) as? SuccessResult)
                            ?.image
                            ?.toBitmap()
                    rawArtwork = loaded
                    artwork = loaded
                }

                val widgetSize = LocalSize.current
                if (widgetSize.width > widgetSize.height * 1.7f && widgetSize.width < 200.dp) {
                    // 2 x 1: compact transport controls sized for the launcher's minimum width.
                    Row(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ImageProvider(R.drawable.widget_turntable_frame))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .clickable(actionStartActivity<MainActivity>(), rippleOverride = R.drawable.no_ripple),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = GlanceModifier.size(30.dp)
                                .background(ImageProvider(R.drawable.widget_preview_art))
                                .cornerRadius(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            artwork?.let {
                                Image(
                                    provider = ImageProvider(it),
                                    contentDescription = screenDataState.nowPlayingTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = GlanceModifier.fillMaxSize().cornerRadius(6.dp),
                                )
                            } ?: Image(
                                provider = ImageProvider(R.drawable.holder),
                                contentDescription = "Sonavia",
                                contentScale = ContentScale.Crop,
                                modifier = GlanceModifier.fillMaxSize().cornerRadius(6.dp),
                            )
                        }
                        Spacer(GlanceModifier.width(4.dp))
                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = screenDataState.nowPlayingTitle.ifBlank { "Tidak ada lagu" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFE8EEF1)),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = screenDataState.artistName.ifBlank { "Sonavia" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF8FA0AA)),
                                    fontSize = 8.sp,
                                ),
                            )
                        }
                        Image(
                            provider = if (controllerState.isPlaying) {
                                ImageProvider(R.drawable.rounded_pause_24)
                            } else {
                                ImageProvider(R.drawable.rounded_play_arrow_24)
                            },
                            contentDescription = if (controllerState.isPlaying) "Jeda" else "Putar",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFFF6A45))),
                            modifier = GlanceModifier.size(26.dp).padding(2.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                },
                        )
                        Image(
                            provider = ImageProvider(R.drawable.rounded_fast_forward_24),
                            contentDescription = "Berikutnya",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFFF6A45))),
                            modifier = GlanceModifier.size(24.dp).padding(2.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.Next)
                                },
                        )
                    }
                } else if (widgetSize.width > widgetSize.height * 1.7f) {
                    // 4 x 1: one slim row with artwork, track information and all controls.
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ImageProvider(R.drawable.widget_turntable_frame))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .clickable(actionStartActivity<MainActivity>(), rippleOverride = R.drawable.no_ripple),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                        Box(
                            modifier = GlanceModifier
                                .size(44.dp)
                                .background(ImageProvider(R.drawable.widget_preview_art))
                                .cornerRadius(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            artwork?.let {
                                Image(
                                    provider = ImageProvider(it),
                                    contentDescription = screenDataState.nowPlayingTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = GlanceModifier.fillMaxSize().cornerRadius(8.dp),
                                )
                            } ?: Image(
                                provider = ImageProvider(R.drawable.holder),
                                contentDescription = "Sonavia",
                                contentScale = ContentScale.Crop,
                                modifier = GlanceModifier.fillMaxSize().cornerRadius(8.dp),
                            )
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = screenDataState.nowPlayingTitle.ifBlank { "Tidak ada lagu diputar" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFEFE8DA)),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = screenDataState.artistName.ifBlank { "Sonavia" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFA59C8A)),
                                    fontSize = 10.sp,
                                ),
                            )
                        }
                        Image(
                            provider = ImageProvider(R.drawable.baseline_favorite_border_24),
                            contentDescription = "Sukai lagu",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                            modifier = GlanceModifier.size(24.dp).padding(3.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                                },
                        )
                        Image(
                            provider = ImageProvider(R.drawable.rounded_fast_rewind_24),
                            contentDescription = "Sebelumnya",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                            modifier = GlanceModifier.size(26.dp).padding(3.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.Previous)
                                },
                        )
                        Image(
                            provider = if (controllerState.isPlaying) {
                                ImageProvider(R.drawable.rounded_pause_24)
                            } else {
                                ImageProvider(R.drawable.rounded_play_arrow_24)
                            },
                            contentDescription = if (controllerState.isPlaying) "Jeda" else "Putar",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                            modifier = GlanceModifier.size(30.dp).padding(3.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                },
                        )
                        Image(
                            provider = ImageProvider(R.drawable.rounded_fast_forward_24),
                            contentDescription = "Berikutnya",
                            colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                            modifier = GlanceModifier.size(26.dp).padding(3.dp)
                                .clickable(rippleOverride = R.drawable.no_ripple) {
                                    sharedViewModel.onUIEvent(UIEvent.Next)
                                },
                        )
                        }
                        val progress = if (timelineState.total > 0L) {
                            (timelineState.current.toFloat() / timelineState.total.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(ColorProvider(Color(0x553F4548))),
                        ) {
                            if (progress > 0f) {
                                Box(
                                    modifier = GlanceModifier
                                        .width((widgetSize.width - 16.dp) * progress)
                                        .height(3.dp)
                                        .background(ColorProvider(Color(0xFFFF6A45))),
                                ) {}
                            }
                        }
                    }
                } else {
                    // 2 x 2: album art becomes the tile; controls sit on a compact lower strip.
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(Color(0xFF100E0B)))
                            .clickable(actionStartActivity<MainActivity>(), rippleOverride = R.drawable.no_ripple),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        artwork?.let {
                            Image(
                                provider = ImageProvider(it),
                                contentDescription = screenDataState.nowPlayingTitle,
                                contentScale = ContentScale.Crop,
                                modifier = GlanceModifier.fillMaxSize(),
                            )
                        } ?: Image(
                            provider = ImageProvider(R.drawable.holder),
                            contentDescription = "Sonavia",
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier.fillMaxSize(),
                        )
                        Column(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(ColorProvider(Color(0xD9100E0B)))
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = screenDataState.nowPlayingTitle.ifBlank { "Tidak ada lagu diputar" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFEFE8DA)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = screenDataState.artistName.ifBlank { "Sonavia" },
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFA59C8A)),
                                    fontSize = 9.sp,
                                ),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    provider = ImageProvider(R.drawable.baseline_favorite_border_24),
                                    contentDescription = "Sukai lagu",
                                    colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                                    modifier = GlanceModifier.size(24.dp).padding(3.dp)
                                        .clickable(rippleOverride = R.drawable.no_ripple) {
                                            sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                                        },
                                )
                                Image(
                                    provider = ImageProvider(R.drawable.rounded_fast_rewind_24),
                                    contentDescription = "Sebelumnya",
                                    colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                                    modifier = GlanceModifier.size(26.dp).padding(3.dp)
                                        .clickable(rippleOverride = R.drawable.no_ripple) {
                                            sharedViewModel.onUIEvent(UIEvent.Previous)
                                        },
                                )
                                Image(
                                    provider = if (controllerState.isPlaying) {
                                        ImageProvider(R.drawable.rounded_pause_24)
                                    } else {
                                        ImageProvider(R.drawable.rounded_play_arrow_24)
                                    },
                                    contentDescription = if (controllerState.isPlaying) "Jeda" else "Putar",
                                    colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                                    modifier = GlanceModifier.size(30.dp).padding(3.dp)
                                        .clickable(rippleOverride = R.drawable.no_ripple) {
                                            sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                        },
                                )
                                Image(
                                    provider = ImageProvider(R.drawable.rounded_fast_forward_24),
                                    contentDescription = "Berikutnya",
                                    colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFC9A96A))),
                                    modifier = GlanceModifier.size(26.dp).padding(3.dp)
                                        .clickable(rippleOverride = R.drawable.no_ripple) {
                                            sharedViewModel.onUIEvent(UIEvent.Next)
                                        },
                                )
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