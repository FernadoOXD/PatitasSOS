package com.upchiapas.kt_template.domain.usecase.pet

import com.upchiapas.kt_template.domain.repository.PetRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class DeletePetUseCase @Inject constructor(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String): Resource<Unit> {
        return petRepository.deletePet(petId)
    }
}
