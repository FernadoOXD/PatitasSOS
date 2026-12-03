package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.model.Sighting
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class GetAlertSightingsUseCase @Inject constructor(
    private val lostAlertRepository: LostAlertRepository,
) {
    suspend operator fun invoke(alertId: String): Resource<List<Sighting>> {
        return lostAlertRepository.getAlertSightings(alertId)
    }
}
