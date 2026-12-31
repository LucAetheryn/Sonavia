package com.maxrave.simpmusic.viewModel

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakTest {
    private val today = LocalDate(2026, 12, 31)

    private fun days(vararg d: Int) = d.associate { LocalDate(2026, 12, it) to 1 }

    @Test
    fun litWhenPlayedToday() {
        val s = computeStreak(days(29, 30, 31), emptySet(), today)
        assertEquals(StreakStatus(3, FlameState.LIT), s)
    }

    @Test
    fun atRiskWhenOnlyYesterday() {
        assertEquals(FlameState.AT_RISK, computeStreak(days(29, 30), emptySet(), today).state)
    }

    @Test
    fun outWithRestoreWindowAfterOneMissedDay() {
        val s = computeStreak(days(27, 28, 29), emptySet(), today.let { LocalDate(2026, 12, 31) })
        assertEquals(FlameState.OFF, s.state)
        assertEquals(3, s.restoreRun)
    }

    @Test
    fun restoreKeepsStreakGoing() {
        val plays = days(28, 29, 31)
        val before = computeStreak(plays, emptySet(), today)
        assertEquals(1, before.count)
        assertEquals(true, before.canRestoreNow)
        assertEquals(4, computeStreak(plays, setOf(LocalDate(2026, 12, 30)), today).count)
    }

    @Test
    fun twoMissedDaysResetToZero() {
        val s = computeStreak(days(26, 27), emptySet(), today)
        assertEquals(StreakStatus(0, FlameState.OFF), s)
    }
}
