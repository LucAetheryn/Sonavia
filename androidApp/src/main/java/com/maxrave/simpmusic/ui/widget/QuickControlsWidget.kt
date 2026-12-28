package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.content.res.Configuration
import android.media.MediaRoute2Info
import android.media.MediaRouter2
import android.os.Build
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
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maxrave.common.Config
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

/** Dedicated 2x1 transport widget: play/pause, next and system audio output. */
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
                val darkMode =
                    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                        Configuration.UI_MODE_NIGHT_YES
                val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)
                val outputName = activeAudioOutputName(context)

                Column(
                    modifier =
                        GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(palette.surface))
                            .cornerRadius(24.dp)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Kontrol cepat",
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(palette.primaryText),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Text(
                            text = outputName,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(palette.secondaryText),
                                fontSize = 8.sp,
                            ),
                        )
                    }
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            provider = ImageProvider(
                                if (controller.isPlaying) R.drawable.rounded_pause_24
                                else R.drawable.rounded_play_arrow_24,
                            ),
                            contentDescription = if (controller.isPlaying) "Jeda" else "Putar",
                            colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                            modifier = GlanceModifier.size(48.dp).clickable {
                                sharedViewModel.onUIEvent(UIEvent.PlayPause)
                            }.padding(12.dp),
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Image(
                            provider = ImageProvider(R.drawable.rounded_fast_forward_24),
                            contentDescription = "Berikutnya",
                            colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                            modifier = GlanceModifier.size(48.dp).clickable {
                                sharedViewModel.onUIEvent(UIEvent.Next)
                            }.padding(12.dp),
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Image(
                            provider = ImageProvider(R.drawable.rounded_graphic_eq_24),
                            contentDescription = "Pilih keluaran audio",
                            colorFilter = ColorFilter.tint(ColorProvider(palette.accent)),
                            modifier = GlanceModifier.size(48.dp)
                                .clickable(actionStartActivity<OutputPickerActivity>())
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun activeAudioOutputName(context: Context): String {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "Speaker perangkat"
    val route = runCatching {
        MediaRouter2.getInstance(context).systemController.selectedRoutes.firstOrNull()
    }.getOrNull() ?: return "Speaker perangkat"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        route.type == MediaRoute2Info.TYPE_BUILTIN_SPEAKER
    ) {
        return "Speaker perangkat"
    }
    return route.name.toString().takeIf { it.isNotBlank() } ?: "Speaker perangkat"
}
