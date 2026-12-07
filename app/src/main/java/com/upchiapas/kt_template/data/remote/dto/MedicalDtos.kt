package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MedicalVetDto(
    val id: String = "",
    val fullName: String = "",
)

@Serializable
data class MedicalRecordDto(
    val id: String,
    val petId: String,
    val vetId: String,
    val vetName: String? = null,
    val vet: MedicalVetDto? = null,
    val recordType: String,
    val title: String,
    val diagnosis: String,
    val voiceNoteUrl: String? = null,
    val voiceDurationSec: Int? = null,
    val nextDoseDate: String? = null,
    val createdAt: String,
)
