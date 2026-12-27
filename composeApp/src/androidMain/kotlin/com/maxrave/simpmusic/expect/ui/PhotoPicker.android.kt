package com.maxrave.simpmusic.expect.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue

/**
 * Android Photo Picker: no READ_MEDIA_IMAGES or storage permission is requested.
 * The returned URI is temporary; callers must copy processed bytes into app-private storage
 * before relying on the image after the picker grant expires.
 */
@Composable
actual fun photoPickerResult(onResultUri: (String?) -> Unit): PhotoPickerLauncher {
    val callback by rememberUpdatedState(onResultUri)
    val resultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        callback(uri?.toString())
    }
    return remember(resultLauncher) {
        object : PhotoPickerLauncher {
            override fun launch() {
                resultLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            }
        }
    }
}
