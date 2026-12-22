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
import kotlin.time.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Sesi masuk yang disimpan di perangkat. Kata sandi tidak pernah disimpan. */
@Serializable
data class SonaviaSession(
    val uid: String,
    val email: String,
    val idToken: String,
    val refreshToken: String,
    val expiresAtMs: Long,
)

class SonaviaAccountException(
    message: String,
) : Exception(message)

/**
 * Akun email + kata sandi lewat REST Firebase Auth, dan satu dokumen cadangan per pengguna di
 * Firestore (users/{uid}, field `backup`). Tanpa SDK Firebase, jadi tanpa komponen tertutup.
 * Belum diuji terhadap proyek Firebase sungguhan.
 */
class SonaviaAccountClient {
    private val http = HttpClient(getEngine())
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun signUp(
        email: String,
        password: String,
    ): SonaviaSession = authenticate("accounts:signUp", email, password)

    suspend fun signIn(
        email: String,
        password: String,
    ): SonaviaSession = authenticate("accounts:signInWithPassword", email, password)

    private suspend fun authenticate(
        path: String,
        email: String,
        password: String,
    ): SonaviaSession {
        requireConfigured()
        val response =
            http.request {
                method = HttpMethod.Post
                url("https://identitytoolkit.googleapis.com/v1/$path?key=${SonaviaCloudConfig.API_KEY}")
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put("email", email.trim())
                        put("password", password)
                        put("returnSecureToken", true)
                    }.toString(),
                )
            }
        val root = parse(response)
        return SonaviaSession(
            uid = root.str("localId"),
            email = root["email"]?.jsonPrimitive?.content ?: email.trim(),
            idToken = root.str("idToken"),
            refreshToken = root.str("refreshToken"),
            expiresAtMs = Clock.System.now().toEpochMilliseconds() + root.str("expiresIn").toLong() * 1000L,
        )
    }

    /** Memperbarui token bila hampir habis; mengembalikan sesi yang sama bila masih berlaku. */
    suspend fun fresh(session: SonaviaSession): SonaviaSession {
        if (session.expiresAtMs - Clock.System.now().toEpochMilliseconds() > 60_000L) return session
        requireConfigured()
        val response =
            http.request {
                method = HttpMethod.Post
                url("https://securetoken.googleapis.com/v1/token?key=${SonaviaCloudConfig.API_KEY}")
                contentType(ContentType.Application.FormUrlEncoded)
                setBody("grant_type=refresh_token&refresh_token=${session.refreshToken}")
            }
        val root = parse(response)
        return session.copy(
            idToken = root.str("id_token"),
            refreshToken = root["refresh_token"]?.jsonPrimitive?.content ?: session.refreshToken,
            expiresAtMs = Clock.System.now().toEpochMilliseconds() + root.str("expires_in").toLong() * 1000L,
        )
    }

    private fun documentUrl(uid: String) =
        "https://firestore.googleapis.com/v1/projects/${SonaviaCloudConfig.PROJECT_ID}/databases/(default)/documents/users/$uid"

    suspend fun putBackup(
        session: SonaviaSession,
        backup: String,
    ) {
        requireConfigured()
        // Batas dokumen Firestore ~1 MB; aturan keamanan menolak di atas 900 KB.
        if (backup.length > 800_000) throw SonaviaAccountException("Pustaka terlalu besar untuk satu cadangan awan.")
        val response =
            http.request {
                method = HttpMethod.Patch
                url("${documentUrl(session.uid)}?updateMask.fieldPaths=backup&updateMask.fieldPaths=updatedAt")
                header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put(
                            "fields",
                            buildJsonObject {
                                put("backup", buildJsonObject { put("stringValue", backup) })
                                put(
                                    "updatedAt",
                                    buildJsonObject { put("integerValue", Clock.System.now().toEpochMilliseconds().toString()) },
                                )
                            },
                        )
                    }.toString(),
                )
            }
        parse(response)
    }

    /** Cadangan terakhir, atau null bila akun ini belum pernah mencadangkan. */
    suspend fun getBackup(session: SonaviaSession): Pair<String, Long>? {
        requireConfigured()
        val response =
            http.request {
                method = HttpMethod.Get
                url(documentUrl(session.uid))
                header(HttpHeaders.Authorization, "Bearer ${session.idToken}")
            }
        if (response.status == HttpStatusCode.NotFound) return null
        val fields = parse(response)["fields"]?.jsonObject ?: return null
        val backup = fields["backup"]?.jsonObject?.get("stringValue")?.jsonPrimitive?.content ?: return null
        val updatedAt = fields["updatedAt"]?.jsonObject?.get("integerValue")?.jsonPrimitive?.content?.toLongOrNull() ?: 0L
        return backup to updatedAt
    }

    private fun requireConfigured() {
        if (!SonaviaCloudConfig.isConfigured) throw SonaviaAccountException("Akun belum diaktifkan oleh pemilik aplikasi.")
    }

    private suspend fun parse(response: HttpResponse): JsonObject {
        val text = response.bodyAsText()
        val root =
            runCatching { json.parseToJsonElement(text).jsonObject }
                .getOrElse { throw SonaviaAccountException("Jawaban server tidak terbaca (${response.status.value}).") }
        if (!response.status.isSuccess()) {
            val code = root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content.orEmpty()
            throw SonaviaAccountException(friendly(code, response.status.value))
        }
        return root
    }

    private fun JsonObject.str(key: String): String =
        this[key]?.jsonPrimitive?.content ?: throw SonaviaAccountException("Jawaban server tidak lengkap ($key).")

    private fun friendly(
        code: String,
        status: Int,
    ): String =
        when {
            code.startsWith("EMAIL_EXISTS") -> "Email ini sudah terdaftar. Coba masuk."
            code.startsWith("INVALID_LOGIN_CREDENTIALS") ||
                code.startsWith("INVALID_PASSWORD") ||
                code.startsWith("EMAIL_NOT_FOUND") -> "Email atau kata sandi salah."
            code.startsWith("WEAK_PASSWORD") -> "Kata sandi minimal 6 karakter."
            code.startsWith("INVALID_EMAIL") -> "Format email tidak benar."
            code.startsWith("TOO_MANY_ATTEMPTS") -> "Terlalu banyak percobaan. Coba lagi nanti."
            code.startsWith("OPERATION_NOT_ALLOWED") -> "Login email belum diaktifkan di Firebase."
            code.startsWith("TOKEN_EXPIRED") || code.startsWith("INVALID_ID_TOKEN") || status == 401 -> "Sesi habis. Masuk lagi."
            status == 403 -> "Ditolak oleh aturan Firestore. Periksa aturan dan database."
            else -> "Gagal ($status${if (code.isNotBlank()) ": $code" else ""})."
        }
}
