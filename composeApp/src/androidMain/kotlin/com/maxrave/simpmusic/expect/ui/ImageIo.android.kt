package com.maxrave.simpmusic.expect.ui
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.data.account.selectAvatarJpegQuality
import com.maxrave.simpmusic.data.account.selectCoverJpegQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform.getKoin
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.min
private const val TAG = "ImageIo"
private const val COVER_DIR = "playlist_covers"
private fun avatarFile(uid: String): File {
    val safe = uid.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(128)
    require(safe.isNotBlank())
    val context = getKoin().get<Context>()
    return File(File(context.filesDir, "profile_avatars").apply { mkdirs() }, "profile_avatar_$safe.jpg")
}
actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
        .onFailure { Logger.w(TAG, "Could not decode image: ${it.message}") }.getOrNull()
actual suspend fun persistPickedImage(bytes: ByteArray, fileName: String): String? = withContext(Dispatchers.IO) {
    runCatching {
        val context = getKoin().get<Context>()
        val dir = File(context.filesDir, COVER_DIR).apply { mkdirs() }
        File(dir, fileName).apply { writeBytes(bytes) }.toURI().toString()
    }.getOrNull()
}
actual fun profileAvatarUri(uid: String): String? =
    runCatching { avatarFile(uid).takeIf { it.isFile && it.length() > 0 }?.toURI()?.toString() }.getOrNull()
actual suspend fun persistProfileAvatar(uid: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
    runCatching { require(bytes.isNotEmpty() && bytes.size <= 40000); avatarFile(uid).apply { writeBytes(bytes) }.toURI().toString() }.getOrNull()
}
actual suspend fun deleteProfileAvatar(uid: String): Boolean = withContext(Dispatchers.IO) {
    runCatching { avatarFile(uid).let { !it.exists() || it.delete() } }.getOrDefault(false)
}
private fun profileCoverFile(uid: String): File {
    val safe = uid.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(128)
    require(safe.isNotBlank())
    val context = getKoin().get<Context>()
    return File(File(context.filesDir, "profile_covers/$safe").apply { mkdirs() }, "profile_cover.jpg")
}
actual fun profileCoverUri(uid: String): String? = runCatching { profileCoverFile(uid).takeIf { it.isFile && it.length() > 0 }?.toURI()?.toString() }.getOrNull()
actual suspend fun persistProfileCover(uid: String, bytes: ByteArray): String? = withContext(Dispatchers.IO) {
    runCatching { require(bytes.isNotEmpty() && bytes.size <= 200000); profileCoverFile(uid).apply { writeBytes(bytes) }.toURI().toString() }.getOrNull()
}
actual suspend fun deleteProfileCover(uid: String): Boolean = withContext(Dispatchers.IO) {
    runCatching { profileCoverFile(uid).let { !it.exists() || it.delete() } }.getOrDefault(false)
}
actual suspend fun createCoverJpeg(uri: String, zoom: Float, panX: Float, panY: Float): ByteArray? = withContext(Dispatchers.IO) {
    runCatching {
        val context = getKoin().get<Context>()
        val source = context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it) } ?: error("Foto tidak dapat dibaca.")
        val ratio = source.width.toFloat() / source.height.toFloat()
        val baseWidth = if (ratio > 3f) (source.height * 3f).toInt() else source.width
        val baseHeight = if (ratio > 3f) source.height else (source.width / 3f).toInt()
        val cropWidth = (baseWidth / zoom.coerceIn(1f, 4f)).toInt().coerceAtLeast(1)
        val cropHeight = (baseHeight / zoom.coerceIn(1f, 4f)).toInt().coerceAtLeast(1)
        val maxX = (source.width - cropWidth).coerceAtLeast(0)
        val maxY = (source.height - cropHeight).coerceAtLeast(0)
        val left = ((maxX / 2f) + panX.coerceIn(-1f, 1f) * maxX / 2f).toInt().coerceIn(0, maxX)
        val top = ((maxY / 2f) + panY.coerceIn(-1f, 1f) * maxY / 2f).toInt().coerceIn(0, maxY)
        val output = Bitmap.createScaledBitmap(Bitmap.createBitmap(source, left, top, cropWidth, cropHeight), 1080, 360, true)
        val quality = selectCoverJpegQuality(sizeAtQuality = { q -> ByteArrayOutputStream().use { output.compress(Bitmap.CompressFormat.JPEG, q, it); it.size() } })
            ?: error("Foto terlalu besar. Pilih foto lain.")
        ByteArrayOutputStream().use { outputStream -> output.compress(Bitmap.CompressFormat.JPEG, quality, outputStream); outputStream.toByteArray() }
            .also { require(it.size <= 200000) { "Foto terlalu besar. Pilih foto lain." } }
    }.onFailure { Logger.w(TAG, "Cover processing failed: ${it.message}") }.getOrNull()
}
actual suspend fun createAvatarJpeg(uri: String, zoom: Float, panX: Float, panY: Float): ByteArray? = withContext(Dispatchers.IO) {
    runCatching {
        val context = getKoin().get<Context>()
        val source = context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it) } ?: error("Foto tidak dapat dibaca.")
        val side = (min(source.width, source.height) / zoom.coerceIn(1f, 4f)).toInt().coerceAtLeast(1)
        val maxX = (source.width - side).coerceAtLeast(0)
        val maxY = (source.height - side).coerceAtLeast(0)
        val left = ((maxX / 2f) + panX.coerceIn(-1f, 1f) * maxX / 2f).toInt().coerceIn(0, maxX)
        val top = ((maxY / 2f) + panY.coerceIn(-1f, 1f) * maxY / 2f).toInt().coerceIn(0, maxY)
        val cropped = Bitmap.createBitmap(source, left, top, side, side)
        val output = Bitmap.createScaledBitmap(cropped, 256, 256, true)
        val quality = selectAvatarJpegQuality(sizeAtQuality = { q ->
            ByteArrayOutputStream().use { stream -> output.compress(Bitmap.CompressFormat.JPEG, q, stream); stream.size() }
        }) ?: error("Foto terlalu besar. Pilih foto lain.")
        ByteArrayOutputStream().use { stream -> output.compress(Bitmap.CompressFormat.JPEG, quality, stream); stream.toByteArray() }
            .also { require(it.size <= 40000) { "Foto terlalu besar. Pilih foto lain." } }
    }.onFailure { Logger.w(TAG, "Avatar processing failed: ${it.message}") }.getOrNull()
}
