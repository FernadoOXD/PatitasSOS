package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.repository.PetRepository
import com.upchiapas.kt_template.domain.util.Resource
import javax.inject.Inject

class GetAvailablePetsUseCase @Inject constructor(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(): Resource<List<Pet>> {
        return petRepository.getAvailablePets()
    }
}
