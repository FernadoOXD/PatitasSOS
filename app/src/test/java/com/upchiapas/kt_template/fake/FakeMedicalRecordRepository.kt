package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.repository.MedicalRecordRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

class FakeMedicalRecordRepository : MedicalRecordRepository {

    val recordsList = mutableListOf<MedicalRecord>()
    var shouldFailRemote = false

    override fun getPetMedicalRecords(petId: String): Flow<Resource<List<MedicalRecord>>> = flow {
        emit(Resource.Loading)
        if (shouldFailRemote) {
            val cached = recordsList.filter { it.petId == petId }
            if (cached.isNotEmpty()) {
                emit(Resource.Success(cached, isOfflineCache = true))
            } else {
                emit(Resource.Error("Fallo de conexión a la red"))
            }
        } else {
            val matching = recordsList.filter { it.petId == petId }
            emit(Resource.Success(matching, isOfflineCache = false))
        }
    }

    override suspend fun createMedicalRecord(
        petId: String,
        recordType: MedicalRecordType,
        title: String,
        diagnosis: String,
        nextDoseDate: String?,
        voiceNoteFile: File?,
        voiceDurationSec: Int?,
    ): Resource<MedicalRecord> {
        if (shouldFailRemote) {
            return Resource.Error("Fallo al crear nota médica en servidor")
        }
        val record = MedicalRecord(
            id = "record_${System.currentTimeMillis()}",
            petId = petId,
            vetId = "vet_123",
            recordType = recordType,
            title = title,
            diagnosis = diagnosis,
            voiceNoteUrl = voiceNoteFile?.path,
            voiceDurationSec = voiceDurationSec,
            nextDoseDate = nextDoseDate,
            createdAt = "2026-12-02",
        )
        recordsList.add(record)
        return Resource.Success(record)
    }
}
