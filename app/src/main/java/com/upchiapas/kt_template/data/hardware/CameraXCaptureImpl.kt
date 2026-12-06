package com.upchiapas.kt_template.data.hardware

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CameraXCaptureImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : CameraCaptureSource {

    private val _isPreviewVisible = MutableStateFlow(false)
    val isPreviewVisible: StateFlow<Boolean> = _isPreviewVisible

    private var captureDeferred: CompletableDeferred<Resource<File>>? = null
    var onRawPhotoCaptured: ((File) -> Unit)? = null

    override suspend fun captureCompressedPhoto(): Resource<File> {
        captureDeferred = CompletableDeferred()
        _isPreviewVisible.value = true

        return try {
            captureDeferred?.await() ?: Resource.Error("Camera capture not initialized")
        } catch (e: Exception) {
            _isPreviewVisible.value = false
            Resource.Error(e.localizedMessage ?: "Error al capturar la foto", e)
        } finally {
            captureDeferred = null
        }
    }

    fun handleRawPhotoCapture(rawFile: File) {
        val deferred = captureDeferred
        if (deferred != null) {
            try {
                val compressedFile = processAndCompressPhoto(rawFile)
                deferred.complete(Resource.Success(compressedFile))
            } catch (e: Exception) {
                deferred.complete(Resource.Error(e.localizedMessage ?: "Error al procesar la foto", e))
            } finally {
                _isPreviewVisible.value = false
            }
        }
    }

    fun dismissCamera() {
        captureDeferred?.complete(Resource.Error("Captura cancelada por el usuario"))
        _isPreviewVisible.value = false
    }

    private fun processAndCompressPhoto(rawFile: File): File {
        val bitmap = BitmapFactory.decodeFile(rawFile.absolutePath)
            ?: throw IllegalArgumentException("No se pudo decodificar la imagen")

        val (scaledBitmap, rotationDegrees) = if (bitmap.width > 1080 || bitmap.height > 1080) {
            val maxDimension = 1080
            val ratio = maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
            val newWidth = (bitmap.width * ratio).toInt()
            val newHeight = (bitmap.height * ratio).toInt()
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true) to 0
        } else {
            bitmap to 0
        }

        val outputFile = File.createTempFile("compressed_photo_", ".jpg", context.cacheDir)

        var quality = 80
        var fileSaved = false

        while (quality > 0 && !fileSaved) {
            try {
                FileOutputStream(outputFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                }

                if (outputFile.length() < 400 * 1024) {
                    fileSaved = true
                } else {
                    quality -= 10
                    outputFile.delete()
                }
            } catch (e: Exception) {
                throw e
            }
        }

        if (!fileSaved) {
            FileOutputStream(outputFile).use { out ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 50, out)
            }
        }

        rawFile.delete()
        scaledBitmap.recycle()
        if (scaledBitmap != bitmap) {
            bitmap.recycle()
        }

        return outputFile
    }
}
