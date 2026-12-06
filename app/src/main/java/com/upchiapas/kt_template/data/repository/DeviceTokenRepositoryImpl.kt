package com.upchiapas.kt_template.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.upchiapas.kt_template.data.remote.api.DeviceApiService
import com.upchiapas.kt_template.data.remote.api.RegisterDeviceRequest
import com.upchiapas.kt_template.domain.repository.DeviceTokenRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class DeviceTokenRepositoryImpl @Inject constructor(
    private val deviceApiService: DeviceApiService,
) : DeviceTokenRepository {

    override suspend fun syncCurrentDeviceToken(): Resource<Unit> {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            val request = RegisterDeviceRequest(fcmToken = token)
            deviceApiService.registerDevice(request)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error al registrar el dispositivo", e)
        }
    }

    override suspend fun unregisterCurrentDeviceToken(): Resource<Unit> {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            deviceApiService.unregisterDevice(token)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error al desvincular el dispositivo", e)
        }
    }
}
