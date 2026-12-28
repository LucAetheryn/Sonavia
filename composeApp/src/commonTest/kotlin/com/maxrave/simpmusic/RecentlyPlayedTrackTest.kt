package com.maxrave.simpmusic

import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.analytics.PlaybackEventEntity
import com.maxrave.domain.data.model.mapRecentlyPlayedTracks
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class RecentlyPlayedTrackTest {
    @Test
    fun mapsLocalEventsInOrderAndKeepsRepeatedPlays() {
        val firstTime = LocalDateTime(2026, 12, 27, 10, 0)
        val secondTime = LocalDateTime(2026, 12, 27, 11, 30)
        val song = SongEntity(
            videoId = "track-1",
            duration = "3:20",
            durationSeconds = 200,
            isAvailable = true,
            isExplicit = false,
            likeStatus = "INDIFFERENT",
            title = "Lagu lokal",
            artistName = listOf("Artis A", "Artis B"),
            thumbnails = "content://local/artwork",
            videoType = "MUSIC_VIDEO_TYPE_ATV",
            category = null,
            resultType = null,
        )
        val mapped = mapRecentlyPlayedTracks(
            events = listOf(
                PlaybackEventEntity(timestamp = secondTime, videoId = "track-1"),
                PlaybackEventEntity(timestamp = firstTime, videoId = "track-1"),
                PlaybackEventEntity(timestamp = firstTime, videoId = "missing"),
            ),
            songs = listOf(song),
        )

        assertEquals(2, mapped.size)
        assertEquals(listOf(secondTime, firstTime), mapped.map { it.playedAt })
        assertEquals(listOf("Lagu lokal", "Lagu lokal"), mapped.map { it.title })
        assertEquals("Artis A, Artis B", mapped.first().artist)
        assertEquals("content://local/artwork", mapped.first().artwork)
    }
}
