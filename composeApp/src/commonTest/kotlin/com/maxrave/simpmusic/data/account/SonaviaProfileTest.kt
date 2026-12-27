package com.maxrave.simpmusic.data.account

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class SonaviaProfileTest {
    @Test fun usernameValidationEnforcesPatternAndBounds() {
        listOf("abc", "a_b", "a.b", "user2026").forEach { assertTrue(SonaviaProfileRules.validUsername(it)) }
        listOf("ab", ".abc", "abc.", "a..b", "Upper", "a-b", "a".repeat(21)).forEach {
            assertFalse(SonaviaProfileRules.validUsername(it), it)
        }
    }

    @Test fun usernameDraftStatusDistinguishesInvalidUnchangedAndCheckable() {
        assertEquals(UsernameDraftStatus.UNCHANGED, usernameDraftStatus("current_name", "current_name"))
        assertEquals(UsernameDraftStatus.INVALID, usernameDraftStatus("ab", "current_name"))
        assertEquals(UsernameDraftStatus.NEEDS_AVAILABILITY_CHECK, usernameDraftStatus("new_name", "current_name"))
    }

    @Test fun displayNameIsTrimmedAndBounded() {
        assertTrue(SonaviaProfileRules.validDisplayName("  Sonavia  "))
        assertFalse(SonaviaProfileRules.validDisplayName("   "))
        assertFalse(SonaviaProfileRules.validDisplayName("x".repeat(41)))
        assertEquals("Lucky Praditya", SonaviaProfileRules.normalizedDisplayName("  Lucky   Praditya "))
    }

    @Test fun initialNamesAreCleanedAndCollisionGetsSuffix() {
        assertEquals("lucky.praditya", SonaviaProfileRules.usernameFromEmail("lucky.praditya@example.com"))
        assertEquals("lucky.praditya2", SonaviaProfileRules.usernameFromEmail("lucky.praditya@example.com") { it == "lucky.praditya" })
        assertTrue(SonaviaProfileRules.validUsername(SonaviaProfileRules.usernameFromEmail("!!!@example.com")))
        assertEquals("Lucky Praditya", SonaviaProfileRules.displayNameFromEmail("lucky.praditya@example.com"))
        assertEquals("A B C1", SonaviaProfileRules.displayNameFromEmail("a_b-c1@x.id"))
        assertEquals("Pendengar Sonavia", SonaviaProfileRules.displayNameFromEmail("@x.id"))
    }

    @Test fun avatarSeedIsDeterministicAndStyleSensitive() {
        assertEquals(SonaviaProfileRules.avatarSeed("lucky", 2), SonaviaProfileRules.avatarSeed("lucky", 2))
        assertNotEquals(SonaviaProfileRules.avatarSeed("lucky", 2), SonaviaProfileRules.avatarSeed("lucky", 3))
    }

    @Test fun firestoreFieldsOmitDisabledSnapshotsAndLimitLists() {
        val profile = SonaviaProfile(
            displayName = "Lucky", username = "lucky", avatarStyle = 2, joinedAt = 1L, public = true,
            show = ProfileVisibility(streak = true, minutes = false, topSongs = true, topArtists = false),
            streakDays = 4, minutes30d = 99, plays30d = 20,
            topSongs = (1..8).map { PublicSong("Track $it", "Artist $it") },
            topArtists = (1..8).map { "Artist $it" },
        )
        val fields = buildFirestoreProfileFields(profile)
        assertTrue("streakDays" in fields)
        assertFalse("minutes30d" in fields)
        assertFalse("plays30d" in fields)
        assertTrue("topSongs" in fields)
        assertFalse("topArtists" in fields)
        val songs = fields["topSongs"]!!.toString()
        assertTrue(songs.contains("Track 5"))
        assertFalse(songs.contains("Track 6"))

        assertEquals("Lucky", fields["displayName"]?.jsonObject?.get("stringValue")?.jsonPrimitive?.content)
        assertEquals("lucky", fields["username"]?.jsonObject?.get("stringValue")?.jsonPrimitive?.content)
        assertEquals("2", fields["avatarStyle"]?.jsonObject?.get("integerValue")?.jsonPrimitive?.content)
        assertEquals("1", fields["joinedAt"]?.jsonObject?.get("integerValue")?.jsonPrimitive?.content)
        assertEquals("true", fields["public"]?.jsonObject?.get("booleanValue")?.jsonPrimitive?.content)
        val showFields = fields["show"]!!.jsonObject["mapValue"]!!.jsonObject["fields"]!!.jsonObject
        assertEquals("true", showFields["streak"]!!.jsonObject["booleanValue"]!!.jsonPrimitive.content)
        assertEquals("false", showFields["minutes"]!!.jsonObject["booleanValue"]!!.jsonPrimitive.content)

        val privateFields = buildFirestoreProfileFields(profile.copy(public = false))
        assertFalse("streakDays" in privateFields)
        assertFalse("topSongs" in privateFields)
    }

    @Test fun snapshotOnlyIncludesEnabledSectionsAndCapsTopLists() {
        val snapshot = createProfileStatsSnapshot(
            public = true,
            show = ProfileVisibility(streak = true, minutes = false, topSongs = true, topArtists = true),
            streakDays = 7, minutes30d = 800, plays30d = 50,
            topSongs = (1..8).map { PublicSong("Lagu $it", "Artis $it") },
            topArtists = (1..8).map { "Artis $it" },
        )
        assertEquals(7, snapshot.streakDays)
        assertEquals(null, snapshot.minutes30d)
        assertEquals(null, snapshot.plays30d)
        assertEquals(5, snapshot.topSongs.size)
        assertEquals(5, snapshot.topArtists.size)
    }

    @Test fun snapshotLeavesMissingAnalyticsAsMissing() {
        val snapshot = createProfileStatsSnapshot(
            public = true,
            show = ProfileVisibility(streak = true, minutes = true),
            streakDays = null, minutes30d = null, plays30d = null,
            topSongs = emptyList(), topArtists = emptyList(),
        )
        assertEquals(null, snapshot.streakDays)
        assertEquals(null, snapshot.minutes30d)
        assertEquals(null, snapshot.plays30d)
    }

    @Test fun masterPublicSwitchOffProducesAnEmptySnapshot() {
        val snapshot = createProfileStatsSnapshot(
            public = false,
            show = ProfileVisibility(true, true, true, true),
            streakDays = 9, minutes30d = 900, plays30d = 99,
            topSongs = listOf(PublicSong("Lagu", "Artis")),
            topArtists = listOf("Artis"),
        )
        assertEquals(ProfileStatsSnapshot(), snapshot)
    }

    @Test fun avatarJpegQualityAndLimitsAreEnforced() {
        assertEquals(70, selectAvatarJpegQuality { q -> when (q) { 90 -> 52000; 80 -> 43000; 70 -> 39000; else -> 10000 } })
        assertEquals(null, selectAvatarJpegQuality { 45000 })
        assertTrue(validateAvatarJpeg(ByteArray(40000) { 1 }))
        assertFalse(validateAvatarJpeg(ByteArray(40001) { 1 }))
        assertFalse(validateAvatarJpeg(byteArrayOf()))
    }
    @Test fun profileMediaBase64RoundTripsAndRejectsCorruption() {
        val bytes = byteArrayOf(0, 1, 2, 3, -1, 100)
        assertEquals(bytes.toList(), decodeProfileMediaBase64(encodeProfileMediaBase64(bytes))?.toList())
        assertEquals(null, decodeProfileMediaBase64("###="))
    }
    @Test fun firestoreMediaFieldsAreBoundedAndPreserveCoverByOmission() {
        val fields = buildProfileMediaFields("YWJj", 123L)
        assertTrue("avatar" in fields); assertTrue("updatedAt" in fields); assertFalse("cover" in fields)
        assertFalse("avatar" in buildProfileMediaFields(null, 124L))
        assertEquals("123", fields["updatedAt"]!!.jsonObject["integerValue"]!!.jsonPrimitive.content)
        kotlin.test.assertFails { buildProfileMediaFields("x".repeat(70001), 1L) }
    }
    @Test fun coverJpegQualityAndLimitAreEnforced() {
        assertEquals(60, selectCoverJpegQuality(sizeAtQuality = { q -> when (q) { 90 -> 260001; 80 -> 230000; 70 -> 210001; 60 -> 180000; else -> 90000 } }))
        assertEquals(null, selectCoverJpegQuality(sizeAtQuality = { 200001 }))
        assertTrue(validateCoverJpeg(ByteArray(200000) { 1 }))
        assertFalse(validateCoverJpeg(ByteArray(200001) { 1 }))
    }
    @Test fun coverFieldsAndUpdateMaskDoNotOverwriteAvatar() {
        val fields = buildProfileCoverFields("YWJj", 456L)
        assertTrue("cover" in fields); assertFalse("avatar" in fields)
        assertEquals(listOf("cover", "updatedAt"), profileMediaUpdateMask("cover"))
        assertEquals(listOf("avatar", "updatedAt"), profileMediaUpdateMask("avatar"))
        assertEquals(null, decodeProfileMediaBase64("not-base64", 200000))
    }
    @Test fun joinedMonthUsesIndonesianMonthName() {
        // 1 Desember 2026 00:00 UTC
        assertEquals("Bergabung Desember 2026", SonaviaProfileRules.joinedMonthYear(1796083200000L))
    }
}
