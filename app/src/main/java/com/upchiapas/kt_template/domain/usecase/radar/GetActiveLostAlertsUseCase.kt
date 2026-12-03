package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class GetActiveLostAlertsUseCase @Inject constructor(
    private val lostAlertRepository: LostAlertRepository,
) {
    suspend operator fun invoke(): Resource<List<LostAlert>> {
        return lostAlertRepository.getActiveLostAlerts()
    }
}
