package com.maxrave.media3.exoplayer

import android.media.AudioFormat
import android.os.Build

/** Describes the PCM format handed to Android; it is not the physical DAC's output format. */
internal object AudioTrackFormat {
    fun describe(encoding: Int?, sdkInt: Int): Pair<String?, Int?> =
        when {
            encoding == null -> null to null
            encoding == AudioFormat.ENCODING_PCM_8BIT -> "PCM 8-bit" to 8
            encoding == AudioFormat.ENCODING_PCM_16BIT -> "PCM 16-bit" to 16
            encoding == AudioFormat.ENCODING_PCM_FLOAT -> "PCM float" to null
            sdkInt >= Build.VERSION_CODES.S && encoding == AudioFormat.ENCODING_PCM_24BIT_PACKED -> "PCM 24-bit packed" to 24
            sdkInt >= Build.VERSION_CODES.S && encoding == AudioFormat.ENCODING_PCM_32BIT -> "PCM 32-bit" to 32
            else -> "Encoding #$encoding" to null
        }
}
