package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class CreateLostAlertUseCase @Inject constructor(
    private val lostAlertRepository: LostAlertRepository,
) {
    suspend operator fun invoke(
        petId: String,
        latitude: Double,
        longitude: Double,
        lastSeenReference: String,
    ): Resource<LostAlert> {
        val trimmedReference = lastSeenReference.trim()

        if (petId.trim().isEmpty()) {
            return Resource.Error("Debes seleccionar una mascota válida")
        }
        if (trimmedReference.isEmpty()) {
            return Resource.Error("Debes ingresar una referencia del último lugar visto")
        }
        if ((latitude !in -90.0..90.0) || (longitude !in -180.0..180.0)) {
            return Resource.Error("Las coordenadas GPS no son válidas")
        }

        return lostAlertRepository.createLostAlert(
            petId = petId,
            latitude = latitude,
            longitude = longitude,
            lastSeenReference = trimmedReference,
        )
    }
}
