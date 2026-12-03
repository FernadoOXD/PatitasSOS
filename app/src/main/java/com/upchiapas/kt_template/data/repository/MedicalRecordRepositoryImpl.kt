package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.local.room.dao.MedicalRecordDao
import com.upchiapas.kt_template.data.mapper.toDomain
import com.upchiapas.kt_template.data.mapper.toEntity
import com.upchiapas.kt_template.data.remote.api.MedicalApiService
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.repository.MedicalRecordRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class MedicalRecordRepositoryImpl @Inject constructor(
    private val medicalApiService: MedicalApiService,
    private val medicalRecordDao: MedicalRecordDao,
    private val json: Json,
) : MedicalRecordRepository {

    override fun getPetMedicalRecords(petId: String): Flow<Resource<List<MedicalRecord>>> = flow {
        emit(Resource.Loading)

        val remoteResult = safeApiCall(json = json, apiCall = {
            medicalApiService.getPetMedicalRecords(petId)
        }) { dtoList ->
            dtoList
        }

        when (remoteResult) {
            is Resource.Success -> {
                val dtoList = remoteResult.data
                val entities = dtoList.map { it.toEntity() }
                medicalRecordDao.deleteByPetId(petId)
                medicalRecordDao.insertAll(entities)
                val domainList = dtoList.map { it.toDomain() }
                emit(Resource.Success(domainList, isOfflineCache = false))
            }
            is Resource.Error -> {
                val cachedEntities = medicalRecordDao.observeByPetId(petId).firstOrNull()
                if (!cachedEntities.isNullOrEmpty()) {
                    val domainList = cachedEntities.map { it.toDomain() }
                    emit(Resource.Success(domainList, isOfflineCache = true))
                } else {
                    emit(Resource.Error(remoteResult.message))
                }
            }
            is Resource.Loading -> {
                emit(Resource.Loading)
            }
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
        val voicePart = voiceNoteFile?.let { file ->
            val requestFile = file.asRequestBody("audio/m4a".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("voiceNote", file.name, requestFile)
        }

        val petIdPart = petId.toRequestBody("text/plain".toMediaTypeOrNull())
        val recordTypePart = recordType.name.toRequestBody("text/plain".toMediaTypeOrNull())
        val titlePart = title.toRequestBody("text/plain".toMediaTypeOrNull())
        val diagnosisPart = diagnosis.toRequestBody("text/plain".toMediaTypeOrNull())
        val nextDosePart = nextDoseDate?.toRequestBody("text/plain".toMediaTypeOrNull())
        val voiceDurationPart = voiceDurationSec?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())

        return safeApiCall(json = json, apiCall = {
            medicalApiService.createMedicalRecord(
                voiceNote = voicePart,
                petId = petIdPart,
                recordType = recordTypePart,
                title = titlePart,
                diagnosis = diagnosisPart,
                nextDoseDate = nextDosePart,
                voiceDurationSec = voiceDurationPart,
            )
        }) { dto ->
            dto.toDomain()
        }
    }
}
