package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Sighting
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File

interface LostAlertRepository {
    suspend fun getActiveLostAlerts(): Resource<List<LostAlert>>
    suspend fun createLostAlert(
        petId: String,
        latitude: Double,
        longitude: Double,
        lastSeenReference: String,
    ): Resource<LostAlert>

    suspend fun getAlertDetail(alertId: String): Resource<LostAlert>
    suspend fun getAlertSightings(alertId: String): Resource<List<Sighting>>
    suspend fun reportSighting(
        alertId: String,
        latitude: Double,
        longitude: Double,
        photoFile: File,
        notes: String,
    ): Resource<Sighting>
    suspend fun resolveLostAlert(alertId: String): Resource<LostAlert>
}
