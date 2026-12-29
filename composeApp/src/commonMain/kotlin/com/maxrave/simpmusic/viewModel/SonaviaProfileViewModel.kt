package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.AnalyticsRepository
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.data.account.ProfileVisibility
import com.maxrave.simpmusic.data.account.PublicSong
import com.maxrave.simpmusic.data.account.publicImageUrl
import com.maxrave.simpmusic.data.account.SonaviaAccountException
import com.maxrave.simpmusic.data.account.SonaviaProfile
import com.maxrave.simpmusic.data.account.SonaviaProfileClient
import com.maxrave.simpmusic.data.account.SonaviaProfileRules
import com.maxrave.simpmusic.data.account.SonaviaSession
import com.maxrave.simpmusic.data.account.createProfileStatsSnapshot
import com.maxrave.simpmusic.data.account.usernameDraftStatus
import com.maxrave.simpmusic.data.account.UsernameDraftStatus
import com.maxrave.simpmusic.ui.screen.home.analytics.currentListeningStreak
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.atTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

enum class UsernameAvailability { IDLE, INVALID, CHECKING, AVAILABLE, TAKEN, UNCHANGED }

data class SonaviaProfileUiState(
    val email: String? = null,
    val uid: String? = null,
    val avatarRevision: Long = 0L,
    val coverRevision: Long = 0L,
    val profile: SonaviaProfile? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val usernameDraft: String = "",
    val usernameAvailability: UsernameAvailability = UsernameAvailability.IDLE,
    val message: String? = null,
    val isError: Boolean = false,
    val accountDeleted: Boolean = false,
)

class SonaviaProfileViewModel(
    private val dataStoreManager: DataStoreManager,
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
) : BaseViewModel() {
    private val client = SonaviaProfileClient()
    private val json = Json { ignoreUnknownKeys = true }
    private var session: SonaviaSession? = null
    private var usernameJob: Job? = null
    private val _state = MutableStateFlow(SonaviaProfileUiState())
    val state: StateFlow<SonaviaProfileUiState> = _state

    init {
        viewModelScope.launch {
            dataStoreManager.getString(SESSION_KEY).collect { encoded ->
                val decoded = encoded?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { json.decodeFromString<SonaviaSession>(it) }.getOrNull() }
                if (decoded == null && session == null) {
                    _state.value = _state.value.copy(loading = false)
                } else if (decoded?.uid != session?.uid) {
                    session = decoded
                    _state.value = SonaviaProfileUiState(email = decoded?.email, uid = decoded?.uid, loading = false)
                }
            }
        }
    }

    /** Dipanggil ketika halaman Profil dibuka; pembuatan otomatis hanya terjadi di sini. */
    fun openProfile() {
        if (session == null) return
        viewModelScope.launch { loadOrCreateProfile() }
    }

    /** Kartu akun hanya membaca profil yang sudah ada dan tidak membuatnya diam-diam. */
    fun loadExistingProfile() {
        if (session == null) return
        viewModelScope.launch {
            runCatching {
                val current = freshSession() ?: return@launch
                val found = client.getProfile(current)
                syncAvatarFromCloud(current)
                syncCoverFromCloud(current)
                _state.value = _state.value.copy(profile = found, loading = false)
            }.onFailure(::showError)
        }
    }

    fun refresh() = openProfile()

    private suspend fun loadOrCreateProfile() {
        val current = freshSession() ?: return
        try {
            val found = client.getProfile(current)
            syncAvatarFromCloud(current)
            syncCoverFromCloud(current)
            val profile = found ?: createInitialProfile(current)
            _state.value = _state.value.copy(profile = profile, usernameDraft = profile.username, loading = false)
            refreshSnapshotIfPublic(profile)
        } catch (error: Throwable) {
            showError(error)
        }
    }

    private suspend fun createInitialProfile(current: SonaviaSession): SonaviaProfile {
        val base = SonaviaProfileRules.usernameFromEmail(current.email)
        var suffix = 1
        while (suffix <= 10000) {
            val candidate = if (suffix == 1) base else {
                val tail = suffix.toString()
                base.take(20 - tail.length) + tail
            }
            suffix++
            if (!client.isUsernameAvailable(current, candidate)) continue
            val profile = SonaviaProfile(
                displayName = SonaviaProfileRules.displayNameFromEmail(current.email),
                username = candidate,
                joinedAt = Clock.System.now().toEpochMilliseconds(),
            )
            try {
                client.saveProfile(current, profile)
                return profile
            } catch (error: SonaviaAccountException) {
                // Availability is only a pre-check; a concurrent claimant may win before commit.
                if (error.message != "Sudah dipakai.") throw error
            }
        }
        throw SonaviaAccountException("Tidak bisa membuat nama pengguna unik.")
    }

    fun saveDisplayName(value: String) = updateProfile("Nama tampilan disimpan.") { it.copy(displayName = value.trim()) }

    private suspend fun syncAvatarFromCloud(current: SonaviaSession) {
        val encoded = runCatching { client.getProfileMedia(current) }.getOrNull() ?: return
        val bytes = com.maxrave.simpmusic.data.account.decodeProfileMediaBase64(encoded) ?: return
        if (com.maxrave.simpmusic.expect.ui.persistProfileAvatar(current.uid, bytes) != null) {
            _state.value = _state.value.copy(avatarRevision = _state.value.avatarRevision + 1L)
        }
    }

    private suspend fun syncCoverFromCloud(current: SonaviaSession) {
        val encoded = runCatching { client.getProfileCover(current) }.getOrNull() ?: return
        val bytes = com.maxrave.simpmusic.data.account.decodeProfileMediaBase64(encoded, 200000) ?: return
        if (com.maxrave.simpmusic.expect.ui.persistProfileCover(current.uid, bytes) != null) {
            _state.value = _state.value.copy(coverRevision = _state.value.coverRevision + 1L)
        }
    }
    fun saveProfileCover(bytes: ByteArray) {
        val uid = session?.uid ?: return
        if (!com.maxrave.simpmusic.data.account.validateCoverJpeg(bytes)) {
            _state.value = _state.value.copy(message = "Foto terlalu besar. Pilih foto lain.", isError = true)
            return
        }
        viewModelScope.launch {
            if (com.maxrave.simpmusic.expect.ui.persistProfileCover(uid, bytes) == null) {
                _state.value = _state.value.copy(message = "Foto gagal disimpan di perangkat.", isError = true)
                return@launch
            }
            _state.value = _state.value.copy(coverRevision = _state.value.coverRevision + 1L,
                message = "Foto tersimpan di perangkat. Sinkron ke awan menunggu.", isError = false)
            runCatching {
                val current = freshSession() ?: error("Masuk lagi untuk menyinkronkan sampul.")
                client.putProfileCover(current, com.maxrave.simpmusic.data.account.encodeProfileMediaBase64(bytes))
            }.onSuccess { _state.value = _state.value.copy(message = "Sampul profil disimpan.", isError = false) }
        }
    }
    fun removeProfileCover() {
        val uid = session?.uid ?: return
        viewModelScope.launch {
            val removed = com.maxrave.simpmusic.expect.ui.deleteProfileCover(uid)
            if (removed) _state.value = _state.value.copy(coverRevision = _state.value.coverRevision + 1L)
            _state.value = _state.value.copy(message = "Foto tersimpan di perangkat. Sinkron ke awan menunggu.", isError = false)
            runCatching {
                val current = freshSession() ?: error("Masuk lagi untuk menyinkronkan penghapusan sampul.")
                client.putProfileCover(current, null)
            }.onSuccess { _state.value = _state.value.copy(message = "Sampul dihapus.", isError = false) }
        }
    }
    fun saveCoverStyle(style: Int) {
        if (style !in 0..5) return
        updateProfile("Sampul diperbarui.") { it.copy(coverStyle = style) }
    }
    fun saveProfileAvatar(bytes: ByteArray) {
        val uid = session?.uid ?: return
        if (!com.maxrave.simpmusic.data.account.validateAvatarJpeg(bytes)) {
            _state.value = _state.value.copy(message = "Foto terlalu besar. Pilih foto lain.", isError = true)
            return
        }
        viewModelScope.launch {
            if (com.maxrave.simpmusic.expect.ui.persistProfileAvatar(uid, bytes) == null) {
                _state.value = _state.value.copy(message = "Foto gagal disimpan di perangkat.", isError = true)
                return@launch
            }
            _state.value = _state.value.copy(
                avatarRevision = _state.value.avatarRevision + 1L,
                message = "Foto tersimpan di perangkat. Sinkron ke awan menunggu.",
                isError = false,
            )
            runCatching {
                val current = freshSession() ?: error("Masuk lagi untuk menyinkronkan foto.")
                client.putProfileMedia(current, com.maxrave.simpmusic.data.account.encodeProfileMediaBase64(bytes))
            }.onSuccess {
                _state.value = _state.value.copy(message = "Foto profil disimpan.", isError = false)
            }
        }
    }

    fun removeProfileAvatar() {
        val uid = session?.uid ?: return
        viewModelScope.launch {
            val removed = com.maxrave.simpmusic.expect.ui.deleteProfileAvatar(uid)
            if (removed) _state.value = _state.value.copy(avatarRevision = _state.value.avatarRevision + 1L)
            _state.value = _state.value.copy(
                message = "Foto tersimpan di perangkat. Sinkron ke awan menunggu.",
                isError = false,
            )
            runCatching {
                val current = freshSession() ?: error("Masuk lagi untuk menyinkronkan penghapusan foto.")
                client.putProfileMedia(current, null)
            }.onSuccess { _state.value = _state.value.copy(message = "Foto dihapus.", isError = false) }
        }
    }

    fun saveAvatar(style: Int) {
        if (style !in 0..5) return
        updateProfile("Avatar diperbarui.") { it.copy(avatarStyle = style) }
    }

    fun setPublic(enabled: Boolean) {
        updateProfile(if (enabled) "Statistik profil publik dinyalakan." else "Profil publik dimatikan.", refreshStats = true) {
            it.copy(public = enabled)
        }
    }

    fun setVisibility(show: ProfileVisibility) = updateProfile("Tampilan profil diperbarui.", refreshStats = true) { it.copy(show = show) }

    fun onUsernameDraftChanged(value: String) {
        val draft = value.removePrefix("@").lowercase()
        usernameJob?.cancel()
        val current = _state.value.profile
        val status = if (current == null) UsernameAvailability.IDLE else when (usernameDraftStatus(draft, current.username)) {
            UsernameDraftStatus.INVALID -> UsernameAvailability.INVALID
            UsernameDraftStatus.UNCHANGED -> UsernameAvailability.UNCHANGED
            UsernameDraftStatus.NEEDS_AVAILABILITY_CHECK -> UsernameAvailability.CHECKING
        }
        _state.value = _state.value.copy(usernameDraft = draft, usernameAvailability = status, message = null)
        if (status != UsernameAvailability.CHECKING) return
        usernameJob = viewModelScope.launch {
            delay(400)
            val currentSession = freshSession() ?: return@launch
            val available = runCatching { client.isUsernameAvailable(currentSession, draft) }
            _state.value = _state.value.copy(
                usernameAvailability = available.fold(
                    onSuccess = { if (it) UsernameAvailability.AVAILABLE else UsernameAvailability.TAKEN },
                    onFailure = { UsernameAvailability.IDLE },
                ),
                message = available.exceptionOrNull()?.let(::friendlyMessage),
                isError = available.isFailure,
            )
        }
    }

    fun saveUsername() {
        val draft = _state.value.usernameDraft
        if (_state.value.usernameAvailability != UsernameAvailability.AVAILABLE) return
        updateProfile("Nama pengguna disimpan.") { it.copy(username = draft) }
    }

    fun signOut() {
        viewModelScope.launch {
            usernameJob?.cancel()
            dataStoreManager.putString(SESSION_KEY, "")
            session = null
            _state.value = SonaviaProfileUiState(loading = false, message = "Sudah keluar.")
        }
    }

    fun deleteAccount(password: String) {
        if (password.isBlank() || _state.value.busy) return
        val profile = _state.value.profile ?: return
        _state.value = _state.value.copy(busy = true, message = null, isError = false)
        viewModelScope.launch {
            val result = runCatching {
                val current = freshSession() ?: throw SonaviaAccountException("Masuk lagi untuk melanjutkan.")
                client.deleteAccount(current, password, profile.username)
                com.maxrave.simpmusic.expect.ui.deleteProfileAvatar(current.uid)
                com.maxrave.simpmusic.expect.ui.deleteProfileCover(current.uid)
                dataStoreManager.putString(SESSION_KEY, "")
                session = null
            }
            _state.value = if (result.isSuccess) {
                SonaviaProfileUiState(loading = false, accountDeleted = true, message = "Akun dihapus.")
            } else {
                _state.value.copy(busy = false, message = friendlyMessage(result.exceptionOrNull()!!), isError = true)
            }
        }
    }

    private fun updateProfile(success: String, refreshStats: Boolean = false, transform: (SonaviaProfile) -> SonaviaProfile) {
        if (_state.value.busy) return
        val before = _state.value.profile ?: return
        val after = transform(before)
        _state.value = _state.value.copy(busy = true, message = null, isError = false)
        viewModelScope.launch {
            val result = runCatching {
                val current = freshSession() ?: throw SonaviaAccountException("Masuk lagi untuk melanjutkan.")
                val candidate = when {
                    after.public && refreshStats -> withSnapshot(after)
                    !after.public -> after.copy(streakDays = null, minutes30d = null, plays30d = null, topSongs = emptyList(), topArtists = emptyList(), topArtistImages = emptyList())
                    else -> after
                }
                client.saveProfile(current, candidate, previousUsername = before.username)
                candidate
            }
            _state.value = result.fold(
                onSuccess = { _state.value.copy(profile = it, usernameDraft = it.username, busy = false, message = success, isError = false) },
                onFailure = {
                    val message = friendlyMessage(it)
                    _state.value.copy(
                        busy = false,
                        message = message,
                        isError = true,
                        usernameAvailability = if (message == "Sudah dipakai.") UsernameAvailability.TAKEN else _state.value.usernameAvailability,
                    )
                },
            )
        }
    }

    private suspend fun refreshSnapshotIfPublic(profile: SonaviaProfile) {
        if (!profile.public) return
        val updated = runCatching { withSnapshot(profile) }.getOrElse { return }
        val current = freshSession() ?: return
        runCatching { client.saveProfile(current, updated, previousUsername = profile.username) }
            .onSuccess { _state.value = _state.value.copy(profile = updated) }
    }

    private suspend fun withSnapshot(profile: SonaviaProfile): SonaviaProfile {
        val start = now().date.minus(DatePeriod(days = 29)).atTime(0, 0)
        val end = now().date.atTime(23, 59, 59)
        val show = profile.show
        var streak: Int? = null
        if (show.streak) {
            val year = now().year
            val days = analyticsRepository.getListeningYear(year - 1).playsByDay +
                analyticsRepository.getListeningYear(year).playsByDay
            if (days.isNotEmpty()) {
                // Gunakan kalkulasi yang sama persis dengan bagian Rangkaian Harian AnalyticsScreen.
                streak = currentListeningStreak(days, now().date)
            }
        }
        val period = if (show.minutes) analyticsRepository.getPeriodStats(start, end).takeUnless { it.isEmpty } else null
        val songs = if (show.topSongs) {
            analyticsRepository.queryTopPlayedSongsInRange(start, end).lastOrNull().orEmpty().take(5)
                .mapNotNull { songRepository.getSongById(it.videoId).lastOrNull() }
                .map { PublicSong(it.title, it.artistName?.joinToString(", ").orEmpty(), publicImageUrl(it.thumbnails)) }
        } else emptyList()
        val artistEntities = if (show.topArtists) {
            analyticsRepository.queryTopArtistsInRange(start, end).lastOrNull().orEmpty().take(5)
                .mapNotNull { artistRepository.getArtistById(it.channelId).lastOrNull() }
        } else emptyList()
        val artists = artistEntities.map { it.name }
        val artistImages = artistEntities.map { publicImageUrl(it.thumbnails).orEmpty() }
        val snapshot = createProfileStatsSnapshot(
            public = profile.public, show = show, streakDays = streak,
            minutes30d = period?.let { (it.listenedSeconds / 60L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt() },
            plays30d = period?.let { it.plays.coerceAtMost(Int.MAX_VALUE.toLong()).toInt() },
            topSongs = songs, topArtists = artists, topArtistImages = artistImages,
        )
        return profile.copy(
            streakDays = snapshot.streakDays, minutes30d = snapshot.minutes30d, plays30d = snapshot.plays30d,
            topSongs = snapshot.topSongs, topArtists = snapshot.topArtists, topArtistImages = snapshot.topArtistImages,
        )
    }

    private suspend fun freshSession(): SonaviaSession? {
        val saved = session ?: return null
        val fresh = runCatching { com.maxrave.simpmusic.data.account.SonaviaAccountClient().fresh(saved) }
            .getOrElse { throw SonaviaAccountException(friendlyMessage(it)) }
        session = fresh
        dataStoreManager.putString(SESSION_KEY, json.encodeToString(fresh))
        return fresh
    }

    private fun showError(error: Throwable) {
        _state.value = _state.value.copy(loading = false, message = friendlyMessage(error), isError = true)
    }

    private fun friendlyMessage(error: Throwable): String =
        when (error) {
            is SonaviaAccountException -> error.message ?: "Permintaan akun gagal. Coba lagi nanti."
            else -> "Terjadi kendala. Coba lagi nanti."
        }

    private companion object {
        const val SESSION_KEY = "SonaviaSession"
    }
}
