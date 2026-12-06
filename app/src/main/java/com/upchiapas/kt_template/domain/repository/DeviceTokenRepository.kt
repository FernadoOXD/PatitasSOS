package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.util.Resource

interface DeviceTokenRepository {
    suspend fun syncCurrentDeviceToken(): Resource<Unit>
    suspend fun unregisterCurrentDeviceToken(): Resource<Unit>
}
