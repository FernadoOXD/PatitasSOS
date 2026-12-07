package com.upchiapas.kt_template.data.remote.dto

import com.upchiapas.kt_template.domain.model.ContactResult
import com.upchiapas.kt_template.domain.model.User
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String,
)

@Serializable
data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val role: String,
) {
    fun toDomain(): User {
        val userRole = runCatching { UserRole.valueOf(role) }
            .getOrDefault(UserRole.DUENO_ADOPTANTE)
        return User(
            id = id,
            fullName = fullName,
            email = email,
            phone = phone,
            role = userRole,
        )
    }
}

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
) {
    fun toDomain(): UserSession {
        return UserSession(
            token = token,
            user = user.toDomain(),
        )
    }
}

@Serializable
data class ContactRequestDto(
    val subject: String,
    val message: String,
    val contactChannel: String = "APP_FORM",
)

@Serializable
data class ContactResponseDto(
    val ticketId: String,
    val status: String,
) {
    fun toDomain(): ContactResult {
        return ContactResult(
            ticketId = ticketId,
            status = status,
        )
    }
}

@Serializable
data class ApiErrorResponseDto(
    val success: Boolean = false,
    val error: ApiErrorDetailDto? = null,
)

@Serializable
data class ApiErrorDetailDto(
    val code: String? = null,
    val message: String? = null,
)
