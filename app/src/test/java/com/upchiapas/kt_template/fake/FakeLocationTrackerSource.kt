package com.upchiapas.kt_template.fake

import com.upchiapas.kt_template.domain.hardware.LocationTrackerSource
import com.upchiapas.kt_template.domain.model.GeoPoint
import com.upchiapas.kt_template.domain.util.Resource

class FakeLocationTrackerSource : LocationTrackerSource {

    var locationToReturn: GeoPoint = GeoPoint(latitude = 16.75, longitude = -93.11)
    var shouldFail = false

    override suspend fun getCurrentLocation(): Resource<GeoPoint> {
        if (shouldFail) {
            return Resource.Error("No se pudo obtener la ubicación GPS")
        }
        return Resource.Success(locationToReturn)
    }

    override fun cancelLocationUpdates() {}
}
