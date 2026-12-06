package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.util.Resource

interface AdoptionRepository {
    suspend fun requestAdoption(
        petId: String,
        housingType: String,
        motivation: String,
    ): Resource<AdoptionRequest>

    suspend fun getAdoptions(): Resource<List<AdoptionRequest>>

    suspend fun evaluateAdoption(
        adoptionId: String,
        status: AdoptionStatus,
        reviewerNotes: String?,
    ): Resource<AdoptionRequest>
}
