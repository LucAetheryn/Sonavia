package com.maxrave.simpmusic.expect.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform.getKoin
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val MAX_SIDE = 1280

private suspend fun <T> Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
    }

actual suspend fun cutOutSubject(bytes: ByteArray): Result<ByteArray> =
    withContext(Dispatchers.Default) {
        runCatching {
            val context = getKoin().get<Context>()
            val source = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Foto tidak bisa dibaca")
            val scale = MAX_SIDE.toFloat() / maxOf(source.width, source.height)
            val bitmap =
                if (scale < 1f) {
                    Bitmap.createScaledBitmap(source, (source.width * scale).toInt(), (source.height * scale).toInt(), true)
                } else {
                    source
                }
            val segmenter: SubjectSegmenter =
                SubjectSegmentation.getClient(SubjectSegmenterOptions.Builder().enableForegroundBitmap().build())
            try {
                // Ask Google Play services to fetch the model now and wait for it, instead of letting
                // the first request fail while the download is still running.
                val installer = ModuleInstall.getClient(context)
                if (!installer.areModulesAvailable(segmenter).await().areModulesAvailable()) {
                    installer.installModules(ModuleInstallRequest.newBuilder().addApi(segmenter).build()).await()
                }
                val cut = segmenter.process(InputImage.fromBitmap(bitmap, 0)).await().foregroundBitmap
                    ?: error("Tidak ada orang atau objek utama yang terdeteksi")
                ByteArrayOutputStream().use { s ->
                    cut.compress(Bitmap.CompressFormat.PNG, 100, s)
                    s.toByteArray()
                }
            } finally {
                segmenter.close()
            }
        }
    }
