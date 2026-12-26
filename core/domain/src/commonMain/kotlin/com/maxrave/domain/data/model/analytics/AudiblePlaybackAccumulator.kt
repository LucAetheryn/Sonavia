package com.maxrave.domain.data.model.analytics

/**
 * Measures elapsed audible wall time from player samples rather than deriving it from the playhead.
 * Pauses/buffering and seek discontinuities do not contribute time.
 */
class AudiblePlaybackAccumulator {
    private var trackId: String? = null
    private var durationMs: Long = 0L
    private var lastPositionMs: Long? = null
    private var lastElapsedMs: Long? = null
    private var audibleMs: Long = 0L

    fun begin(id: String, positionMs: Long, elapsedRealtimeMs: Long, mediaDurationMs: Long) {
        trackId = id
        durationMs = mediaDurationMs.coerceAtLeast(0L)
        lastPositionMs = positionMs.coerceAtLeast(0L)
        lastElapsedMs = elapsedRealtimeMs.coerceAtLeast(0L)
        audibleMs = 0L
    }

    fun sample(positionMs: Long, elapsedRealtimeMs: Long, isPlaying: Boolean): Long {
        val previousPosition = lastPositionMs
        val previousElapsed = lastElapsedMs
        val position = positionMs.coerceAtLeast(0L)
        val elapsed = elapsedRealtimeMs.coerceAtLeast(0L)
        if (previousPosition == null || previousElapsed == null) {
            lastPositionMs = position
            lastElapsedMs = elapsed
            return audibleMs
        }
        val wallDelta = elapsed - previousElapsed
        val positionDelta = position - previousPosition
        if (wallDelta <= 0L) {
            lastPositionMs = position
            lastElapsedMs = elapsed
            return audibleMs
        }
        // Require forward playhead movement. A seek, stall or route transition is not listening time.
        val plausible = positionDelta > 0L && positionDelta <= wallDelta * 4L + 500L
        if (isPlaying && plausible) {
            audibleMs = (audibleMs + wallDelta).let { total ->
                if (durationMs > 0L) total.coerceAtMost(durationMs) else total
            }
        }
        lastPositionMs = position
        lastElapsedMs = elapsed
        return audibleMs
    }

    fun finish(): Long {
        val result = audibleMs
        reset()
        return result
    }

    fun currentTrackId(): String? = trackId

    fun reset() {
        trackId = null
        durationMs = 0L
        lastPositionMs = null
        lastElapsedMs = null
        audibleMs = 0L
    }

    companion object {
        fun qualifies(audibleMs: Long, durationMs: Long): Boolean {
            if (audibleMs < 0L || durationMs <= 0L) return false
            val threshold = if (durationMs < 30_000L) durationMs / 2L else 30_000L
            return audibleMs >= threshold
        }
    }
}
