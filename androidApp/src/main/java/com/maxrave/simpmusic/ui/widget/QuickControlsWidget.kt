package com.maxrave.simpmusic.ui.widget

import android.content.Context
import android.content.res.Configuration
import android.media.MediaRoute2Info
import android.media.MediaRouter2
import android.os.Build
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.action.clickable
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

class QuickControlsWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private val sharedViewModel by inject<SharedViewModel>()
    private val serviceScope by inject<CoroutineScope>(named(Config.SERVICE_SCOPE))

    private suspend fun updateWidget(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(QuickControlsWidget::class.java).forEach { update(context, it) }
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        serviceScope.launch {
            combine(sharedViewModel.controllerState, sharedViewModel.nowPlayingScreenData) { state, track ->
                state.isPlaying to track.nowPlayingTitle
            }.collectLatest { updateWidget(context) }
        }

        provideContent {
            GlanceTheme {
                val controller by sharedViewModel.controllerState.collectAsState()
                val darkMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
                val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)
                val output = activeAudioOutputName(context)

                SonaviaWidgetCard(palette, contentPadding = 14.dp, contentPaddingVertical = 8.dp) {
                    Column(modifier = GlanceModifier.fillMaxSize()) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "Kontrol cepat",
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(palette.primaryText),
                                    fontSize = 14.sp,
                                    fontWeight = androidx.glance.text.FontWeight.Medium,
                                ),
                            )
                            Spacer(GlanceModifier.defaultWeight())
                            Text(
                                output,
                                maxLines = 1,
                                style = TextStyle(
                                    color = ColorProvider(palette.secondaryText),
                                    fontSize = 11.sp,
                                ),
                            )
                        }
                        Spacer(GlanceModifier.defaultWeight())
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(GlanceModifier.defaultWeight())
                            SonaviaWidgetPlayPause(
                                controller.isPlaying,
                                palette,
                                if (controller.isPlaying) "Jeda" else "Putar",
                            ) { sharedViewModel.onUIEvent(UIEvent.PlayPause) }
                            Spacer(GlanceModifier.defaultWeight())
                            androidx.glance.Image(
                                provider = androidx.glance.ImageProvider(R.drawable.rounded_fast_forward_24),
                                contentDescription = "Berikutnya",
                                colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(palette.primaryText)),
                                modifier = GlanceModifier.size(48.dp).clickable {
                                    sharedViewModel.onUIEvent(UIEvent.Next)
                                }.padding(16.dp),
                            )
                            Spacer(GlanceModifier.defaultWeight())
                            SonaviaWidgetOutputButton(palette)
                            Spacer(GlanceModifier.defaultWeight())
                        }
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
    ) return "Speaker perangkat"
    return route.name.toString().takeIf { it.isNotBlank() } ?: "Speaker perangkat"
}
