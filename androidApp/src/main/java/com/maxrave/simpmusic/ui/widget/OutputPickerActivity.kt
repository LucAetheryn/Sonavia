package com.maxrave.simpmusic.ui.widget

import android.app.Activity
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import android.os.Bundle
import android.provider.Settings

/** Short-lived foreground host for Android's system media-output picker. */
class OutputPickerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val shown = runCatching {
                MediaRouter2.getInstance(this).showSystemOutputSwitcher()
            }.getOrDefault(false)
            if (!shown) openSoundSettings()
        } else {
            openSoundSettings()
        }
        finish()
    }

    private fun openSoundSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
    }
}
