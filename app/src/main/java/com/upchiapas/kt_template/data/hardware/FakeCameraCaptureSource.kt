package com.upchiapas.kt_template.data.hardware

import android.content.Context
import android.graphics.Bitmap
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeCameraCaptureSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : CameraCaptureSource {

    override suspend fun captureCompressedPhoto(): Resource<File> {
        return try {
            val photoFile = File.createTempFile("fake_pet_photo_", ".jpg", context.cacheDir)
            val bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
            FileOutputStream(photoFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            Resource.Success(photoFile)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error al capturar la foto simulada", e)
        }
    }
}
