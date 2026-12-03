package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.mapper.toDomain
import com.upchiapas.kt_template.data.remote.api.RadarApiService
import com.upchiapas.kt_template.data.remote.dto.CreateLostAlertRequestDto
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.serialization.json.Json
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
}
