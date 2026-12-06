package com.upchiapas.kt_template.domain.usecase.auth

import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.repository.DeviceTokenRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val deviceTokenRepository: DeviceTokenRepository,
) {
    suspend operator fun invoke(): Resource<Unit> {
        withContext(Dispatchers.IO) {
            try {
                deviceTokenRepository.unregisterCurrentDeviceToken()
            } catch (e: Exception) {
                // No bloquear el logout si falla la desvinculación del dispositivo
            }
        }
        return authRepository.logout()
    }
}
