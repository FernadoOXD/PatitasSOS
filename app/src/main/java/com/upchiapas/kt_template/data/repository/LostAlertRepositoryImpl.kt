package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.mapper.toDomain
import com.upchiapas.kt_template.data.remote.api.RadarApiService
import com.upchiapas.kt_template.data.remote.dto.CreateLostAlertRequestDto
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Sighting
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class LostAlertRepositoryImpl @Inject constructor(
    private val radarApiService: RadarApiService,
    private val json: Json,
) : LostAlertRepository {

    override suspend fun getActiveLostAlerts(): Resource<List<LostAlert>> {
        return safeApiCall(json = json, apiCall = {
            radarApiService.getLostAlerts(status = "ACTIVA")
        }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun createLostAlert(
        petId: String,
        latitude: Double,
        longitude: Double,
        lastSeenReference: String,
    ): Resource<LostAlert> {
        val request = CreateLostAlertRequestDto(
            petId = petId,
            latitude = latitude,
            longitude = longitude,
            lastSeenReference = lastSeenReference,
        )
        return safeApiCall(json = json, apiCall = {
            radarApiService.createLostAlert(request)
        }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun getAlertDetail(alertId: String): Resource<LostAlert> {
        return safeApiCall(json = json, apiCall = {
            radarApiService.getAlertDetail(alertId)
        }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun getAlertSightings(alertId: String): Resource<List<Sighting>> {
        return safeApiCall(json = json, apiCall = {
            radarApiService.getSightings(alertId)
        }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun reportSighting(
        alertId: String,
        latitude: Double,
        longitude: Double,
        photoFile: File,
        notes: String,
    ): Resource<Sighting> {
        val requestFile = photoFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val photoPart = MultipartBody.Part.createFormData("photo", photoFile.name, requestFile)

        val latPart = latitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val lngPart = longitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val notesPart = notes.toRequestBody("text/plain".toMediaTypeOrNull())

        return safeApiCall(json = json, apiCall = {
            radarApiService.createSighting(
                alertId = alertId,
                photo = photoPart,
                latitude = latPart,
                longitude = lngPart,
                notes = notesPart,
            )
        }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun resolveLostAlert(alertId: String): Resource<LostAlert> {
        return safeApiCall(json = json, apiCall = {
            radarApiService.resolveAlert(alertId)
        }) { dto ->
            dto.toDomain()
        }
    }
}
