package com.maxrave.simpmusic.viewModel

import com.eygraber.uri.Uri
import com.maxrave.domain.data.entities.SongEntity

/** Plain-text playlist formats. Nothing here touches the platform: the bytes are written by [writePickedFile]. */
object PlaylistExport {
    private fun artists(song: SongEntity) = song.artistName?.joinToString(", ").orEmpty()

    private fun link(song: SongEntity) = "https://music.youtube.com/watch?v=${song.videoId}"

    fun m3u(
        title: String,
        songs: List<SongEntity>,
    ): String =
        buildString {
            append("#EXTM3U\n#PLAYLIST:").append(title.replace('\n', ' ')).append('\n')
            songs.forEach {
                val name = listOf(artists(it), it.title).filter { s -> s.isNotBlank() }.joinToString(" - ")
                append("#EXTINF:").append(it.durationSeconds).append(',').append(name.replace('\n', ' ')).append('\n')
                append(link(it)).append('\n')
            }
        }

    private fun cell(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    fun csv(songs: List<SongEntity>): String =
        buildString {
            append("Judul,Artis,Album,Durasi (detik),ID video,Tautan\n")
            songs.forEach {
                append(
                    listOf(it.title, artists(it), it.albumName.orEmpty(), it.durationSeconds.toString(), it.videoId, link(it))
                        .joinToString(",") { c -> cell(c) },
                ).append('\n')
            }
        }
}

/** Writes [bytes] to the file the user chose with the save dialog: a content Uri on Android, a path elsewhere. */
expect suspend fun writePickedFile(
    uri: Uri,
    bytes: ByteArray,
)
