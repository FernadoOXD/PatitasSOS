package com.upchiapas.kt_template.data.mapper

import com.upchiapas.kt_template.data.remote.dto.MedicalRecordDto
import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType

fun MedicalRecordDto.toDomain(): MedicalRecord {
    val domainType = runCatching { MedicalRecordType.valueOf(recordType.uppercase()) }
        .getOrDefault(MedicalRecordType.CONSULTA)

    return MedicalRecord(
        id = id,
        petId = petId,
        vetId = vetId,
        recordType = domainType,
        title = title,
        diagnosis = diagnosis,
        voiceNoteUrl = voiceNoteUrl,
        voiceDurationSec = voiceDurationSec,
        nextDoseDate = nextDoseDate,
        createdAt = createdAt,
    )
}
