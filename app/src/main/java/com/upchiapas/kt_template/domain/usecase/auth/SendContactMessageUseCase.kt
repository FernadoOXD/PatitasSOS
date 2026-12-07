package com.upchiapas.kt_template.domain.usecase.auth

import com.upchiapas.kt_template.domain.model.ContactResult
import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class SendContactMessageUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        subject: String,
        message: String,
        contactChannel: String? = "APP_FORM",
    ): Resource<ContactResult> {
        val trimmedSubject = subject.trim()
        val trimmedMessage = message.trim()

        if (trimmedSubject.isEmpty()) {
            return Resource.Error("El asunto no puede estar vacío")
        }
        if (trimmedMessage.isEmpty()) {
            return Resource.Error("El mensaje no puede estar vacío")
        }

        val channel = if (contactChannel.isNullOrBlank()) "APP_FORM" else contactChannel
        return authRepository.sendContactMessage(trimmedSubject, trimmedMessage, channel)
    }
}
