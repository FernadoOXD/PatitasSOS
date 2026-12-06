package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File

class FakeCameraCaptureSource : CameraCaptureSource {

    var photoToReturn: File? = null
    var shouldFail = false

    override suspend fun captureCompressedPhoto(): Resource<File> {
        if (shouldFail) {
            return Resource.Error("Error al capturar la fotografía")
        }
        val file = photoToReturn ?: File.createTempFile("fake_photo_", ".jpg")
        return Resource.Success(file)
    }
}
