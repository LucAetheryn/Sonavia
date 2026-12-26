package com.maxrave.media3.exoplayer

import android.media.AudioFormat
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioTrackFormatTest {
    @Test
    fun reportsKnownPcmFormats() {
        assertEquals("PCM 8-bit" to 8, AudioTrackFormat.describe(AudioFormat.ENCODING_PCM_8BIT, Build.VERSION_CODES.R))
        assertEquals("PCM 16-bit" to 16, AudioTrackFormat.describe(AudioFormat.ENCODING_PCM_16BIT, Build.VERSION_CODES.R))
        assertEquals("PCM float" to null, AudioTrackFormat.describe(AudioFormat.ENCODING_PCM_FLOAT, Build.VERSION_CODES.R))
    }

    @Test
    fun packedFormatsAreOnlyNamedOnAndroid12AndNewer() {
        val packed24 = AudioFormat.ENCODING_PCM_24BIT_PACKED
        assertEquals("Encoding #$packed24" to null, AudioTrackFormat.describe(packed24, Build.VERSION_CODES.R))
        assertEquals("PCM 24-bit packed" to 24, AudioTrackFormat.describe(packed24, Build.VERSION_CODES.S))
        assertEquals("PCM 32-bit" to 32, AudioTrackFormat.describe(AudioFormat.ENCODING_PCM_32BIT, Build.VERSION_CODES.S))
    }

    @Test
    fun unknownAndMissingFormatsStayExplicit() {
        assertEquals("Encoding #123456" to null, AudioTrackFormat.describe(123456, Build.VERSION_CODES.UPSIDE_DOWN_CAKE))
        assertEquals(null to null, AudioTrackFormat.describe(null, Build.VERSION_CODES.UPSIDE_DOWN_CAKE))
    }
}
