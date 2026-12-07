package com.upchiapas.kt_template.presentation.features.medical

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.hardware.AudioRecorderSource
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.domain.usecase.medical.CreateMedicalRecordUseCase
import com.upchiapas.kt_template.domain.usecase.medical.GetPetMedicalRecordsUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicalCardViewModel @Inject constructor(
    private val getPetMedicalRecordsUseCase: GetPetMedicalRecordsUseCase,
    private val createMedicalRecordUseCase: CreateMedicalRecordUseCase,
    private val audioRecorderSource: AudioRecorderSource,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicalCardUiState())
    val uiState: StateFlow<MedicalCardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = sessionManager.sessionFlow.firstOrNull()?.user
            _uiState.update { it.copy(currentUserRole = user?.role) }
        }

        viewModelScope.launch {
            audioRecorderSource.isRecording.collect { recording ->
                _uiState.update { it.copy(isRecording = recording) }
            }
        }

        viewModelScope.launch {
            audioRecorderSource.elapsedSeconds.collect { sec ->
                _uiState.update { it.copy(recordingElapsedSeconds = sec) }
            }
        }
    }

    fun loadRecords(petId: String) {
        if (petId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Identificador de mascota inválido",
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            getPetMedicalRecordsUseCase(petId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                records = result.data,
                                isOfflineCache = result.isOfflineCache,
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.message,
                            )
                        }
                    }
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun startRecording() {
        viewModelScope.launch {
            _uiState.update { it.copy(createError = null, errorMessage = null) }
            when (val res = audioRecorderSource.startRecording()) {
                is Resource.Success -> {}
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            createError = res.message,
                            errorMessage = res.message,
                        )
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            when (val res = audioRecorderSource.stopRecording()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(recordedVoiceFile = res.data) }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            createError = res.message,
                            errorMessage = res.message,
                        )
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun cancelVoiceNote() {
        audioRecorderSource.release()
        _uiState.update { it.copy(recordedVoiceFile = null) }
    }

    fun createRecord(
        petId: String,
        recordType: MedicalRecordType,
        title: String,
        diagnosis: String,
        nextDoseDate: String?,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, createError = null) }
            val voiceFile = _uiState.value.recordedVoiceFile
            val voiceDurationSec = if (voiceFile != null) _uiState.value.recordingElapsedSeconds else null

            val result = createMedicalRecordUseCase(
                petId = petId,
                recordType = recordType,
                title = title,
                diagnosis = diagnosis,
                nextDoseDate = nextDoseDate,
                voiceNoteFile = voiceFile,
                voiceDurationSec = voiceDurationSec,
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isCreating = false,
                            isCreateSuccess = true,
                            recordedVoiceFile = null,
                        )
                    }
                    loadRecords(petId)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isCreating = false,
                            createError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun resetCreateState() {
        _uiState.update {
            it.copy(
                isCreating = false,
                isCreateSuccess = false,
                createError = null,
                recordedVoiceFile = null,
            )
        }
    }

    override fun onCleared() {
        audioRecorderSource.release()
    }
}
