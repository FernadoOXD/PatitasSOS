package com.upchiapas.kt_template.domain.model

enum class UserRole {
    VETERINARIO_REFUGIO,
    DUENO_ADOPTANTE
}

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String?,
    val role: UserRole
)

data class UserSession(
    val token: String,
    val user: User
)
