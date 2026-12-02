package com.upchiapas.kt_template.domain.usecase.medical

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.repository.MedicalRecordRepository
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File
import javax.inject.Inject

class CreateMedicalRecordUseCase @Inject constructor(
    private val medicalRecordRepository: MedicalRecordRepository,
) {
    suspend operator fun invoke(
        petId: String,
        recordType: MedicalRecordType,
        title: String,
        diagnosis: String,
        nextDoseDate: String?,
        voiceNoteFile: File?,
        voiceDurationSec: Int?,
    ): Resource<MedicalRecord> {
        val trimmedTitle = title.trim()
        val trimmedDiagnosis = diagnosis.trim()

        if (trimmedTitle.isEmpty()) {
            return Resource.Error("El título de la nota médica es obligatorio")
        }
        if (trimmedDiagnosis.isEmpty()) {
            return Resource.Error("El diagnóstico es obligatorio")
        }
        if (voiceNoteFile != null && (voiceDurationSec ?: 0) > 30) {
            return Resource.Error("La nota de voz clínica no puede exceder de 30 segundos")
        }

        return medicalRecordRepository.createMedicalRecord(
            petId = petId,
            recordType = recordType,
            title = trimmedTitle,
            diagnosis = trimmedDiagnosis,
            nextDoseDate = nextDoseDate?.trim()?.ifEmpty { null },
            voiceNoteFile = voiceNoteFile,
            voiceDurationSec = voiceDurationSec,
        )
    }
}
