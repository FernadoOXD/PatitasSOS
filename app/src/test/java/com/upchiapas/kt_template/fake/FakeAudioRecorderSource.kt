package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.hardware.AudioRecorderSource
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class FakeAudioRecorderSource : AudioRecorderSource {

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    override val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    var mockFileToReturn: File? = null

    override suspend fun startRecording(): Resource<Unit> {
        _isRecording.value = true
        _elapsedSeconds.value = 5
        return Resource.Success(Unit)
    }

    override suspend fun stopRecording(): Resource<File> {
        _isRecording.value = false
        val file = mockFileToReturn ?: File.createTempFile("fake_audio_", ".m4a")
        return Resource.Success(file)
    }

    override fun release() {
        _isRecording.value = false
        _elapsedSeconds.value = 0
    }
}
