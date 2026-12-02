package com.upchiapas.kt_template.domain.hardware

import com.upchiapas.kt_template.domain.util.Resource
import java.io.File

interface CameraCaptureSource {
    suspend fun captureCompressedPhoto(): Resource<File>
}
