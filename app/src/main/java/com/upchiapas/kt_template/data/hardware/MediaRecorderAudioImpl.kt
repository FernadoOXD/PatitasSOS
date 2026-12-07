package com.upchiapas.kt_template.data.hardware

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import com.upchiapas.kt_template.domain.hardware.AudioRecorderSource
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRecorderAudioImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AudioRecorderSource {

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    override val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    override suspend fun startRecording(): Resource<Unit> {
        if (_isRecording.value) {
            return Resource.Error("Ya se está realizando una grabación")
        }
        return try {
            val file = File.createTempFile("voice_note_", ".m4a", context.cacheDir)
            outputFile = file

            val mediaRecorder = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(context)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
            }.getOrElse { error ->
                releaseRecorder()
                return Resource.Error(
                    error.localizedMessage ?: "No se pudo inicializar el micrófono del dispositivo",
                    error,
                )
            }

            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }

            recorder = mediaRecorder
            _isRecording.value = true
            _elapsedSeconds.value = 0

            startTimer()
            Resource.Success(Unit)
        } catch (e: IllegalStateException) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Estado inválido al iniciar la grabación", e)
        } catch (e: RuntimeException) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Error de hardware al iniciar la grabación", e)
        } catch (e: Exception) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Error al iniciar la grabación de audio", e)
        }
    }

    override suspend fun stopRecording(): Resource<File> {
        if (!_isRecording.value) {
            return Resource.Error("No hay una grabación activa en curso")
        }
        timerJob?.cancel()
        timerJob = null

        return try {
            val currentRecorder = recorder
            recorder = null
            _isRecording.value = false

            runCatching { currentRecorder?.stop() }
                .onFailure { error ->
                    runCatching { currentRecorder?.release() }
                    _elapsedSeconds.value = 0
                    return Resource.Error(
                        error.localizedMessage ?: "Error al detener la grabación de audio",
                        error,
                    )
                }
            runCatching { currentRecorder?.release() }

            val file = outputFile
            if ((file != null) && file.exists() && file.length() > 0) {
                Resource.Success(file)
            } else {
                Resource.Error("El archivo de audio no se generó correctamente")
            }
        } catch (e: IllegalStateException) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Estado inválido al detener la grabación", e)
        } catch (e: RuntimeException) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Error de hardware al detener la grabación", e)
        } catch (e: Exception) {
            releaseRecorder()
            Resource.Error(e.localizedMessage ?: "Error al detener la grabación", e)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (_isRecording.value && _elapsedSeconds.value < 30) {
                delay(1000)
                if (_isRecording.value) {
                    val nextSec = _elapsedSeconds.value + 1
                    _elapsedSeconds.value = nextSec
                    if (nextSec >= 30) {
                        stopRecording()
                        break
                    }
                }
            }
        }
    }

    private fun releaseRecorder() {
        timerJob?.cancel()
        timerJob = null
        try {
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
        _isRecording.value = false
        _elapsedSeconds.value = 0
    }

    override fun release() {
        releaseRecorder()
    }
}
