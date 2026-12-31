package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

enum class FlameState { LIT, AT_RISK, OFF }

/**
 * @property count current streak in days.
 * @property restoreRun length of the streak that went out when exactly one day was missed, or 0 when
 *   nothing can be relit. It can be relit only while the missed day is yesterday (a 24 hour window).
 * @property canRestoreNow true once something was played today, which is what relighting asks for.
 */
data class StreakStatus(
    val count: Int = 0,
    val state: FlameState = FlameState.OFF,
    val restoreRun: Int = 0,
    val canRestoreNow: Boolean = false,
)

/** Pure so it can be tested: a day counts when it has a play or was relit by the user. */
fun computeStreak(
    plays: Map<LocalDate, Int>,
    restored: Set<LocalDate>,
    today: LocalDate,
): StreakStatus {
    fun active(day: LocalDate) = (plays[day] ?: 0) > 0 || day in restored

    fun run(end: LocalDate): Int {
        var cursor = end
        var n = 0
        while (active(cursor)) {
            n++
            cursor = cursor.minus(DatePeriod(days = 1))
        }
        return n
    }
    val yesterday = today.minus(DatePeriod(days = 1))
    val restoreRun = if (!active(yesterday) && active(today.minus(DatePeriod(days = 2)))) run(today.minus(DatePeriod(days = 2))) else 0
    val playedToday = (plays[today] ?: 0) > 0
    return when {
        active(today) -> StreakStatus(run(today), FlameState.LIT, restoreRun, restoreRun > 0 && playedToday)
        active(yesterday) -> StreakStatus(run(yesterday), FlameState.AT_RISK)
        else -> StreakStatus(0, FlameState.OFF, restoreRun, false)
    }
}

/** Streak flame (TikTok style): lit, at risk, or out, with a one-day window to relight it. */
class StreakViewModel(
    private val analyticsRepository: AnalyticsRepository,
    private val dataStoreManager: DataStoreManager,
) : BaseViewModel() {
    private val plays = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())
    private val restored = MutableStateFlow<Set<LocalDate>>(emptySet())

    val status: StateFlow<StreakStatus> =
        combine(plays, restored) { p, r -> computeStreak(p, r, now().date) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StreakStatus())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            restored.value = readRestored()
            val year = now().year
            plays.value = analyticsRepository.getListeningYear(year - 1).playsByDay + analyticsRepository.getListeningYear(year).playsByDay
        }
    }

    /** Fills yesterday in, which keeps the streak alive. Only valid inside the 24 hour window. */
    fun restore() {
        val current = status.value
        if (current.restoreRun <= 0 || !current.canRestoreNow) return
        val yesterday = now().date.minus(DatePeriod(days = 1))
        viewModelScope.launch {
            val next = readRestored() + yesterday
            dataStoreManager.putString(KEY, next.joinToString(",") { it.toString() })
            restored.value = next
        }
    }

    private suspend fun readRestored(): Set<LocalDate> =
        dataStoreManager.getString(KEY).firstOrNull()
            ?.split(",")
            ?.mapNotNull { runCatching { LocalDate.parse(it.trim()) }.getOrNull() }
            ?.toSet()
            .orEmpty()

    private companion object {
        const val KEY = "StreakRestoredDays"
    }
}
