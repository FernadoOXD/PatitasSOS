package com.upchiapas.kt_template.data.mapper

import com.upchiapas.kt_template.data.local.room.entity.MedicalRecordEntity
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
        vetName = vet?.fullName?.takeIf { it.isNotBlank() }
            ?: vetName?.takeIf { it.isNotBlank() }
            ?: "Veterinario certificado",
        recordType = domainType,
        title = title,
        diagnosis = diagnosis,
        voiceNoteUrl = voiceNoteUrl,
        voiceDurationSec = voiceDurationSec,
        nextDoseDate = nextDoseDate,
        createdAt = createdAt,
    )
}

fun MedicalRecordDto.toEntity(): MedicalRecordEntity {
    return MedicalRecordEntity(
        id = id,
        petId = petId,
        vetId = vetId,
        vetName = vet?.fullName?.takeIf { it.isNotBlank() }
            ?: vetName?.takeIf { it.isNotBlank() }
            ?: "Veterinario certificado",
        recordType = recordType,
        title = title,
        diagnosis = diagnosis,
        voiceNoteUrl = voiceNoteUrl,
        voiceDurationSec = voiceDurationSec,
        nextDoseDate = nextDoseDate,
        createdAt = createdAt,
    )
}

fun MedicalRecordEntity.toDomain(): MedicalRecord {
    val domainType = runCatching { MedicalRecordType.valueOf(recordType.uppercase()) }
        .getOrDefault(MedicalRecordType.CONSULTA)

    return MedicalRecord(
        id = id,
        petId = petId,
        vetId = vetId,
        vetName = vetName?.takeIf { it.isNotBlank() } ?: "Veterinario certificado",
        recordType = domainType,
        title = title,
        diagnosis = diagnosis,
        voiceNoteUrl = voiceNoteUrl,
        voiceDurationSec = voiceDurationSec,
        nextDoseDate = nextDoseDate,
        createdAt = createdAt,
    )
}
