package com.maxrave.simpmusic.viewModel

import com.maxrave.domain.data.model.importdata.LinkImportData
import com.maxrave.domain.data.model.importdata.LinkImportPlaylist
import com.maxrave.domain.data.model.importdata.LinkImportSong
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Reads a playlist written as M3U or CSV and turns it into the link file the importer already
 * understands, so each track is then looked up on YouTube Music exactly like a Spotify link import.
 */
object PlaylistFileParser {
    private class Track(
        val title: String,
        val artist: String?,
        val album: String?,
        val seconds: Int,
    )

    /** Returns the link-file JSON, or null when the text holds no tracks. */
    fun toLinkJson(
        text: String,
        defaultTitle: String = "Playlist impor",
    ): String? {
        val clean = text.removePrefix("\uFEFF")
        val (name, tracks) =
            if (clean.lineSequence().any { it.trim().startsWith("#EXT", ignoreCase = true) }) {
                parseM3u(clean)
            } else {
                null to parseCsv(clean)
            }
        if (tracks.isEmpty()) return null
        val songs =
            tracks.mapIndexed { i, t ->
                LinkImportSong(
                    key = "t$i",
                    title = t.title,
                    artistName = t.artist?.let { listOf(it) },
                    albumName = t.album,
                    durationSeconds = t.seconds,
                )
            }
        val data =
            LinkImportData(
                songs = songs,
                playlists = listOf(LinkImportPlaylist(title = name?.ifBlank { null } ?: defaultTitle, keys = songs.map { it.key })),
            )
        return Json.encodeToString(data)
    }

    private fun parseM3u(text: String): Pair<String?, List<Track>> {
        var name: String? = null
        var pendingSeconds = 0
        var pendingLabel: String? = null
        val out = mutableListOf<Track>()
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            when {
                line.startsWith("#PLAYLIST:", ignoreCase = true) -> name = line.substringAfter(':').trim()
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    val body = line.substringAfter(':')
                    pendingSeconds = body.substringBefore(',').trim().substringBefore(' ').toDoubleOrNull()?.toInt()?.coerceAtLeast(0) ?: 0
                    pendingLabel = body.substringAfter(',', "").trim().ifBlank { null }
                }
                line.startsWith("#") -> Unit
                else -> {
                    val label = pendingLabel ?: line.substringAfterLast('/').substringAfterLast('\\').substringBeforeLast('.')
                    if (label.isNotBlank()) out += splitLabel(label, pendingSeconds)
                    pendingLabel = null
                    pendingSeconds = 0
                }
            }
        }
        return name to out
    }

    private fun splitLabel(
        label: String,
        seconds: Int,
    ): Track {
        val parts = label.split(" - ", limit = 2)
        return if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            Track(title = parts[1].trim(), artist = parts[0].trim(), album = null, seconds = seconds)
        } else {
            Track(title = label.trim(), artist = null, album = null, seconds = seconds)
        }
    }

    private fun parseCsv(text: String): List<Track> {
        val rows = readCsv(text).filter { r -> r.any { it.isNotBlank() } }
        if (rows.size < 2) return emptyList()
        val header = rows.first().map { it.trim().lowercase() }
        fun find(vararg keys: String, not: String? = null) =
            header.indexOfFirst { h -> keys.any { h.contains(it) } && (not == null || !h.contains(not)) }
        val title = find("judul", "track name", "title", "song", "name", not = "artist").takeIf { it >= 0 } ?: find("name")
        val artist = find("artis", "artist")
        val album = find("album", not = "artist")
        val durationIdx = find("durasi", "duration", "length")
        if (title < 0) return emptyList()
        val millis = durationIdx >= 0 && header[durationIdx].contains("ms")
        return rows.drop(1).mapNotNull { r ->
            val t = r.getOrNull(title)?.trim().orEmpty()
            if (t.isBlank()) return@mapNotNull null
            val raw = r.getOrNull(durationIdx)?.trim()?.toDoubleOrNull() ?: 0.0
            Track(
                title = t,
                artist = r.getOrNull(artist)?.trim()?.ifBlank { null }?.split(',', ';')?.first()?.trim(),
                album = r.getOrNull(album)?.trim()?.ifBlank { null },
                seconds = (if (millis) raw / 1000 else raw).toInt().coerceAtLeast(0),
            )
        }
    }

    /** Minimal RFC 4180 reader: quoted cells may hold commas, line breaks and doubled quotes. */
    private fun readCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        val firstLine = text.lineSequence().firstOrNull().orEmpty()
        val delimiter = if (firstLine.count { it == ';' } > firstLine.count { it == ',' }) ';' else ','
        while (i < text.length) {
            val c = text[i]
            when {
                quoted && c == '"' && text.getOrNull(i + 1) == '"' -> { cell.append('"'); i++ }
                c == '"' -> quoted = !quoted
                !quoted && c == delimiter -> { row.add(cell.toString()); cell.clear() }
                !quoted && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && text.getOrNull(i + 1) == '\n') i++
                    row.add(cell.toString()); cell.clear(); rows.add(row); row = mutableListOf()
                }
                else -> cell.append(c)
            }
            i++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) { row.add(cell.toString()); rows.add(row) }
        return rows
    }
}
