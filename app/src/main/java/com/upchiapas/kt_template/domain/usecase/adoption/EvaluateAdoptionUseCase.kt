package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class EvaluateAdoptionUseCase @Inject constructor(
    private val adoptionRepository: AdoptionRepository,
) {
    suspend operator fun invoke(
        adoptionId: String,
        status: AdoptionStatus,
        reviewerNotes: String?,
    ): Resource<AdoptionRequest> {
        return adoptionRepository.evaluateAdoption(adoptionId, status, reviewerNotes)
    }
}
