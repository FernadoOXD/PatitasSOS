package com.upchiapas.kt_template.domain.repository

import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.util.Resource
import java.io.File

interface PetRepository {
    suspend fun createPet(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
        photoFile: File,
        status: PetStatus = PetStatus.CON_DUENO,
    ): Resource<Pet>

    suspend fun getMyPets(): Resource<List<Pet>>

    suspend fun getAllPets(): Resource<List<Pet>>

    suspend fun getAvailablePets(): Resource<List<Pet>>

    suspend fun deletePet(petId: String): Resource<Unit>
}
