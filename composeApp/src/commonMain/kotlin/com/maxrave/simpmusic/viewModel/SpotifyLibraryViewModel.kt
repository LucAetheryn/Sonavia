package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.model.importdata.LinkImportData
import com.maxrave.domain.data.model.importdata.LinkImportPlaylist
import com.maxrave.domain.data.model.importdata.LinkImportSong
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.ImportProgress
import com.maxrave.domain.repository.ImportRepository
import com.maxrave.ktorext.getEngine
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import com.maxrave.spotify.Spotify
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlin.time.Clock

@Serializable
data class SpotifyPlaylistItem(
    /** "liked" untuk lagu yang disukai; selain itu id playlist Spotify. */
    val id: String,
    val name: String,
    val owner: String?,
    val imageUrl: String?,
    val trackCount: Int?,
)

data class SpotifyLibraryState(
    val loading: Boolean = true,
    val connected: Boolean = true,
    val playlists: List<SpotifyPlaylistItem> = emptyList(),
    val error: String? = null,
    /** Daftar dari penyimpanan, bukan dari Spotify barusan. */
    val fromCache: Boolean = false,
    /** Nama playlist yang sedang diimpor, atau null. */
    val importing: String? = null,
    val progress: String? = null,
    val resultMessage: String? = null,
)

/**
 * Daftar playlist akun Spotify yang sudah dihubungkan, dan impor satu playlist ke pustaka lokal.
 * Memakai token pemutar web dari cookie sp_dc yang sama dengan lirik Spotify. Belum diuji dengan
 * akun sungguhan: Spotify bisa mengubah atau menolak endpoint ini tanpa pemberitahuan.
 */
class SpotifyLibraryViewModel(
    private val spotify: Spotify,
    private val dataStoreManager: DataStoreManager,
    private val importRepository: ImportRepository,
) : BaseViewModel() {
    private val http = HttpClient(getEngine())
    private val json = Json { ignoreUnknownKeys = true }
    private var token: String? = null

    private val _state = MutableStateFlow(SpotifyLibraryState())
    val state: StateFlow<SpotifyLibraryState> = _state

    init {
        load()
    }

    fun load() {
        _state.value = SpotifyLibraryState(loading = true)
        viewModelScope.launch {
            // Tampilkan daftar terakhir dulu agar layar tidak kosong dan Spotify tidak dipanggil berulang.
            val cached = readCache()
            if (cached.isNotEmpty()) _state.value = SpotifyLibraryState(loading = false, playlists = cached, fromCache = true)
            val spdc = dataStoreManager.spdc.first()
            if (spdc.isBlank()) {
                _state.value = SpotifyLibraryState(loading = false, connected = false)
                return@launch
            }
            runCatching {
                requireNoCooldown()
                token =
                    spotify
                        .getPersonalTokenWithTotp(spdc)
                        .getOrThrow()
                        .accessToken
                val items = mutableListOf(SpotifyPlaylistItem("liked", "Disukai di Spotify", null, null, null))
                var url: String? = "https://api.spotify.com/v1/me/playlists?limit=50"
                var pages = 0
                while (url != null && pages < 10) {
                    val root = getJson(url)
                    root["items"]?.jsonArray?.forEach { el ->
                        val o = el as? JsonObject ?: return@forEach
                        val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@forEach
                        items +=
                            SpotifyPlaylistItem(
                                id = id,
                                name = o["name"]?.jsonPrimitive?.contentOrNull ?: "Tanpa judul",
                                owner = o["owner"]?.jsonObject?.get("display_name")?.jsonPrimitive?.contentOrNull,
                                imageUrl = o["images"]?.jsonArray?.firstOrNull()?.jsonObject?.get("url")?.jsonPrimitive?.contentOrNull,
                                trackCount =
                                    (o["tracks"] ?: o["items"])
                                        .let { it as? JsonObject }
                                        ?.get("total")
                                        ?.jsonPrimitive
                                        ?.intOrNull,
                            )
                    }
                    url = root["next"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.contentOrNull
                    pages++
                }
                items
            }.onSuccess {
                writeCache(it)
                _state.value = SpotifyLibraryState(loading = false, playlists = it)
            }.onFailure {
                val message = it.message ?: "Gagal memuat playlist Spotify."
                val sessionExpired = message.startsWith("Sesi Spotify habis")
                if (sessionExpired) dataStoreManager.setSpdc("")
                _state.value =
                    when {
                        sessionExpired -> SpotifyLibraryState(loading = false, connected = false, error = message)
                        cached.isNotEmpty() -> SpotifyLibraryState(loading = false, playlists = cached, fromCache = true, resultMessage = "$message Menampilkan daftar tersimpan.")
                        else -> SpotifyLibraryState(loading = false, error = message)
                    }
            }
        }
    }

    private suspend fun readCache(): List<SpotifyPlaylistItem> =
        runCatching {
            dataStoreManager.getString(CACHE_KEY).first()?.takeIf { it.isNotBlank() }?.let {
                json.decodeFromString(ListSerializer(SpotifyPlaylistItem.serializer()), it)
            }
        }.getOrNull().orEmpty()

    private suspend fun writeCache(items: List<SpotifyPlaylistItem>) {
        runCatching { dataStoreManager.putString(CACHE_KEY, json.encodeToString(ListSerializer(SpotifyPlaylistItem.serializer()), items)) }
    }

    fun importPlaylist(item: SpotifyPlaylistItem) {
        if (_state.value.importing != null) return
        _state.value = _state.value.copy(importing = item.name, progress = "Mengambil lagu…", resultMessage = null)
        viewModelScope.launch {
            runCatching {
                val songs = LinkedHashMap<String, LinkImportSong>()
                val keys = mutableListOf<String>()
                val endpoints =
                    if (item.id == "liked") {
                        listOf("https://api.spotify.com/v1/me/tracks?limit=50")
                    } else {
                        listOf(
                            "https://api.spotify.com/v1/playlists/${item.id}/tracks?limit=100",
                            "https://api.spotify.com/v1/playlists/${item.id}/items?limit=100",
                        )
                    }
                var lastError: Throwable? = null
                var done = false
                for (start in endpoints) {
                    runCatching {
                        var url: String? = start
                        var pages = 0
                        while (url != null && pages < 100) {
                            val root = getJson(url)
                            root["items"]?.jsonArray?.forEachIndexed { i, el ->
                                val entry = el as? JsonObject ?: return@forEachIndexed
                                val t = (entry["track"] ?: entry["item"]) as? JsonObject ?: return@forEachIndexed
                                val title = t["name"]?.jsonPrimitive?.contentOrNull ?: return@forEachIndexed
                                val key = t["id"]?.jsonPrimitive?.contentOrNull ?: "local-${keys.size}-$i"
                                keys += key
                                songs.getOrPut(key) {
                                    LinkImportSong(
                                        key = key,
                                        title = title,
                                        artistName =
                                            t["artists"]?.jsonArray?.mapNotNull { it.jsonObject["name"]?.jsonPrimitive?.contentOrNull },
                                        albumName = t["album"]?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull,
                                        durationSeconds = (t["duration_ms"]?.jsonPrimitive?.intOrNull ?: 0) / 1000,
                                        isExplicit = t["explicit"]?.jsonPrimitive?.contentOrNull == "true",
                                    )
                                }
                            }
                            url = root["next"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.contentOrNull
                            pages++
                            _state.value = _state.value.copy(progress = "Mengambil lagu… ${keys.size}")
                            if (url != null) delay(400L)
                        }
                    }.onSuccess {
                        done = true
                    }.onFailure {
                        lastError = it
                        songs.clear()
                        keys.clear()
                    }
                    if (done) break
                    if (lastError?.message?.contains("(429)") == true) break
                }
                if (!done) throw lastError ?: IllegalStateException("Gagal mengambil lagu.")
                if (songs.isEmpty()) throw IllegalStateException("Playlist ini tidak punya lagu yang bisa diimpor.")
                val data =
                    LinkImportData(
                        songs = songs.values.toList(),
                        playlists = listOf(LinkImportPlaylist(title = item.name, thumbnail = item.imageUrl, keys = keys.toList())),
                    )
                var failure: String? = null
                var summary: String? = null
                importRepository.import(json.encodeToString(data), "Data playlist tidak valid.").collect { p ->
                    when (p) {
                        is ImportProgress.Matching -> _state.value = _state.value.copy(progress = "Mencocokkan di YouTube Music ${p.processed}/${p.total}")
                        is ImportProgress.Error -> failure = p.message
                        is ImportProgress.Success -> summary = "Selesai: ${p.result.songsImported} lagu masuk, ${p.result.notFound} tidak ditemukan."
                        else -> Unit
                    }
                }
                failure?.let { throw IllegalStateException(it) }
                summary ?: "Selesai."
            }.onSuccess {
                _state.value = _state.value.copy(importing = null, progress = null, resultMessage = it)
            }.onFailure {
                _state.value = _state.value.copy(importing = null, progress = null, resultMessage = "Gagal: ${it.message ?: "tidak diketahui"}")
            }
        }
    }

    private fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    private fun waitText(wait: Long): String =
        when {
            wait >= 3600 -> "sekitar ${(wait + 1800) / 3600} jam"
            wait > 60 -> "${wait / 60} menit"
            else -> "$wait detik"
        }

    /** Sisa detik blokir Spotify yang tersimpan; 0 bila tidak ada. Dipakai agar aplikasi berhenti menekan saat sedang diblokir. */
    private suspend fun cooldownSeconds(): Long {
        val until = runCatching { dataStoreManager.getString(COOLDOWN_KEY).first()?.toLongOrNull() }.getOrNull() ?: return 0L
        return ((until - nowMs()) / 1000L).coerceAtLeast(0L)
    }

    private suspend fun startCooldown(seconds: Long) {
        runCatching { dataStoreManager.putString(COOLDOWN_KEY, (nowMs() + seconds * 1000L).toString()) }
    }

    private suspend fun requireNoCooldown() {
        val left = cooldownSeconds()
        if (left > 0) throw IllegalStateException("Spotify masih membatasi permintaan dari akun atau jaringan ini (429). Coba lagi dalam ${waitText(left)}. Aplikasi berhenti mengirim permintaan supaya blokirnya tidak makin lama. Sementara itu kamu bisa mengimpor lewat file.")
    }

    private suspend fun getJson(url: String): JsonObject {
        var attempt = 0
        requireNoCooldown()
        while (true) {
            val response: HttpResponse = http.get(url) { header(HttpHeaders.Authorization, "Bearer $token") }
            val text = response.bodyAsText()
            if (response.status.isSuccess()) return json.parseToJsonElement(text).jsonObject
            if (response.status.value == 429) {
                // Spotify memberi tahu berapa detik harus menunggu; hormati itu, jangan menekan terus.
                val wait = response.headers["Retry-After"]?.trim()?.toLongOrNull() ?: 5L
                if (attempt < 1 && wait <= 10) {
                    attempt++
                    _state.value = _state.value.copy(progress = "Spotify meminta menunggu ${wait} detik…")
                    delay(wait * 1000L + 500L)
                    continue
                }
                // Ingat blokirnya (minimal 2 menit) supaya layar ini dan impor berikutnya tidak memperpanjangnya.
                val hold = maxOf(wait, 120L)
                startCooldown(hold)
                throw IllegalStateException(
                    if (wait >= 600) {
                        "Spotify memblokir sementara permintaan dari akun atau jaringan ini (429). Coba lagi dalam ${waitText(wait)}. Sementara itu, kamu bisa mengimpor lewat file."
                    } else {
                        "Spotify membatasi permintaan (429). Tunggu ${waitText(hold)} lalu coba lagi."
                    },
                )
            }
            throw IllegalStateException(
                when (response.status.value) {
                    401 -> "Sesi Spotify habis. Masuk ke Spotify lagi di Setelan."
                    403 -> "Spotify menolak akses daftar playlist (403). Endpoint ini mungkin dibatasi untuk token pemutar web."
                    else -> "Spotify menjawab ${response.status.value}."
                },
            )
        }
    }

    private companion object {
        const val CACHE_KEY = "SonaviaSpotifyPlaylists"
        const val COOLDOWN_KEY = "SonaviaSpotifyBlockedUntil"
    }
}
