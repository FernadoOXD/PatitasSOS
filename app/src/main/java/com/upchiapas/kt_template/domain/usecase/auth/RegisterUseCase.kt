package com.upchiapas.kt_template.domain.usecase.auth

import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole,
    ): Resource<UserSession> {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()

        if (trimmedName.isEmpty()) {
            return Resource.Error("El nombre completo es obligatorio")
        }
        if (trimmedEmail.isEmpty() || !isValidEmail(trimmedEmail)) {
            return Resource.Error("El correo electrónico no es válido")
        }
        if (password.length < 8) {
            return Resource.Error("La contraseña debe tener al menos 8 caracteres")
        }
        if (trimmedPhone.isEmpty()) {
            return Resource.Error("El número de teléfono es obligatorio")
        }
        return authRepository.register(trimmedName, trimmedEmail, password, trimmedPhone, role)
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
        return emailRegex.matches(email)
    }
}
