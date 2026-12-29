package com.maxrave.simpmusic.data.account

import com.maxrave.ktorext.getEngine
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * REST Firestore untuk profil. Username, profil, dan pelepasan username ditulis dalam satu
 * documents:commit agar tidak ada keadaan setengah tersimpan. Tidak memakai Firebase SDK.
 */
class SonaviaProfileClient {
    private val http = HttpClient(getEngine())
    private val json = Json { ignoreUnknownKeys = true }

    private fun profileName(uid: String) =
        "projects/${SonaviaCloudConfig.PROJECT_ID}/databases/(default)/documents/profiles/$uid"

    private fun usernameName(username: String) =
        "projects/${SonaviaCloudConfig.PROJECT_ID}/databases/(default)/documents/usernames/$username"

    private fun documentsUrl(path: String) =
        "https://firestore.googleapis.com/v1/projects/${SonaviaCloudConfig.PROJECT_ID}/databases/(default)/documents/$path"

    private fun profileMediaMask(field: String) = com.maxrave.simpmusic.data.account.profileMediaUpdateMask(field).joinToString("&") { "updateMask.fieldPaths=$it" }

    private fun commitUrl() =
        "https://firestore.googleapis.com/v1/projects/${SonaviaCloudConfig.PROJECT_ID}/databases/(default)/documents:commit"

    suspend fun putProfileMedia(session: SonaviaSession, avatarBase64: String?) {
        val fields = buildProfileMediaFields(avatarBase64, kotlin.time.Clock.System.now().toEpochMilliseconds())
        val response = http.request {
            method = HttpMethod.Patch
            url(documentsUrl("profileMedia/${session.uid}") + "?" + profileMediaMask("avatar"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("fields", fields) }.toString())
        }
        parse(response)
    }

    suspend fun putProfileCover(session: SonaviaSession, coverBase64: String?) {
        val fields = buildProfileCoverFields(coverBase64, kotlin.time.Clock.System.now().toEpochMilliseconds())
        val response = http.request {
            method = HttpMethod.Patch
            url(documentsUrl("profileMedia/${session.uid}") + "?" + profileMediaMask("cover"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("fields", fields) }.toString())
        }
        parse(response)
    }
    suspend fun getProfileCover(session: SonaviaSession): String? {
        val response = http.request {
            method = HttpMethod.Get
            url(documentsUrl("profileMedia/${session.uid}"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
        }
        if (response.status == HttpStatusCode.NotFound) return null
        return parse(response)["fields"]?.jsonObject?.get("cover")?.jsonObject?.get("stringValue")?.jsonPrimitive?.content
    }
    suspend fun getProfileMedia(session: SonaviaSession): String? {
        val response = http.request {
            method = HttpMethod.Get
            url(documentsUrl("profileMedia/${session.uid}"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
        }
        if (response.status == HttpStatusCode.NotFound) return null
        return parse(response)["fields"]?.jsonObject?.get("avatar")?.jsonObject?.get("stringValue")?.jsonPrimitive?.content
    }

    suspend fun getProfile(session: SonaviaSession): SonaviaProfile? {
        val response = http.request {
            method = HttpMethod.Get
            url(documentsUrl("profiles/${session.uid}"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
        }
        if (response.status == HttpStatusCode.NotFound) return null
        val root = parse(response)
        val fields = root["fields"]?.jsonObject ?: return null
        val show = fields["show"]?.jsonObject?.get("mapValue")?.jsonObject?.get("fields")?.jsonObject
        val visibility = ProfileVisibility(
            streak = show?.bool("streak") ?: false,
            minutes = show?.bool("minutes") ?: false,
            topSongs = show?.bool("topSongs") ?: false,
            topArtists = show?.bool("topArtists") ?: false,
        )
        val songs = fields["topSongs"]?.jsonObject?.get("arrayValue")?.jsonObject
            ?.get("values")?.jsonArray.orEmpty().mapNotNull { item ->
                val song = item.jsonObject["mapValue"]?.jsonObject?.get("fields")?.jsonObject ?: return@mapNotNull null
                val title = song.string("title") ?: return@mapNotNull null
                val artist = song.string("artist") ?: return@mapNotNull null
                PublicSong(title, artist, publicImageUrl(song.string("thumbnail")))
            }.take(5)
        val artists = fields["topArtists"]?.jsonObject?.get("arrayValue")?.jsonObject
            ?.get("values")?.jsonArray.orEmpty().mapNotNull { it.jsonObject["stringValue"]?.jsonPrimitive?.content }.take(5)
        val artistImages = fields["topArtistImages"]?.jsonObject?.get("arrayValue")?.jsonObject
            ?.get("values")?.jsonArray.orEmpty().map { publicImageUrl(it.jsonObject["stringValue"]?.jsonPrimitive?.content).orEmpty() }.take(5)
        return SonaviaProfile(
            displayName = fields.string("displayName").orEmpty(),
            username = fields.string("username").orEmpty(),
            avatarStyle = fields.int("avatarStyle") ?: 0,
            coverStyle = fields.int("coverStyle"),
            joinedAt = fields.long("joinedAt") ?: 0L,
            public = fields.bool("public") ?: false,
            show = visibility,
            streakDays = fields.int("streakDays"),
            minutes30d = fields.int("minutes30d"),
            plays30d = fields.int("plays30d"),
            topSongs = songs,
            topArtists = artists,
            topArtistImages = artistImages,
        )
    }

    /** true berarti tersedia; false berarti sudah dipakai. Pemeriksaan ini bukan reservasi. */
    suspend fun isUsernameAvailable(session: SonaviaSession, username: String): Boolean {
        require(SonaviaProfileRules.validUsername(username)) { "Nama pengguna tidak valid." }
        val response = http.request {
            method = HttpMethod.Get
            url(documentsUrl("usernames/$username"))
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
        }
        if (response.status == HttpStatusCode.NotFound) return true
        if (response.status == HttpStatusCode.Forbidden) throw SonaviaAccountException(RULES_NOT_UPDATED)
        parse(response)
        return false
    }

    /**
     * [previousUsername] null untuk profil pertama. Perubahan nama memakai tepat tiga writes:
     * create reservasi baru (exists=false), update profil, delete reservasi lama.
     */
    suspend fun saveProfile(
        session: SonaviaSession,
        profile: SonaviaProfile,
        previousUsername: String? = null,
    ) {
        val safe = SonaviaProfileRules.sanitizedForSave(profile)
        val fields = buildFirestoreProfileFields(safe)
        val writes = mutableListOf<JsonObject>()
        if (previousUsername == null || previousUsername != safe.username) {
            writes += buildJsonObject {
                put("update", buildJsonObject {
                    put("name", usernameName(safe.username))
                    put("fields", buildJsonObject {
                        put("uid", buildJsonObject { put("stringValue", session.uid) })
                    })
                })
                put("currentDocument", buildJsonObject { put("exists", false) })
            }
        }
        writes += buildJsonObject {
            put("update", buildJsonObject {
                put("name", profileName(session.uid))
                put("fields", fields)
            })
        }
        if (previousUsername != null && previousUsername != safe.username) {
            writes += buildJsonObject {
                put("delete", usernameName(previousUsername))
                put("currentDocument", buildJsonObject { put("exists", true) })
            }
        }
        commit(session, writes)
    }

    /**
     * Langkah 1 autentikasi ulang; langkah 2 menghapus tiga dokumen atomik; langkah 3 menghapus
     * akun Auth. Jika langkah 3 gagal, pemanggilan ulang aman: penghapusan dokumen bersifat idempoten.
     * Pemanggil wajib menghapus sesi DataStore hanya setelah fungsi ini berhasil.
     */
    suspend fun deleteAccount(session: SonaviaSession, password: String, username: String) {
        require(password.isNotEmpty()) { "Masukkan kata sandi." }
        val reauthenticated = SonaviaAccountClient().signIn(session.email, password)
        val writes = listOf(
            buildJsonObject { put("delete", documentsUrl("users/${session.uid}").removePrefix("https://firestore.googleapis.com/v1/")) },
            buildJsonObject { put("delete", profileName(session.uid)) },
            buildJsonObject { put("delete", documentsUrl("profileMedia/${session.uid}").removePrefix("https://firestore.googleapis.com/v1/")) },
            buildJsonObject { put("delete", usernameName(username)) },
        )
        commit(reauthenticated, writes)
        val response = http.request {
            method = HttpMethod.Post
            url("https://identitytoolkit.googleapis.com/v1/accounts:delete?key=${SonaviaCloudConfig.API_KEY}")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("idToken", reauthenticated.idToken) }.toString())
        }
        parse(response)
    }

    private suspend fun commit(session: SonaviaSession, writes: List<JsonObject>) {
        val response = http.request {
            method = HttpMethod.Post
            url(commitUrl())
            header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("writes", JsonArray(writes)) }.toString())
        }
        try {
            parse(response)
        } catch (error: SonaviaAccountException) {
            if (error.message?.contains("ALREADY_EXISTS") == true ||
                error.message?.contains("FAILED_PRECONDITION") == true ||
                error.message?.contains("ABORTED") == true
            ) throw SonaviaAccountException("Sudah dipakai.")
            throw error
        }
    }

    private suspend fun parse(response: HttpResponse): JsonObject {
        val body = response.bodyAsText()
        val root = runCatching { json.parseToJsonElement(body).jsonObject }
            .getOrElse { throw SonaviaAccountException("Jawaban server tidak terbaca (${response.status.value}).") }
        if (!response.status.isSuccess()) {
            val code = root["error"]?.jsonObject?.get("status")?.jsonPrimitive?.content
                ?: root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content.orEmpty()
            when {
                response.status == HttpStatusCode.Forbidden || code.contains("PERMISSION_DENIED") ->
                    throw SonaviaAccountException(RULES_NOT_UPDATED)
                code.contains("ALREADY_EXISTS") || code.contains("FAILED_PRECONDITION") || code.contains("ABORTED") ->
                    throw SonaviaAccountException("Sudah dipakai.")
                code.contains("INVALID_PASSWORD") || code.contains("INVALID_LOGIN_CREDENTIALS") ->
                    throw SonaviaAccountException("Kata sandi salah.")
                else -> throw SonaviaAccountException("Permintaan akun gagal. Coba lagi nanti.")
            }
        }
        return root
    }

    private fun JsonObject.string(name: String): String? =
        this[name]?.jsonObject?.get("stringValue")?.jsonPrimitive?.content

    private fun JsonObject.bool(name: String): Boolean? =
        this[name]?.jsonObject?.get("booleanValue")?.jsonPrimitive?.content?.toBooleanStrictOrNull()

    private fun JsonObject.int(name: String): Int? =
        this[name]?.jsonObject?.get("integerValue")?.jsonPrimitive?.content?.toIntOrNull()

    private fun JsonObject.long(name: String): Long? =
        this[name]?.jsonObject?.get("integerValue")?.jsonPrimitive?.content?.toLongOrNull()

    companion object {
        const val RULES_NOT_UPDATED = "Aturan basis data belum diperbarui. Coba lagi nanti."
    }
}
