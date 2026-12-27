package com.maxrave.simpmusic.expect.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.maxrave.logger.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import java.io.File

private const val TAG = "ImageIo"
private const val COVER_DIR = "playlist_covers"

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching {
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.onFailure { Logger.w(TAG, "Could not decode image: ${it.message}") }.getOrNull()

actual suspend fun persistPickedImage(
    bytes: ByteArray,
    fileName: String,
): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            // Same place the rest of the desktop app keeps its data.
            val dir = File(System.getProperty("user.home"), ".simpmusic/$COVER_DIR").apply { mkdirs() }
            val file = File(dir, fileName)
            file.writeBytes(bytes)
            file.toURI().toString()
        }.onFailure { Logger.w(TAG, "Could not persist image: ${it.message}") }.getOrNull()
    }

private fun profileAvatarFile(uid: String): File {
    val safe = uid.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(128)
    require(safe.isNotBlank())
    return File(File(System.getProperty("user.home"), ".simpmusic/profile_avatars").apply { mkdirs() }, "profile_avatar_$safe.jpg")
}
actual fun profileAvatarUri(uid: String): String? = runCatching { profileAvatarFile(uid).takeIf { it.isFile }?.toURI()?.toString() }.getOrNull()
actual suspend fun persistProfileAvatar(uid: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
    runCatching { require(bytes.isNotEmpty() && bytes.size <= 40000); profileAvatarFile(uid).apply { writeBytes(bytes) }.toURI().toString() }.getOrNull()
}
actual suspend fun deleteProfileAvatar(uid: String): Boolean = withContext(Dispatchers.IO) {
    runCatching { profileAvatarFile(uid).let { !it.exists() || it.delete() } }.getOrDefault(false)
}
actual suspend fun createAvatarJpeg(uri: String, zoom: Float, panX: Float, panY: Float): ByteArray? = null
