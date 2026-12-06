package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.mapper.toDomain
import com.upchiapas.kt_template.data.remote.api.AdoptionApiService
import com.upchiapas.kt_template.data.remote.dto.CreateAdoptionRequestDto
import com.upchiapas.kt_template.data.remote.dto.EvaluateAdoptionRequestDto
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.serialization.json.Json
import javax.inject.Inject

class AdoptionRepositoryImpl @Inject constructor(
    private val adoptionApiService: AdoptionApiService,
    private val json: Json,
) : AdoptionRepository {

    override suspend fun requestAdoption(
        petId: String,
        housingType: String,
        motivation: String,
    ): Resource<AdoptionRequest> {
        val request = CreateAdoptionRequestDto(
            petId = petId,
            housingType = housingType,
            motivation = motivation,
        )
        return safeApiCall(json = json, apiCall = { adoptionApiService.createAdoption(request) }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun getAdoptions(): Resource<List<AdoptionRequest>> {
        return safeApiCall(json = json, apiCall = { adoptionApiService.getAdoptions() }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun evaluateAdoption(
        adoptionId: String,
        status: AdoptionStatus,
        reviewerNotes: String?,
    ): Resource<AdoptionRequest> {
        val request = EvaluateAdoptionRequestDto(
            status = status.name,
            reviewerNotes = reviewerNotes,
        )
        return safeApiCall(json = json, apiCall = { adoptionApiService.evaluateAdoption(adoptionId, request) }) { dto ->
            dto.toDomain()
        }
    }
}
