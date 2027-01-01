package com.maxrave.simpmusic.expect.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume

private const val MAX_SIDE = 1280

actual suspend fun cutOutSubject(bytes: ByteArray): ByteArray? =
    withContext(Dispatchers.Default) {
        runCatching {
            val source = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
            val scale = MAX_SIDE.toFloat() / maxOf(source.width, source.height)
            val bitmap =
                if (scale < 1f) {
                    Bitmap.createScaledBitmap(source, (source.width * scale).toInt(), (source.height * scale).toInt(), true)
                } else {
                    source
                }
            val segmenter =
                SubjectSegmentation.getClient(SubjectSegmenterOptions.Builder().enableForegroundBitmap().build())
            val cut =
                suspendCancellableCoroutine<Bitmap?> { cont ->
                    segmenter
                        .process(InputImage.fromBitmap(bitmap, 0))
                        .addOnSuccessListener { cont.resume(it.foregroundBitmap) }
                        .addOnFailureListener { cont.resume(null) }
                }
            segmenter.close()
            cut?.let { out -> ByteArrayOutputStream().use { s -> out.compress(Bitmap.CompressFormat.PNG, 100, s); s.toByteArray() } }
        }.getOrNull()
    }
