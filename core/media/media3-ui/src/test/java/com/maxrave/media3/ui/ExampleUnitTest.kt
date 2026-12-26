package com.maxrave.media3.ui

import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun videoSurfaceUsesTextureViewForComposeLayering() {
        assertEquals(SURFACE_TYPE_TEXTURE_VIEW, SONAVIA_VIDEO_SURFACE_TYPE)
    }

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}