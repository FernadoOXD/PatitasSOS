package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MedicalRecordDto(
    val id: String,
    val petId: String,
    val vetId: String,
    val recordType: String,
    val title: String,
    val diagnosis: String,
    val voiceNoteUrl: String? = null,
    val voiceDurationSec: Int? = null,
    val nextDoseDate: String? = null,
    val createdAt: String,
)
