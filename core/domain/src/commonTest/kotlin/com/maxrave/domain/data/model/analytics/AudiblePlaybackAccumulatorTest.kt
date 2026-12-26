package com.maxrave.domain.data.model.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AudiblePlaybackAccumulatorTest {
    @Test fun countsWallTimeOnlyWhilePlaying() {
        val t = AudiblePlaybackAccumulator()
        t.begin("track", 0, 1_000, 180_000)
        t.sample(5_000, 6_000, true)
        t.sample(10_000, 11_000, true)
        t.sample(10_000, 16_000, false)
        t.sample(15_000, 21_000, true)
        assertEquals(15_000, t.finish())
    }

    @Test fun seekDiscontinuityIsNotCounted() {
        val t = AudiblePlaybackAccumulator()
        t.begin("track", 0, 0, 240_000)
        t.sample(5_000, 5_000, true)
        t.sample(120_000, 5_100, true)
        t.sample(125_000, 10_100, true)
        assertEquals(10_000, t.finish())
    }

    @Test fun capsAtDurationAndFinishResets() {
        val t = AudiblePlaybackAccumulator()
        t.begin("short", 0, 0, 8_000)
        t.sample(5_000, 5_000, true)
        t.sample(8_000, 9_000, true)
        assertEquals(8_000, t.finish())
        assertEquals(0, t.finish())
    }

    @Test fun appliesThirtySecondOrHalfShortTrackThreshold() {
        assertFalse(AudiblePlaybackAccumulator.qualifies(29_999, 240_000))
        assertTrue(AudiblePlaybackAccumulator.qualifies(30_000, 240_000))
        assertFalse(AudiblePlaybackAccumulator.qualifies(3_999, 8_000))
        assertTrue(AudiblePlaybackAccumulator.qualifies(4_000, 8_000))
        assertFalse(AudiblePlaybackAccumulator.qualifies(1, 0))
    }
}
