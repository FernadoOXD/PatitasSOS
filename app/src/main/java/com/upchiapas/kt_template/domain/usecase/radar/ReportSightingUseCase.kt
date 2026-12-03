package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.model.Sighting
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File
import javax.inject.Inject

class ReportSightingUseCase @Inject constructor(
    private val lostAlertRepository: LostAlertRepository,
) {
    suspend operator fun invoke(
        alertId: String,
        latitude: Double,
        longitude: Double,
        photoFile: File?,
        notes: String,
    ): Resource<Sighting> {
        val trimmedNotes = notes.trim()

        if (alertId.trim().isEmpty()) {
            return Resource.Error("Identificador de alerta no válido")
        }
        if (trimmedNotes.isEmpty()) {
            return Resource.Error("Las observaciones del avistamiento son obligatorias")
        }
        if ((photoFile == null) || !photoFile.exists()) {
            return Resource.Error("Es obligatorio tomar o seleccionar una foto de evidencia del avistamiento")
        }
        if ((latitude !in -90.0..90.0) || (longitude !in -180.0..180.0)) {
            return Resource.Error("Las coordenadas GPS no son válidas")
        }

        return lostAlertRepository.reportSighting(
            alertId = alertId,
            latitude = latitude,
            longitude = longitude,
            photoFile = photoFile,
            notes = trimmedNotes,
        )
    }
}
