package com.maxrave.simpmusic.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maxrave.common.Config
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** A live shortcut to the user's actual locally stored liked songs. */
class FavoritesWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private val songRepository by inject<SongRepository>()
    private val sharedViewModel by inject<SharedViewModel>()

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val songs by songRepository.getLikedSongs().collectAsState(initial = emptyList())
                val maxRows = if (LocalSize.current.height < 150.dp) 2 else 4
                val visibleSongs = songs.take(maxRows)
                Column(
                    modifier = GlanceModifier.fillMaxSize()
                        .background(ColorProvider(Color(0xFF121C22)))
                        .padding(10.dp),
                ) {
                    Text(
                        "Favorit",
                        style = TextStyle(color = ColorProvider(Color(0xFFE8EEF1)), fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    if (visibleSongs.isEmpty()) {
                        Column(
                            modifier = GlanceModifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Belum ada lagu favorit", style = TextStyle(color = ColorProvider(Color(0xFF8FA0AA)), fontSize = 11.sp))
                        }
                    } else {
                        visibleSongs.forEach { song ->
                            Row(
                                modifier = GlanceModifier.fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { sharedViewModel.loadMediaItemFromTrack(song.toTrack(), Config.SONG_CLICK) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("♪", style = TextStyle(color = ColorProvider(Color(0xFFFF6A45)), fontSize = 16.sp))
                                Column(modifier = GlanceModifier.defaultWeight().padding(start = 8.dp)) {
                                    Text(song.title, maxLines = 1, style = TextStyle(color = ColorProvider(Color(0xFFE8EEF1)), fontSize = 11.sp, fontWeight = FontWeight.Medium))
                                    Text(song.artistName?.joinToString().orEmpty().ifBlank { "Artis tidak diketahui" }, maxLines = 1, style = TextStyle(color = ColorProvider(Color(0xFF8FA0AA)), fontSize = 9.sp))
                                }
                                Text("▶", style = TextStyle(color = ColorProvider(Color(0xFFFF6A45)), fontSize = 11.sp))
                            }
                        }
                    }
                }
            }
        }
    }
}
