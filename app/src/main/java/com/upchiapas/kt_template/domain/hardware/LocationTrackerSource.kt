package com.upchiapas.kt_template.domain.hardware

import com.upchiapas.kt_template.domain.model.GeoPoint
import com.upchiapas.kt_template.domain.util.Resource

interface LocationTrackerSource {
    suspend fun getCurrentLocation(): Resource<GeoPoint>
    fun cancelLocationUpdates()
}
