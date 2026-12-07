package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.remote.api.AuthApiService
import com.upchiapas.kt_template.data.remote.dto.ContactRequestDto
import com.upchiapas.kt_template.data.remote.dto.LoginRequestDto
import com.upchiapas.kt_template.data.remote.dto.RegisterRequestDto
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.ContactResult
import com.upchiapas.kt_template.domain.model.User
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.repository.DeviceTokenRepository
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
    private val deviceTokenRepository: DeviceTokenRepository,
    private val json: Json,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Resource<UserSession> {
        val request = LoginRequestDto(email = email, password = password)
        val result = safeApiCall(json = json, apiCall = { authApiService.login(request) }) { dto ->
            dto.toDomain()
        }
        if (result is Resource.Success) {
            sessionManager.saveSession(result.data)
            withContext(Dispatchers.IO) {
                try {
                    deviceTokenRepository.syncCurrentDeviceToken()
                } catch (e: Exception) {
                    // No bloquear el login si falla el registro del dispositivo
                }
            }
        }
        return result
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole,
    ): Resource<UserSession> {
        val request = RegisterRequestDto(
            fullName = fullName,
            email = email,
            password = password,
            phone = phone,
            role = role.name,
        )
        val result = safeApiCall(json = json, apiCall = { authApiService.register(request) }) { dto ->
            dto.toDomain()
        }
        if (result is Resource.Success) {
            sessionManager.saveSession(result.data)
            withContext(Dispatchers.IO) {
                try {
                    deviceTokenRepository.syncCurrentDeviceToken()
                } catch (e: Exception) {
                    // No bloquear el registro si falla el registro del dispositivo
                }
            }
        }
        return result
    }

    override suspend fun getCurrentUser(): Resource<User> {
        return safeApiCall(json = json, apiCall = { authApiService.getMe() }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun logout(): Resource<Unit> {
        sessionManager.clearSession()
        return Resource.Success(Unit)
    }

    override suspend fun sendContactMessage(
        subject: String,
        message: String,
        contactChannel: String?,
    ): Resource<ContactResult> {
        val channel = if (contactChannel.isNullOrBlank()) "APP_FORM" else contactChannel
        val request = ContactRequestDto(
            subject = subject,
            message = message,
            contactChannel = channel,
        )
        return safeApiCall(json = json, apiCall = { authApiService.sendContactMessage(request) }) { dto ->
            dto.toDomain()
        }
    }
}
