package com.upchiapas.kt_template.domain.usecase.auth

import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Resource<Unit> {
        return authRepository.logout()
    }
}
