package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class ResolveLostAlertUseCase @Inject constructor(
    private val lostAlertRepository: LostAlertRepository,
) {
    suspend operator fun invoke(alertId: String): Resource<LostAlert> {
        if (alertId.trim().isEmpty()) {
            return Resource.Error("Identificador de alerta no válido")
        }
        return lostAlertRepository.resolveLostAlert(alertId)
    }
}
