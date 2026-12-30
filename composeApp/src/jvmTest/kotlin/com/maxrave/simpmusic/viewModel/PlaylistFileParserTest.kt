package com.maxrave.simpmusic.viewModel

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlaylistFileParserTest {
    @Test
    fun m3uWithExtinfGivesArtistAndTitle() {
        val json = PlaylistFileParser.toLinkJson("#EXTM3U\n#PLAYLIST:Santai\n#EXTINF:215,Dewa 19 - Kangen\nhttps://music.youtube.com/watch?v=x\n")
        assertNotNull(json)
        assertTrue(json.contains("\"title\":\"Kangen\""))
        assertTrue(json.contains("Dewa 19"))
        assertTrue(json.contains("Santai"))
        assertTrue(json.contains("\"durationSeconds\":215"))
    }

    @Test
    fun csvFromSonaviaExportIsRead() {
        val csv = "Judul,Artis,Album,Durasi (detik),ID video,Tautan\n\"Halo, Dunia\",Isyana,Album A,200,abc,https://x\n"
        val json = PlaylistFileParser.toLinkJson(csv)
        assertNotNull(json)
        assertTrue(json.contains("Halo, Dunia"))
        assertTrue(json.contains("Isyana"))
    }

    @Test
    fun csvWithMillisecondDurationsIsConverted() {
        val csv = "Track Name,Artist Name(s),Album Name,Duration (ms)\nHujan,Utopia,Satu,180000\n"
        val json = PlaylistFileParser.toLinkJson(csv)
        assertNotNull(json)
        assertTrue(json.contains("\"durationSeconds\":180"))
    }

    @Test
    fun textWithoutTracksIsRejected() {
        assertNull(PlaylistFileParser.toLinkJson("hello"))
    }
}
