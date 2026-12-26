package com.maxrave.data.mediaservice

import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.analytics.PlaybackEventEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.genre.SongGenre
import com.maxrave.domain.data.model.searchResult.songs.Artist
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDateTime

class LocalRecommendationRankerTest {
    private fun track(id: String, artist: String) = Track(
        album = null, artists = listOf(Artist(artist, artist)), duration = "180", durationSeconds = 180,
        isAvailable = true, isExplicit = false, likeStatus = null, thumbnails = null,
        title = id, videoId = id, videoType = null, category = null, feedbackTokens = null, resultType = null,
    )
    private fun song(id: String, artist: String, genre: String) = SongEntity(
        videoId = id, artistId = listOf(artist), artistName = listOf(artist), duration = "180",
        durationSeconds = 180, isAvailable = true, isExplicit = false, likeStatus = "INDIFFERENT",
        title = id, videoType = "MUSIC_VIDEO_TYPE_ATV", category = null, resultType = null,
        genres = listOf(SongGenre(genre, genre)),
    )
    private fun event(id: String, listened: Long) = PlaybackEventEntity(
        timestamp = LocalDateTime(2026, 12, 1, 12, 0), videoId = id, durationSecond = 180,
        listenedSecond = listened,
    )

    @Test
    fun coldStartPreservesCatalogOrder() {
        val input = listOf(track("a", "artist-a"), track("b", "artist-b"))
        assertEquals(input, LocalRecommendationRanker.rank(input, emptyList(), emptyList(), emptySet()))
    }

    @Test
    fun longerListeningMovesRelatedArtistAndGenreUp() {
        val candidates = listOf(track("other", "artist-b"), track("related", "artist-a"))
        val history = listOf(song("played", "artist-a", "ambient"))
        val ranked = LocalRecommendationRanker.rank(candidates, listOf(event("played", 150)), history, emptySet())
        assertEquals("related", ranked.first().videoId)
    }

    @Test
    fun reducedArtistPreferencePushesSimilarArtistsDown() {
        val candidates = listOf(track("similar", "artist-a"), track("other", "artist-b"))
        val history = listOf(song("played", "artist-a", "ambient"))
        val ranked = LocalRecommendationRanker.rank(
            candidates, listOf(event("played", 150)), history, emptySet(), setOf("artist-a"),
        )
        assertEquals("other", ranked.first().videoId)
    }

    @Test
    fun quickSkipReducesArtistAffinityAndFavoritesReceiveSmallBoost() {
        val candidates = listOf(track("skipped", "artist-a"), track("liked", "artist-b"))
        val history = listOf(song("old", "artist-a", "ambient"))
        val ranked = LocalRecommendationRanker.rank(
            candidates,
            listOf(event("old", 5)),
            history,
            setOf("liked"),
        )
        assertEquals("liked", ranked.first().videoId)
    }
}
