package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.data.account.SonaviaSession
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.atTime

/** Data kartu profil Sonavia. Semuanya dihitung lokal dari riwayat dengar; tidak ada server. */
data class ProfileUiState(
    val totalMinutes: Long = 0L,
    val weekMinutes: Long = 0L,
    val weekTopSong: String? = null,
    val weekTopArtist: String? = null,
    val level: Int = 1,
    /** 0f..1f menuju level berikutnya. */
    val levelProgress: Float = 0f,
    val minutesToNextLevel: Long = 10L,
    /** Senin sampai Minggu minggu ini; true jika ada lagu diputar hari itu. */
    val weekDays: List<Boolean> = List(7) { false },
    val todayIndex: Int = 0,
    val streakDays: Int = 0,
    val activeDaysThisWeek: Int = 0,
)

class ProfileViewModel(
    private val analyticsRepository: AnalyticsRepository,
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
) : BaseViewModel() {
    // Profil mengikuti sesi akun Sonavia (email + kata sandi), bukan AccountName milik YouTube Music.
    // Flow DataStore membuat status profil ikut berubah segera setelah login atau logout.
    val accountName: StateFlow<String?> =
        dataStoreManager
            .getString(SESSION_KEY)
            .map { encoded ->
                encoded
                    ?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { kotlinx.serialization.json.Json.decodeFromString<SonaviaSession>(it).email }.getOrNull() }
                    ?.takeIf { it.isNotBlank() }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val accountThumbnail: StateFlow<String?> =
        dataStoreManager
            .getString("AccountThumbUrl")
            .map { url -> url?.takeIf { it.isNotBlank() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val playsByDay = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())

    private val totalSeconds = MutableStateFlow(0L)
    private val weekMinutes = MutableStateFlow(0L)
    private val weekTopSong = MutableStateFlow<String?>(null)
    private val weekTopArtist = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> =
        combine(totalSeconds, playsByDay, weekMinutes, weekTopSong, weekTopArtist) { seconds, plays, week, song, artist -> buildState(seconds, plays, week, song, artist) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    private companion object {
        const val SESSION_KEY = "SonaviaSession"
    }

    init {
        viewModelScope.launch {
            analyticsRepository.getTotalListeningTimeInSeconds().collect { totalSeconds.value = it }
        }
        viewModelScope.launch {
            val today = now().date
            val monday = today.minus(DatePeriod(days = today.dayOfWeek.ordinal))
            val start = monday.atTime(0, 0)
            val end = today.atTime(23, 59, 59)
            weekMinutes.value = analyticsRepository.getPeriodStats(start, end).listenedSeconds / 60L
            val song = analyticsRepository.queryTopPlayedSongsInRange(start, end).lastOrNull().orEmpty().firstOrNull()
                ?.let { songRepository.getSongById(it.videoId).lastOrNull() }
            weekTopSong.value = song?.let { "${it.title} — ${it.artistName?.joinToString(", ").orEmpty()}" }
            val artist = analyticsRepository.queryTopArtistsInRange(start, end).lastOrNull().orEmpty().firstOrNull()
                ?.let { artistRepository.getArtistById(it.channelId).lastOrNull()?.name }
            weekTopArtist.value = artist
        }
        viewModelScope.launch {
            val year = now().year
            val current = analyticsRepository.getListeningYear(year).playsByDay
            val previous = analyticsRepository.getListeningYear(year - 1).playsByDay
            playsByDay.value = previous + current
        }
    }

    private fun buildState(
        seconds: Long,
        plays: Map<LocalDate, Int>,
        weekMinutesValue: Long,
        topSong: String?,
        topArtist: String?,
    ): ProfileUiState {
        val minutes = seconds / 60L
        // Level n dimulai pada 10 * (n-1)^2 menit: cepat naik di awal, makin berat kemudian.
        var level = 1
        while (minutes >= 10L * level * level) level++
        val floor = 10L * (level - 1) * (level - 1)
        val next = 10L * level * level
        val progress = ((minutes - floor).toFloat() / (next - floor).toFloat()).coerceIn(0f, 1f)

        val today = now().date
        val todayIndex = today.dayOfWeek.ordinal
        val monday = today.minus(DatePeriod(days = todayIndex))
        val weekDays = List(7) { index -> ((plays[LocalDate.fromEpochDays(monday.toEpochDays() + index)] ?: 0) > 0) }

        var cursor = if ((plays[today] ?: 0) > 0) today else today.minus(DatePeriod(days = 1))
        var streak = 0
        while ((plays[cursor] ?: 0) > 0) {
            streak++
            cursor = cursor.minus(DatePeriod(days = 1))
        }

        return ProfileUiState(
            totalMinutes = minutes,
            weekMinutes = weekMinutesValue,
            weekTopSong = topSong,
            weekTopArtist = topArtist,
            level = level,
            levelProgress = progress,
            minutesToNextLevel = (next - minutes).coerceAtLeast(0L),
            weekDays = weekDays,
            todayIndex = todayIndex,
            streakDays = streak,
            activeDaysThisWeek = weekDays.count { it },
        )
    }
}
