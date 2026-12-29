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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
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
import com.maxrave.common.Config
import com.maxrave.simpmusic.MainActivity
import com.maxrave.simpmusic.R
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/**
 * Sampul album (2x2): the cover fills the whole card and a floating pill carries title and artist.
 * No transport controls here — those live in Playback / Kontrol cepat.
 */
class TurntableCoverWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact
    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch {
            sharedViewModel.nowPlayingScreenData.collectLatest { updateWidget(context) }
        }

        provideContent {
            val track by sharedViewModel.nowPlayingScreenData.collectAsState()
            val darkMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)
            var artwork by remember { mutableStateOf<Bitmap?>(null) }
            LaunchedEffect(track.thumbnailURL) {
                artwork = context.loadBitmap(track.thumbnailURL, track.thumbnailURL + "BIGGER", 512)
            }

            Box(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(palette.border))
                    .cornerRadius(24.dp)
                    .padding(1.dp)
                    .clickable(actionStartActivity<MainActivity>()),
            ) {
                Box(
                    modifier = GlanceModifier.fillMaxSize()
                        .background(ColorProvider(palette.surface))
                        .cornerRadius(23.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val cover = artwork
                    if (cover != null) {
                        Image(
                            provider = ImageProvider(cover),
                            contentDescription = track.nowPlayingTitle,
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier.fillMaxSize().cornerRadius(23.dp),
                        )
                    } else {
                        Image(
                            provider = ImageProvider(R.drawable.sonavia_logo_transparent),
                            contentDescription = "Sonavia",
                            modifier = GlanceModifier.size(56.dp),
                        )
                    }
                    Column(modifier = GlanceModifier.fillMaxSize().padding(8.dp)) {
                        Spacer(GlanceModifier.defaultWeight())
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().height(46.dp)
                                .background(ColorProvider(palette.surface.copy(alpha = 0.94f)))
                                .cornerRadius(18.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.sonavia_widget_signal),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                                modifier = GlanceModifier.size(14.dp),
                            )
                            Spacer(GlanceModifier.width(10.dp))
                            Column(modifier = GlanceModifier.defaultWeight()) {
                                Text(
                                    text = track.nowPlayingTitle.ifBlank { "Tidak ada lagu" },
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = ColorProvider(palette.primaryText),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = track.artistName.ifBlank { "Sonavia" },
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = ColorProvider(palette.secondaryText),
                                        fontSize = 11.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun updateWidget(context: Context) {
        GlanceAppWidgetManager(context).getGlanceIds(this@TurntableCoverWidget.javaClass).forEach { glanceId ->
            this@TurntableCoverWidget.update(context, glanceId)
        }
    }
}
