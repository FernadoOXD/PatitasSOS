package com.upchiapas.kt_template.domain.usecase.auth

import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Resource<UserSession> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || !isValidEmail(trimmedEmail)) {
            return Resource.Error("El correo electrónico no es válido")
        }
        if (password.trim().isEmpty()) {
            return Resource.Error("La contraseña no puede estar vacía")
        }
        return authRepository.login(trimmedEmail, password)
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
        return emailRegex.matches(email)
    }
}
