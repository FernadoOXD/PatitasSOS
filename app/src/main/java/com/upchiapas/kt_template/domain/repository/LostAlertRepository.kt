package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.util.Resource

interface LostAlertRepository {
    suspend fun getActiveLostAlerts(): Resource<List<LostAlert>>
    suspend fun createLostAlert(
        petId: String,
        latitude: Double,
        longitude: Double,
        lastSeenReference: String,
    ): Resource<LostAlert>
}
