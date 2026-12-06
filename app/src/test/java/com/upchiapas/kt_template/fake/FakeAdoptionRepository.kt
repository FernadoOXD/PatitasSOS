package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import com.upchiapas.kt_template.domain.util.Resource

data class RequestAdoptionCall(
    val petId: String,
    val housingType: String,
    val motivation: String,
)

data class EvaluateAdoptionCall(
    val adoptionId: String,
    val status: AdoptionStatus,
    val reviewerNotes: String?,
)

class FakeAdoptionRepository : AdoptionRepository {

    val adoptions = mutableListOf<AdoptionRequest>()
    val requestCalls = mutableListOf<RequestAdoptionCall>()
    val evaluateCalls = mutableListOf<EvaluateAdoptionCall>()
    var getAdoptionsCallCount = 0
    var shouldFailRemote = false
    private var nextId = 1

    override suspend fun requestAdoption(
        petId: String,
        housingType: String,
        motivation: String,
    ): Resource<AdoptionRequest> {
        requestCalls.add(
            RequestAdoptionCall(
                petId = petId,
                housingType = housingType,
                motivation = motivation,
            ),
        )
        if (shouldFailRemote) {
            return Resource.Error("Fallo al solicitar adopción")
        }
        val created = AdoptionRequest(
            id = "adoption_${nextId++}",
            petId = petId,
            applicantId = "applicant_1",
            housingType = housingType,
            motivation = motivation,
            status = AdoptionStatus.PENDIENTE,
            reviewerNotes = null,
            createdAt = "2026-12-06",
        )
        adoptions.add(created)
        return Resource.Success(created)
    }

    override suspend fun getAdoptions(): Resource<List<AdoptionRequest>> {
        getAdoptionsCallCount++
        if (shouldFailRemote) {
            return Resource.Error("Fallo al obtener adopciones")
        }
        return Resource.Success(adoptions.toList())
    }

    override suspend fun evaluateAdoption(
        adoptionId: String,
        status: AdoptionStatus,
        reviewerNotes: String?,
    ): Resource<AdoptionRequest> {
        evaluateCalls.add(
            EvaluateAdoptionCall(
                adoptionId = adoptionId,
                status = status,
                reviewerNotes = reviewerNotes,
            ),
        )
        if (shouldFailRemote) {
            return Resource.Error("Fallo al evaluar adopción")
        }
        val index = adoptions.indexOfFirst { it.id == adoptionId }
        if (index < 0) {
            return Resource.Error("Solicitud no encontrada")
        }
        val updated = adoptions[index].copy(
            status = status,
            reviewerNotes = reviewerNotes,
        )
        adoptions[index] = updated
        return Resource.Success(updated)
    }
}
