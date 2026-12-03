package com.upchiapas.kt_template.data.hardware

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.upchiapas.kt_template.domain.hardware.LocationTrackerSource
import com.upchiapas.kt_template.domain.model.GeoPoint
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FusedLocationTrackerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocationTrackerSource {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private var cancellationTokenSource: CancellationTokenSource? = null

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Resource<GeoPoint> {
        cancellationTokenSource?.cancel()
        val cts = CancellationTokenSource()
        cancellationTokenSource = cts

        return try {
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cts.token,
            ).await()

            if (location != null) {
                Resource.Success(GeoPoint(latitude = location.latitude, longitude = location.longitude))
            } else {
                Resource.Error("No se pudo obtener la ubicación GPS actual del dispositivo")
            }
        } catch (e: SecurityException) {
            Resource.Error("Permisos de ubicación insuficientes para consultar el GPS", e)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error al obtener ubicación GPS", e)
        } finally {
            cancellationTokenSource = null
        }
    }

    override fun cancelLocationUpdates() {
        cancellationTokenSource?.cancel()
        cancellationTokenSource = null
    }
}
