package com.upchiapas.kt_template.data.remote.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class RegisterDeviceRequest(
    val fcmToken: String,
)

@Serializable
data class RegisterDeviceResponse(
    val success: Boolean,
    val message: String? = null,
)

@Serializable
data class UnregisterDeviceResponse(
    val success: Boolean,
    val message: String? = null,
)

interface DeviceApiService {
    @POST("api/v1/devices")
    suspend fun registerDevice(@Body request: RegisterDeviceRequest): RegisterDeviceResponse

    @DELETE("api/v1/devices/{token}")
    suspend fun unregisterDevice(@Path("token") token: String): UnregisterDeviceResponse
}
