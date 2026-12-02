package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import java.io.File

interface MedicalRecordRepository {
    fun getPetMedicalRecords(petId: String): Flow<Resource<List<MedicalRecord>>>

    suspend fun createMedicalRecord(
        petId: String,
        recordType: MedicalRecordType,
        title: String,
        diagnosis: String,
        nextDoseDate: String?,
        voiceNoteFile: File?,
        voiceDurationSec: Int?,
    ): Resource<MedicalRecord>
}
