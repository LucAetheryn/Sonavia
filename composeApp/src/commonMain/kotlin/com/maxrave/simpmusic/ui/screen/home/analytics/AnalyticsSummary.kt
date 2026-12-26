package com.maxrave.simpmusic.ui.screen.home.analytics

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus

/** Streak of consecutive calendar days ending today, or yesterday if today has no play yet. */
internal fun currentListeningStreak(playsByDay: Map<LocalDate, Int>, today: LocalDate): Int {
    var cursor = if ((playsByDay[today] ?: 0) > 0) today else today.minus(DatePeriod(days = 1))
    var streak = 0
    while ((playsByDay[cursor] ?: 0) > 0) {
        streak++
        cursor = cursor.minus(DatePeriod(days = 1))
    }
    return streak
}

/** Average over every calendar day in the selected inclusive range, not only active days. */
internal fun averagePlaysPerCalendarDay(
    totalPlays: Long,
    start: LocalDate?,
    end: LocalDate?,
    fallbackDays: Int,
): Double {
    val days = if (start != null && end != null) start.daysUntil(end) + 1 else fallbackDays
    return if (days <= 0) 0.0 else totalPlays.coerceAtLeast(0).toDouble() / days
}

/** Returns the busiest real date; ties are resolved in favour of the most recent date. */
internal fun busiestListeningDay(playsByDay: Map<LocalDate, Int>): Pair<LocalDate, Int>? =
    playsByDay.entries
        .filter { it.value > 0 }
        .maxWithOrNull(compareBy<Map.Entry<LocalDate, Int>> { it.value }.thenBy { it.key })
        ?.let { it.key to it.value }
