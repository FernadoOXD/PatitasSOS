package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class RequestAdoptionUseCase @Inject constructor(
    private val adoptionRepository: AdoptionRepository,
) {
    suspend operator fun invoke(
        petId: String,
        housingType: String,
        motivation: String,
    ): Resource<AdoptionRequest> {
        // Validaciones
        if (housingType.isBlank()) {
            return Resource.Error("El tipo de vivienda es requerido")
        }
        if (motivation.isBlank()) {
            return Resource.Error("La motivación es requerida")
        }
        if (motivation.length < 5) {
            return Resource.Error("La motivación debe tener al menos 5 caracteres")
        }

        return adoptionRepository.requestAdoption(petId, housingType, motivation)
    }
}
