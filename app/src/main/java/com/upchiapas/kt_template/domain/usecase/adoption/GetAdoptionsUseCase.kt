package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class GetAdoptionsUseCase @Inject constructor(
    private val adoptionRepository: AdoptionRepository,
) {
    suspend operator fun invoke(): Resource<List<AdoptionRequest>> {
        return adoptionRepository.getAdoptions()
    }
}
