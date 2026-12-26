package com.maxrave.data.mediaservice

import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.analytics.PlaybackEventEntity
import com.maxrave.domain.data.model.browse.album.Track

/**
 * Small, explainable local ranking layer for radio candidates.
 *
 * A play is positive only when a meaningful portion was heard. A quick exit is negative;
 * repeated full listens increase artist/genre affinity, while a track played many times is
 * gently deprioritised so endless radio does not loop the same small set.
 */
internal object LocalRecommendationRanker {
    private data class SongSignal(
        val artistIds: Set<String>,
        val genreIds: Set<String>,
        val plays: Int,
        val quickSkips: Int,
        val listenedRatio: Float,
    )

    fun rank(
        candidates: List<Track>,
        events: List<PlaybackEventEntity>,
        songs: List<SongEntity>,
        likedIds: Set<String>,
        reducedArtistIds: Set<String> = emptySet(),
        maxPerArtist: Int = 2,
    ): List<Track> {
        if (events.isEmpty() || songs.isEmpty()) return candidates
        val songById = songs.associateBy { it.videoId }
        val signals = events.groupBy { it.videoId }.mapNotNull { (id, plays) ->
            val song = songById[id] ?: return@mapNotNull null
            val listened = plays.sumOf { it.listenedSecond.coerceAtLeast(0) }
            val duration = plays.sumOf { it.durationSecond.coerceAtLeast(0) }.coerceAtLeast(1)
            val quickSkips = plays.count { event ->
                event.durationSecond > 0 && event.listenedSecond < minOf(20, event.durationSecond / 4)
            }
            id to SongSignal(
                artistIds = song.artistId.orEmpty().toSet(),
                genreIds = song.genres.orEmpty().map { it.id }.toSet(),
                plays = plays.size,
                quickSkips = quickSkips,
                listenedRatio = (listened.toFloat() / duration).coerceIn(0f, 1f),
            )
        }.toMap()
        if (signals.isEmpty()) return candidates

        val artistAffinity = mutableMapOf<String, Float>()
        val genreAffinity = mutableMapOf<String, Float>()
        signals.values.forEach { signal ->
            val quality = (signal.listenedRatio * 2f - signal.quickSkips * 1.5f).coerceAtLeast(-3f)
            signal.artistIds.forEach { artistAffinity[it] = (artistAffinity[it] ?: 0f) + quality }
            signal.genreIds.forEach { genreAffinity[it] = (genreAffinity[it] ?: 0f) + quality }
        }
        val scored = candidates.mapIndexed { index, track ->
            val artists = track.artists.orEmpty().mapNotNull { it.id }.toSet()
            val cached = songById[track.videoId]
            val genres = cached?.genres.orEmpty().map { it.id }.toSet()
            val previous = signals[track.videoId]
            val reducedPenalty = artists.count { it in reducedArtistIds } * 5f
            val score =
                -reducedPenalty + artists.sumOf { (artistAffinity[it] ?: 0f).toDouble() }.toFloat() +
                    genres.sumOf { (genreAffinity[it] ?: 0f).toDouble() }.toFloat() +
                    (if (track.videoId in likedIds) 1.5f else 0f) +
                    (previous?.let { it.plays.coerceAtMost(3) * 0.35f - it.quickSkips * 2f - (it.plays - 3).coerceAtLeast(0) * 1.25f } ?: 0f)
            Triple(track, score, index)
        }.sortedWith(compareByDescending<Triple<Track, Float, Int>> { it.second }.thenBy { it.third })

        // Keep the source order for new users, and cap the number of consecutive catalogue picks per artist.
        val ordered = mutableListOf<Track>()
        val artistCounts = mutableMapOf<String, Int>()
        scored.forEach { (track, _, _) ->
            val artistIds = track.artists.orEmpty().mapNotNull { it.id }
            if (artistIds.isEmpty() || artistIds.none { (artistCounts[it] ?: 0) >= maxPerArtist }) {
                ordered += track
                artistIds.forEach { artistCounts[it] = (artistCounts[it] ?: 0) + 1 }
            }
        }
        val selected = ordered.toSet()
        candidates.forEach { if (it !in selected) ordered += it }
        return ordered
    }
}
