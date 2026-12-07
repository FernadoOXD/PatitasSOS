package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.ContactResult
import com.upchiapas.kt_template.domain.model.User
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.util.Resource

interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<UserSession>
    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole,
    ): Resource<UserSession>
    suspend fun getCurrentUser(): Resource<User>
    suspend fun logout(): Resource<Unit>
    suspend fun sendContactMessage(
        subject: String,
        message: String,
        contactChannel: String? = "APP_FORM",
    ): Resource<ContactResult>
}
