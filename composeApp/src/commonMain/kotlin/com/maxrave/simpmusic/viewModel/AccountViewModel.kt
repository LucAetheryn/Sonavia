package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.importdata.ImportData
import com.maxrave.domain.data.model.importdata.ImportPlaylist
import com.maxrave.domain.data.model.importdata.ImportSong
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.ImportProgress
import com.maxrave.domain.repository.ImportRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.simpmusic.data.account.SonaviaAccountClient
import com.maxrave.simpmusic.data.account.SonaviaAccountException
import com.maxrave.simpmusic.data.account.SonaviaCloudConfig
import com.maxrave.simpmusic.data.account.SonaviaSession
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.time.Clock

data class AccountUiState(
    val configured: Boolean = SonaviaCloudConfig.isConfigured,
    val email: String? = null,
    val busy: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val lastBackupAt: Long? = null,
)

class AccountViewModel(
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val importRepository: ImportRepository,
) : BaseViewModel() {
    private val client = SonaviaAccountClient()
    private val json = Json { ignoreUnknownKeys = true }
    private var session: SonaviaSession? = null

    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state

    init {
        viewModelScope.launch {
            val saved = dataStoreManager.getString(SESSION_KEY).first()?.takeIf { it.isNotBlank() }
            session = saved?.let { runCatching { json.decodeFromString<SonaviaSession>(it) }.getOrNull() }
            _state.value = _state.value.copy(email = session?.email)
        }
    }

    fun signIn(
        email: String,
        password: String,
    ) = run("Masuk berhasil.") { client.signIn(email, password).also { saveSession(it) } }

    fun signUp(
        email: String,
        password: String,
    ) = run("Akun dibuat dan sudah masuk.") { client.signUp(email, password).also { saveSession(it) } }

    fun refreshBackupInfo() {
        viewModelScope.launch {
            val current = session ?: return@launch
            runCatching { client.getBackup(client.fresh(current).also { saveSession(it) }) }
                .onSuccess { backup -> _state.value = _state.value.copy(lastBackupAt = backup?.second) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            session = null
            dataStoreManager.putString(SESSION_KEY, "")
            _state.value = _state.value.copy(email = null, message = "Sudah keluar.", isError = false)
        }
    }

    /** Mengunggah suka dan playlist lokal. Tidak menyentuh token YouTube/Spotify. */
    fun backup() =
        run("Cadangan tersimpan di akun.") {
            val current = requireSession()
            val liked = songRepository.getLikedSongs().first()
            val playlists = localPlaylistRepository.getAllLocalPlaylists().first()
            val withTracks = playlists.map { it to localPlaylistRepository.getFullPlaylistTracks(it.id) }
            val songs = (liked + withTracks.flatMap { it.second }).distinctBy { it.videoId }
            val data =
                ImportData(
                    songs = songs.map { it.toImportSong() },
                    playlists = withTracks.map { (p, tracks) -> ImportPlaylist(p.title, p.thumbnail, tracks.map { it.videoId }) },
                )
            val payload =
                buildJsonObject {
                    put("v", 1)
                    put("liked", JsonArray(liked.map { JsonPrimitive(it.videoId) }))
                    put("data", json.parseToJsonElement(json.encodeToString(data)))
                }.toString()
            val fresh = client.fresh(current).also { saveSession(it) }
            client.putBackup(fresh, payload)
            _state.value = _state.value.copy(lastBackupAt = Clock.System.now().toEpochMilliseconds())
            null
        }

    /** Menambahkan isi cadangan ke pustaka ini. Playlist yang sudah ada akan terduplikasi. */
    fun restore() =
        run("Pustaka dipulihkan dari akun.") {
            val current = client.fresh(requireSession()).also { saveSession(it) }
            val (payload, _) = client.getBackup(current) ?: throw SonaviaAccountException("Belum ada cadangan di akun ini.")
            val root = json.parseToJsonElement(payload).jsonObject
            val data = root["data"] ?: throw SonaviaAccountException("Cadangan tidak valid.")
            val liked = root["liked"]?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty()
            var failure: String? = null
            importRepository.import(data.toString(), "Cadangan tidak valid.").collect { progress ->
                if (progress is ImportProgress.Error) failure = progress.message
            }
            failure?.let { throw SonaviaAccountException(it) }
            liked.forEach { songRepository.updateLikeStatus(it, 1) }
            null
        }

    private fun requireSession(): SonaviaSession = session ?: throw SonaviaAccountException("Masuk dulu.")

    private suspend fun saveSession(s: SonaviaSession) {
        session = s
        dataStoreManager.putString(SESSION_KEY, json.encodeToString(s))
        _state.value = _state.value.copy(email = s.email)
    }

    private fun run(
        successMessage: String,
        block: suspend () -> Any?,
    ) {
        if (_state.value.busy) return
        _state.value = _state.value.copy(busy = true, message = null)
        viewModelScope.launch {
            val result = runCatching { block() }
            _state.value =
                result.fold(
                    onSuccess = { _state.value.copy(busy = false, message = successMessage, isError = false) },
                    onFailure = {
                        _state.value.copy(
                            busy = false,
                            message = (it as? SonaviaAccountException)?.message ?: "Gagal: ${it.message ?: "tidak diketahui"}",
                            isError = true,
                        )
                    },
                )
        }
    }

    private fun SongEntity.toImportSong() =
        ImportSong(
            videoId = videoId,
            title = title,
            artistName = artistName,
            artistId = artistId,
            albumName = albumName,
            albumId = albumId,
            duration = duration,
            durationSeconds = durationSeconds,
            isExplicit = isExplicit,
            thumbnails = thumbnails,
            videoType = videoType,
        )

    private companion object {
        const val SESSION_KEY = "SonaviaSession"
    }
}
