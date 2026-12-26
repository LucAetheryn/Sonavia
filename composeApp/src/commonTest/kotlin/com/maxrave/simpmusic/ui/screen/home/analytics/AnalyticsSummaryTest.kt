package com.maxrave.simpmusic.ui.screen.home.analytics

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnalyticsSummaryTest {
    @Test
    fun streakCountsConsecutiveDaysAndStopsAtGap() {
        val days = mapOf(
            LocalDate(2026, 12, 25) to 2,
            LocalDate(2026, 12, 26) to 1,
            LocalDate(2026, 12, 27) to 4,
            LocalDate(2026, 12, 24) to 8,
        )
        assertEquals(4, currentListeningStreak(days, LocalDate(2026, 12, 27)))
    }

    @Test
    fun streakUsesYesterdayWhenTodayHasNoPlayAndHandlesNewYear() {
        val days = mapOf(
            LocalDate(2026, 12, 31) to 1,
            LocalDate(2027, 1, 1) to 2,
        )
        assertEquals(2, currentListeningStreak(days, LocalDate(2027, 1, 2)))
        assertEquals(2, currentListeningStreak(days, LocalDate(2027, 1, 1)))
    }

    @Test
    fun zeroDataHasNoStreakOrBusiestDay() {
        assertEquals(0, currentListeningStreak(emptyMap(), LocalDate(2027, 1, 1)))
        assertNull(busiestListeningDay(emptyMap()))
        assertNull(busiestListeningDay(mapOf(LocalDate(2027, 1, 1) to 0)))
    }

    @Test
    fun averageUsesInclusiveCalendarDaysAcrossYearBoundary() {
        assertEquals(
            2.0,
            averagePlaysPerCalendarDay(6, LocalDate(2026, 12, 30), LocalDate(2027, 1, 1), 0),
        )
        assertEquals(0.0, averagePlaysPerCalendarDay(0, null, null, 7))
        assertEquals(0.0, averagePlaysPerCalendarDay(10, LocalDate(2027, 1, 2), LocalDate(2027, 1, 1), 7))
    }

    @Test
    fun busiestDayUsesRecordedCountsAndMostRecentTie() {
        assertEquals(
            LocalDate(2027, 1, 2) to 7,
            busiestListeningDay(
                mapOf(
                    LocalDate(2027, 1, 1) to 7,
                    LocalDate(2027, 1, 2) to 7,
                    LocalDate(2027, 1, 3) to 0,
                ),
            ),
        )
    }
}
