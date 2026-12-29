package com.maxrave.simpmusic.data.account

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Model profil Sonavia. Statistik hanya boleh diisi untuk bagian yang dipublikasikan. */
data class SonaviaProfile(
    val displayName: String,
    val username: String,
    val avatarStyle: Int = 0,
    val coverStyle: Int? = null,
    val joinedAt: Long,
    val public: Boolean = false,
    val show: ProfileVisibility = ProfileVisibility(),
    val streakDays: Int? = null,
    val minutes30d: Int? = null,
    val plays30d: Int? = null,
    val topSongs: List<PublicSong> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val topArtistImages: List<String> = emptyList(),
)

data class ProfileVisibility(
    val streak: Boolean = false,
    val minutes: Boolean = false,
    val topSongs: Boolean = false,
    val topArtists: Boolean = false,
)

data class PublicSong(val title: String, val artist: String, val thumbnail: String? = null)

/** Foto yang boleh dipublikasikan: hanya https dan tidak berlebihan panjangnya (batas yang sama dengan aturan Firestore). */
fun publicImageUrl(url: String?): String? = url?.trim()?.takeIf { it.startsWith("https://") && it.length <= 400 }

enum class UsernameDraftStatus { INVALID, UNCHANGED, NEEDS_AVAILABILITY_CHECK }

fun usernameDraftStatus(value: String, currentUsername: String?): UsernameDraftStatus = when {
    currentUsername != null && value == currentUsername -> UsernameDraftStatus.UNCHANGED
    !SonaviaProfileRules.validUsername(value) -> UsernameDraftStatus.INVALID
    else -> UsernameDraftStatus.NEEDS_AVAILABILITY_CHECK
}

data class ProfileStatsSnapshot(
    val streakDays: Int? = null,
    val minutes30d: Int? = null,
    val plays30d: Int? = null,
    val topSongs: List<PublicSong> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val topArtistImages: List<String> = emptyList(),
)

/** Membentuk snapshot privat-safe dari statistik lokal sesuai saklar publik. */
fun createProfileStatsSnapshot(
    public: Boolean,
    show: ProfileVisibility,
    streakDays: Int?,
    minutes30d: Int?,
    plays30d: Int?,
    topSongs: List<PublicSong>,
    topArtists: List<String>,
    topArtistImages: List<String> = emptyList(),
): ProfileStatsSnapshot {
    if (!public) return ProfileStatsSnapshot()
    return ProfileStatsSnapshot(
        streakDays = streakDays?.coerceAtLeast(0).takeIf { show.streak },
        minutes30d = minutes30d?.coerceAtLeast(0).takeIf { show.minutes },
        plays30d = plays30d?.coerceAtLeast(0).takeIf { show.minutes },
        topSongs = topSongs.takeIf { show.topSongs }.orEmpty().take(5),
        topArtists = topArtists.takeIf { show.topArtists }.orEmpty().take(5),
        topArtistImages = topArtistImages.takeIf { show.topArtists }.orEmpty().take(5).map { publicImageUrl(it).orEmpty() },
    )
}

object SonaviaProfileRules {
    private val usernamePattern = Regex("^[a-z0-9_][a-z0-9._]{1,18}[a-z0-9_]$")
    private val invalidUsernameChars = Regex("[^a-z0-9._]")
    private val repeatedDots = Regex("\\.{2,}")

    fun validUsername(value: String): Boolean =
        value.length in 3..20 &&
            usernamePattern.matches(value) &&
            !value.startsWith('.') &&
            !value.endsWith('.') &&
            !repeatedDots.containsMatchIn(value)

    fun validDisplayName(value: String): Boolean = value.trim().length in 1..40

    fun normalizedDisplayName(value: String): String =
        value.trim().replace(Regex("\\s+"), " ").take(40)

    fun usernameFromEmail(email: String, isTaken: (String) -> Boolean = { false }): String {
        val local = email.substringBefore('@').lowercase()
        var base = invalidUsernameChars.replace(local, "_")
        base = repeatedDots.replace(base, ".").trim('.').trim('_').take(20)
        if (base.length < 3) base = (("son" + base).take(20))
        if (validUsername(base) && !isTaken(base)) return base
        for (suffix in 2..9999) {
            val tail = suffix.toString()
            val candidate = base.take(20 - tail.length) + tail
            if (validUsername(candidate) && !isTaken(candidate)) return candidate
        }
        throw IllegalStateException("Tidak bisa membuat nama pengguna unik.")
    }

    fun displayNameFromEmail(email: String): String {
        val local = email.substringBefore('@')
            .replace(Regex("[._+-]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val words = normalizedDisplayName(local.ifBlank { "Pendengar Sonavia" })
            .split(' ')
            .filter(String::isNotBlank)
        return words.joinToString(" ") { word ->
            word.replaceFirstChar { first -> first.titlecase() }
        }
    }

    /** Hash stabil lintas pemanggilan; tidak memakai random maupun data jaringan. */
    fun avatarSeed(username: String, style: Int): Int {
        require(style in 0..5)
        return 31 * username.lowercase().hashCode() + style
    }

    fun joinedMonthYear(epochMillis: Long): String {
        val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC)
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember",
        )
        return "Bergabung ${months[date.monthNumber - 1]} ${date.year}"
    }

    fun sanitizedForSave(profile: SonaviaProfile): SonaviaProfile {
        require(validDisplayName(profile.displayName)) { "Nama tampilan harus 1–40 karakter." }
        require(validUsername(profile.username)) { "Nama pengguna tidak valid." }
        require(profile.avatarStyle in 0..5)
        val snapshot = createProfileStatsSnapshot(
            public = profile.public,
            show = profile.show,
            streakDays = profile.streakDays,
            minutes30d = profile.minutes30d,
            plays30d = profile.plays30d,
            topSongs = profile.topSongs,
            topArtists = profile.topArtists,
            topArtistImages = profile.topArtistImages,
        )
        return profile.copy(
            displayName = normalizedDisplayName(profile.displayName),
            streakDays = snapshot.streakDays,
            minutes30d = snapshot.minutes30d,
            plays30d = snapshot.plays30d,
            topSongs = snapshot.topSongs,
            topArtists = snapshot.topArtists,
            topArtistImages = snapshot.topArtistImages,
        )
    }
}

/** Firestore REST typed fields. Snapshot yang mati tidak pernah diserialisasi. */
fun buildFirestoreProfileFields(input: SonaviaProfile): JsonObject {
    val profile = SonaviaProfileRules.sanitizedForSave(input)
    return buildJsonObject {
        put("displayName", buildJsonObject { put("stringValue", profile.displayName) })
        put("username", buildJsonObject { put("stringValue", profile.username) })
        put("avatarStyle", buildJsonObject { put("integerValue", profile.avatarStyle.toString()) })
        profile.coverStyle?.let { style -> put("coverStyle", buildJsonObject { put("integerValue", style.coerceIn(0, 5).toString()) }) }
        put("joinedAt", buildJsonObject { put("integerValue", profile.joinedAt.toString()) })
        put("public", buildJsonObject { put("booleanValue", profile.public) })
        put("show", buildJsonObject {
            put("mapValue", buildJsonObject {
                put("fields", buildJsonObject {
                    put("streak", buildJsonObject { put("booleanValue", profile.show.streak) })
                    put("minutes", buildJsonObject { put("booleanValue", profile.show.minutes) })
                    put("topSongs", buildJsonObject { put("booleanValue", profile.show.topSongs) })
                    put("topArtists", buildJsonObject { put("booleanValue", profile.show.topArtists) })
                })
            })
        })
        if (profile.public && profile.show.streak && profile.streakDays != null)
            put("streakDays", buildJsonObject { put("integerValue", profile.streakDays.toString()) })
        if (profile.public && profile.show.minutes && profile.minutes30d != null)
            put("minutes30d", buildJsonObject { put("integerValue", profile.minutes30d.toString()) })
        if (profile.public && profile.show.minutes && profile.plays30d != null)
            put("plays30d", buildJsonObject { put("integerValue", profile.plays30d.toString()) })
        if (profile.public && profile.show.topSongs && profile.topSongs.isNotEmpty()) {
            put("topSongs", buildJsonObject {
                put("arrayValue", buildJsonObject {
                    put("values", JsonArray(profile.topSongs.take(5).map { song ->
                        buildJsonObject {
                            put("mapValue", buildJsonObject {
                                put("fields", buildJsonObject {
                                    put("title", buildJsonObject { put("stringValue", song.title.take(160)) })
                                    put("artist", buildJsonObject { put("stringValue", song.artist.take(120)) })
                                    publicImageUrl(song.thumbnail)?.let { put("thumbnail", buildJsonObject { put("stringValue", it) }) }
                                })
                            })
                        }
                    }))
                })
            })
        }
        if (profile.public && profile.show.topArtists && profile.topArtists.isNotEmpty()) {
            put("topArtists", buildJsonObject {
                put("arrayValue", buildJsonObject {
                    put("values", JsonArray(profile.topArtists.take(5).map { artist ->
                        buildJsonObject { put("stringValue", artist.take(120)) }
                    }))
                })
            })
            if (profile.topArtistImages.any { it.isNotBlank() }) {
                put("topArtistImages", buildJsonObject {
                    put("arrayValue", buildJsonObject {
                        put("values", JsonArray(profile.topArtists.take(5).indices.map { i ->
                            buildJsonObject { put("stringValue", publicImageUrl(profile.topArtistImages.getOrNull(i)).orEmpty()) }
                        }))
                    })
                })
            }
        }
    }
}
