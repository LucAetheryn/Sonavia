package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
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
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/** Compact 2x1 transport controls using the shared, live player state. */
class QuickControlsWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private suspend fun updateWidget(context: Context) {
        val manager = androidx.glance.appwidget.GlanceAppWidgetManager(context)
        manager.getGlanceIds(this@QuickControlsWidget.javaClass).forEach { glanceId ->
            this@QuickControlsWidget.update(context, glanceId)
        }
    }

    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch {
            combine(
                sharedViewModel.controllerState,
                sharedViewModel.nowPlayingScreenData,
            ) { controller, track -> controller.isPlaying to track.nowPlayingTitle }
                .collectLatest { updateWidget(context) }
        }

        provideContent {
            GlanceTheme {
                val controller by sharedViewModel.controllerState.collectAsState()
                val track by sharedViewModel.nowPlayingScreenData.collectAsState()
                val darkMode =
                    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)

                Row(
                    modifier =
                        GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(palette.surface))
                            .cornerRadius(24.dp)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier =
                            GlanceModifier
                                .defaultWeight()
                                .clickable(actionStartActivity<MainActivity>()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = track.nowPlayingTitle.ifBlank { "Belum ada yang diputar" },
                            maxLines = 1,
                            style =
                                TextStyle(
                                    color = ColorProvider(palette.primaryText),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                        )
                        Text(
                            text = track.artistName.ifBlank { "Sonavia" },
                            maxLines = 1,
                            style =
                                TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 9.sp,
                                ),
                        )
                    }
                    Spacer(GlanceModifier.width(4.dp))
                    Image(
                        provider =
                            ImageProvider(
                                if (controller.isPlaying) R.drawable.rounded_pause_24
                                else R.drawable.rounded_play_arrow_24,
                            ),
                        contentDescription = if (controller.isPlaying) "Jeda" else "Putar",
                        colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                        modifier =
                            GlanceModifier
                                .size(48.dp)
                                .padding(12.dp)
                                .clickable {
                                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                },
                    )
                    Image(
                        provider = ImageProvider(R.drawable.rounded_fast_forward_24),
                        contentDescription = "Berikutnya",
                        colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                        modifier =
                            GlanceModifier
                                .size(48.dp)
                                .padding(12.dp)
                                .clickable {
                                    sharedViewModel.onUIEvent(UIEvent.Next)
                                },
                    )
                }
            }
        }
    }
}
