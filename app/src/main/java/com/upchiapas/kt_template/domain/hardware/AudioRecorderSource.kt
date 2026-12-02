package com.upchiapas.kt_template.domain.hardware

import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.StateFlow
import java.io.File

interface AudioRecorderSource {
    val isRecording: StateFlow<Boolean>
    val elapsedSeconds: StateFlow<Int>
    suspend fun startRecording(): Resource<Unit>
    suspend fun stopRecording(): Resource<File>
    fun release()
}
