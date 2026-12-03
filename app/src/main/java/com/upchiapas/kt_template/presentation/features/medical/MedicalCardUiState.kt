package com.upchiapas.kt_template.presentation.features.medical

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.UserRole
import java.io.File

data class MedicalCardUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val records: List<MedicalRecord> = emptyList(),
    val isOfflineCache: Boolean = false,
    val currentUserRole: UserRole? = null,
    val isCreating: Boolean = false,
    val isCreateSuccess: Boolean = false,
    val createError: String? = null,
    val isRecording: Boolean = false,
    val recordingElapsedSeconds: Int = 0,
    val recordedVoiceFile: File? = null,
)
