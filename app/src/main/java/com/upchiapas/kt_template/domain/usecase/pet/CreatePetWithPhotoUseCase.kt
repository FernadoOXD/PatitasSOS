package com.upchiapas.kt_template.domain.usecase.pet

import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.repository.PetRepository
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File
import javax.inject.Inject

class CreatePetWithPhotoUseCase @Inject constructor(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
        photoFile: File?,
        status: PetStatus = PetStatus.CON_DUENO,
    ): Resource<Pet> {
        val trimmedName = name.trim()
        val trimmedBreed = breed.trim()

        if (trimmedName.isEmpty()) {
            return Resource.Error("El nombre de la mascota es obligatorio")
        }
        if (trimmedBreed.isEmpty()) {
            return Resource.Error("La raza es obligatoria")
        }
        if (ageMonths <= 0) {
            return Resource.Error("La edad debe ser un número entero mayor a 0 meses")
        }
        if ((photoFile == null) || !photoFile.exists()) {
            return Resource.Error("Debes capturar o seleccionar una fotografía válida de la mascota")
        }

        return petRepository.createPet(
            name = trimmedName,
            species = species,
            breed = trimmedBreed,
            ageMonths = ageMonths,
            description = description.trim(),
            photoFile = photoFile,
            status = status,
        )
    }
}
