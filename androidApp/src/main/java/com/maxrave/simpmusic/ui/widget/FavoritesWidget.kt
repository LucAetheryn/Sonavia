package com.maxrave.simpmusic.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maxrave.common.Config
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.R
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Three live favourites, rendered with the shared Sonavia widget card and header. */
class FavoritesWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact
    private val songRepository by inject<SongRepository>()
    private val sharedViewModel by inject<SharedViewModel>()

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val songs by songRepository.getLikedSongs().collectAsState(initial = emptyList())
                var artwork by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }

                LaunchedEffect(songs) {
                    artwork = songs.take(3).mapNotNull { song ->
                        context.loadBitmap(song.thumbnails, "FAV-${song.videoId}", 160)
                            ?.let { song.videoId to it }
                    }.toMap()
                }

                val palette = SonaviaWidgetTheme.forSystemDarkMode(
                    (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                        android.content.res.Configuration.UI_MODE_NIGHT_YES,
                )

                SonaviaWidgetCard(palette, contentPadding = 16.dp, contentPaddingVertical = 12.dp) {
                    SonaviaWidgetHeader("Favorit", R.drawable.sonavia_widget_favorite, palette)
                    Spacer(GlanceModifier.height(4.dp))
                    val visible = songs.take(3)
                    if (visible.isEmpty()) {
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "Belum ada lagu favorit",
                                style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 11.sp),
                            )
                        }
                    } else {
                        visible.forEach { song ->
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().height(48.dp)
                                    .clickable { sharedViewModel.loadMediaItemFromTrack(song.toTrack(), Config.SONG_CLICK) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val cover = artwork[song.videoId]
                                if (cover != null) {
                                    Image(
                                        provider = ImageProvider(cover),
                                        contentDescription = "Sampul ${song.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = GlanceModifier.size(34.dp).cornerRadius(8.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = GlanceModifier.size(34.dp)
                                            .background(ColorProvider(palette.elevated))
                                            .cornerRadius(8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            provider = ImageProvider(R.drawable.sonavia_logo_transparent),
                                            contentDescription = "Sampul ${song.title}",
                                            modifier = GlanceModifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = GlanceModifier.defaultWeight().padding(start = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        song.title,
                                        maxLines = 1,
                                        style = TextStyle(
                                            color = ColorProvider(palette.primaryText),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    )
                                    Text(
                                        song.artistName?.joinToString().orEmpty().ifBlank { "Artis tidak diketahui" },
                                        maxLines = 1,
                                        style = TextStyle(color = ColorProvider(palette.secondaryText), fontSize = 11.sp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}