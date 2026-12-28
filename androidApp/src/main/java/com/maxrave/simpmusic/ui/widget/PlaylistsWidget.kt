package com.maxrave.simpmusic.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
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
import coil3.toBitmap
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.utils.FilterState
import com.maxrave.simpmusic.MainActivity
import com.maxrave.simpmusic.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File

private val PLAYLIST_TILE_WIDTH = 109.dp
private val PLAYLIST_TILE_HEIGHT = 132.dp
private val PLAYLIST_COVER_WIDTH = 97.dp
private val PLAYLIST_COVER_HEIGHT = 77.dp

private data class LocalPlaylistWidgetItem(
    val playlist: LocalPlaylistEntity,
    val songCount: Int,
    val cover: Bitmap?,
)

/**
 * Local playlist shortcuts. The widget deliberately reads only Room data and files already
 * cached by the app; it never asks Coil or a network source to download artwork.
 */
class PlaylistsWidget : GlanceAppWidget(), KoinComponent {
    override val sizeMode: SizeMode = SizeMode.Exact

    private val localPlaylistRepository by inject<LocalPlaylistRepository>()

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val playlists by localPlaylistRepository.getAllLocalPlaylists()
                .collectAsState(initial = emptyList())
            var items by remember { mutableStateOf<List<LocalPlaylistWidgetItem>>(emptyList()) }

            LaunchedEffect(playlists) {
                items = playlists
                    .sortedByDescending { it.inLibrary }
                    .take(3)
                    .map { playlist ->
                        val tracks = localPlaylistRepository.getFullPlaylistTracks(
                            playlist.id,
                            FilterState.CustomOrder,
                        )
                        val firstVideoId = tracks.firstOrNull()?.videoId
                            ?: playlist.tracks?.firstOrNull()
                        LocalPlaylistWidgetItem(
                            playlist = playlist,
                            songCount = playlist.tracks?.size ?: tracks.size,
                            cover = context.readPlaylistArtwork(playlist.thumbnail, firstVideoId),
                        )
                    }
            }

            val darkMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            val palette = SonaviaWidgetTheme.forSystemDarkMode(darkMode)

            SonaviaWidgetCard(
                palette = palette,
                contentPadding = 14.dp,
                contentPaddingVertical = 14.dp,
            ) {
                SonaviaWidgetHeader(
                    title = "Koleksi playlist",
                    icon = R.drawable.sonavia_widget_list,
                    palette = palette,
                    trailing = "${items.size} PLAYLIST",
                )
                Spacer(GlanceModifier.height(6.dp))

                if (items.isEmpty()) {
                    Box(
                        modifier = GlanceModifier.fillMaxWidth().height(80.dp)
                            .clickable(actionStartActivity<MainActivity>()),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Belum ada playlist",
                            style = TextStyle(
                                color = ColorProvider(palette.secondaryText),
                                fontSize = 12.sp,
                            ),
                        )
                    }
                } else {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items.forEachIndexed { index, item ->
                            if (index > 0) Spacer(GlanceModifier.width(8.dp))
                            PlaylistTile(item, palette) {
                                context.openLocalPlaylist(item.playlist.id)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistTile(
    item: LocalPlaylistWidgetItem,
    palette: SonaviaWidgetPalette,
    onClick: () -> Unit,
) {
    Column(
        modifier = GlanceModifier
            .size(PLAYLIST_TILE_WIDTH, PLAYLIST_TILE_HEIGHT)
            .background(ColorProvider(palette.elevated))
            .cornerRadius(12.dp)
            .clickable(onClick)
            .padding(6.dp),
    ) {
        Image(
            provider = item.cover?.let { ImageProvider(it) } ?: ImageProvider(R.drawable.sonavia_logo_transparent),
            contentDescription = "Sampul playlist ${item.playlist.title}",
            contentScale = ContentScale.Crop,
            modifier = GlanceModifier
                .size(PLAYLIST_COVER_WIDTH, PLAYLIST_COVER_HEIGHT)
                .cornerRadius(8.dp),
        )
        Text(
            text = item.playlist.title,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(palette.primaryText),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            modifier = GlanceModifier.fillMaxWidth().padding(top = 4.dp),
        )
        Text(
            text = "${item.songCount} lagu",
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(palette.secondaryText),
                fontSize = 11.sp,
            ),
            modifier = GlanceModifier.fillMaxWidth(),
        )
    }
}

/** Resolve only local file artwork: playlist custom cover first, then cached first-song art. */
private fun Context.readPlaylistArtwork(
    thumbnail: String?,
    firstVideoId: String?,
): Bitmap? {
    val localThumbnail = thumbnail
        ?.takeIf { it.isNotBlank() && !it.startsWith("http", ignoreCase = true) }
        ?.let { value ->
            runCatching {
                val file = if (value.startsWith("file:", ignoreCase = true)) {
                    File(Uri.parse(value).path.orEmpty())
                } else {
                    File(value)
                }
                if (file.isFile) file else null
            }.getOrNull()
        }

    val cachedSongCover = firstVideoId
        ?.takeIf { it.isNotBlank() }
        ?.let { File(cacheDir, "widget_art/$it.jpg") }
        ?.takeIf { it.isFile }

    return (localThumbnail ?: cachedSongCover)?.let { file ->
        runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.let { bitmap ->
                val maxDimension = maxOf(bitmap.width, bitmap.height)
                if (maxDimension <= 512) bitmap else {
                    val sample = (maxDimension / 512).coerceAtLeast(1)
                    BitmapFactory.decodeFile(
                        file.absolutePath,
                        BitmapFactory.Options().apply { inSampleSize = sample },
                    )
                }
            }
        }.getOrNull()
    }
}

/**
 * Keep the widget's existing playlist deep-link contract. MainActivity resolves the playlist
 * URI on both warm and cold starts.
 */
private fun Context.openLocalPlaylist(playlistId: Long) {
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("simpmusic://playlist?list=$playlistId"),
        this,
        MainActivity::class.java,
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    startActivity(intent)
}

/** Decodes a cover for the widget; null when there is no URL or the fetch fails. */
internal suspend fun Context.loadBitmap(
    url: String?,
    cacheKey: String,
    sizePx: Int? = null,
): Bitmap? {
    if (url.isNullOrBlank()) return null
    val request =
        ImageRequest
            .Builder(this)
            .data(url)
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCacheKey(cacheKey)
            .allowHardware(false)
            // Decode at draw size: every bitmap is copied into RemoteViews, which caps ~20 MB per update.
            .apply { if (sizePx != null) size(sizePx, sizePx) }
            .build()
    return (SingletonImageLoader.get(this).execute(request) as? SuccessResult)?.image?.toBitmap()
}
