package com.maxrave.simpmusic.expect.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.maxrave.data.io.fileDir
import com.maxrave.data.io.fileSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath
import org.jetbrains.skia.Image
import platform.Foundation.NSURL

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? = runCatching {
    Image.makeFromEncoded(bytes).toComposeImageBitmap()
}.getOrNull()

actual suspend fun persistPickedImage(bytes: ByteArray, fileName: String): String? = withContext(Dispatchers.IO) {
    runCatching {
        val directory = "${fileDir()}/playlist_covers".toPath()
        val name = fileName.substringAfterLast('/').substringAfterLast('\\')
        require(name.isNotBlank() && name != "." && name != "..")
        fileSystem().createDirectories(directory)
        val file = directory / name
        fileSystem().write(file) { write(bytes) }
        NSURL.fileURLWithPath(file.toString()).absoluteString
    }.getOrNull()
}

private fun profileAvatarPath(uid: String) =
    "${fileDir()}/profile_avatars/profile_avatar_${uid.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(128)}.jpg"
actual fun profileAvatarUri(uid: String): String? = runCatching {
    val path = profileAvatarPath(uid)
    path.takeIf { fileSystem().exists(it.toPath()) }?.let { NSURL.fileURLWithPath(it).absoluteString }
}.getOrNull()
actual suspend fun persistProfileAvatar(uid: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
    runCatching {
        require(bytes.isNotEmpty() && bytes.size <= 40000)
        val path = profileAvatarPath(uid).toPath()
        fileSystem().createDirectories(path.parent!!)
        fileSystem().write(path) { write(bytes) }
        NSURL.fileURLWithPath(path.toString()).absoluteString
    }.getOrNull()
}
actual suspend fun deleteProfileAvatar(uid: String): Boolean = withContext(Dispatchers.IO) {
    runCatching { val path = profileAvatarPath(uid).toPath(); if (fileSystem().exists(path)) fileSystem().delete(path); true }.getOrDefault(false)
}
actual suspend fun createAvatarJpeg(uri: String, zoom: Float, panX: Float, panY: Float): ByteArray? = null
