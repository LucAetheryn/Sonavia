package com.maxrave.domain.data.model

import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.analytics.PlaybackEventEntity
import kotlinx.datetime.LocalDateTime

/** A local playback event enriched with metadata already stored in the song table. */
data class RecentlyPlayedTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val artwork: String?,
    val playedAt: LocalDateTime,
)

/** Preserve event order (including repeated plays) and omit events whose song metadata is unavailable. */
fun mapRecentlyPlayedTracks(
    events: List<PlaybackEventEntity>,
    songs: List<SongEntity>,
): List<RecentlyPlayedTrack> {
    val songsById = songs.associateBy(SongEntity::videoId)
    return events.mapNotNull { event ->
        songsById[event.videoId]?.let { song ->
            RecentlyPlayedTrack(
                videoId = event.videoId,
                title = song.title,
                artist = song.artistName.orEmpty().joinToString(", "),
                artwork = song.thumbnails,
                playedAt = event.timestamp,
            )
        }
    }
}
