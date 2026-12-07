package com.upchiapas.kt_template.domain.model

enum class MedicalRecordType {
    VACUNA,
    CONSULTA,
    DESPARASITACION,
}

data class MedicalRecord(
    val id: String,
    val petId: String,
    val vetId: String,
    val vetName: String? = null,
    val recordType: MedicalRecordType,
    val title: String,
    val diagnosis: String,
    val voiceNoteUrl: String?,
    val voiceDurationSec: Int?,
    val nextDoseDate: String?,
    val createdAt: String,
)
