package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.model.AlertStatus
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Sighting
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File

class FakeLostAlertRepository : LostAlertRepository {

    val alerts = mutableListOf<LostAlert>()
    val sightings = mutableListOf<Sighting>()
    var shouldFail = false

    override suspend fun getActiveLostAlerts(): Resource<List<LostAlert>> {
        if (shouldFail) return Resource.Error("Error al cargar alertas")
        return Resource.Success(alerts.filter { it.status == AlertStatus.ACTIVA })
    }

    override suspend fun createLostAlert(
        petId: String,
        latitude: Double,
        longitude: Double,
        lastSeenReference: String,
    ): Resource<LostAlert> {
        if (shouldFail) return Resource.Error("Error al crear alerta")
        val alert = LostAlert(
            id = "alert_${System.currentTimeMillis()}",
            petId = petId,
            petName = "Mascota Test",
            petPhotoUrl = "https://test.com/photo.jpg",
            petSpecies = "PERRO",
            reporterId = "user_123",
            latitude = latitude,
            longitude = longitude,
            lastSeenReference = lastSeenReference,
            status = AlertStatus.ACTIVA,
            sightingsCount = 0,
            createdAt = "2026-12-02",
        )
        alerts.add(alert)
        return Resource.Success(alert)
    }

    override suspend fun getAlertDetail(alertId: String): Resource<LostAlert> {
        if (shouldFail) return Resource.Error("Error al cargar detalle")
        val alert = alerts.find { it.id == alertId }
            ?: return Resource.Error("Alerta no encontrada")
        return Resource.Success(alert)
    }

    override suspend fun getAlertSightings(alertId: String): Resource<List<Sighting>> {
        if (shouldFail) return Resource.Error("Error al cargar avistamientos")
        return Resource.Success(sightings.filter { it.alertId == alertId })
    }

    override suspend fun reportSighting(
        alertId: String,
        latitude: Double,
        longitude: Double,
        photoFile: File,
        notes: String,
    ): Resource<Sighting> {
        if (shouldFail) return Resource.Error("Error al reportar avistamiento")
        val sighting = Sighting(
            id = "sighting_${System.currentTimeMillis()}",
            alertId = alertId,
            observerId = "user_456",
            observerName = "Observador Test",
            latitude = latitude,
            longitude = longitude,
            photoUrl = photoFile.path,
            notes = notes,
            createdAt = "2026-12-02",
        )
        sightings.add(sighting)
        return Resource.Success(sighting)
    }

    override suspend fun resolveLostAlert(alertId: String): Resource<LostAlert> {
        if (shouldFail) return Resource.Error("Error al resolver alerta")
        val index = alerts.indexOfFirst { it.id == alertId }
        if (index == -1) return Resource.Error("Alerta no encontrada")
        val updated = alerts[index].copy(status = AlertStatus.RESUELTA)
        alerts[index] = updated
        return Resource.Success(updated)
    }
}
