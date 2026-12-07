package com.upchiapas.kt_template.data.repository

import com.upchiapas.kt_template.data.local.room.dao.MedicalRecordDao
import com.upchiapas.kt_template.data.mapper.toDomain
import com.upchiapas.kt_template.data.remote.api.PetApiService
import com.upchiapas.kt_template.data.remote.util.safeApiCall
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.repository.PetRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class PetRepositoryImpl @Inject constructor(
    private val petApiService: PetApiService,
    private val medicalRecordDao: MedicalRecordDao,
    private val json: Json,
) : PetRepository {

    override suspend fun createPet(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
        photoFile: File,
        status: PetStatus,
    ): Resource<Pet> {
        val requestFile = photoFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val photoPart = MultipartBody.Part.createFormData("photo", photoFile.name, requestFile)

        val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
        val speciesPart = species.name.toRequestBody("text/plain".toMediaTypeOrNull())
        val breedPart = breed.toRequestBody("text/plain".toMediaTypeOrNull())
        val ageMonthsPart = ageMonths.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
        val statusPart = status.name.toRequestBody("text/plain".toMediaTypeOrNull())

        return safeApiCall(json = json, apiCall = {
            petApiService.createPet(
                photo = photoPart,
                name = namePart,
                species = speciesPart,
                breed = breedPart,
                ageMonths = ageMonthsPart,
                description = descriptionPart,
                status = statusPart,
            )
        }) { dto ->
            dto.toDomain()
        }
    }

    override suspend fun getMyPets(): Resource<List<Pet>> {
        return safeApiCall(json = json, apiCall = { petApiService.getPets(mine = true) }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getAllPets(): Resource<List<Pet>> {
        return safeApiCall(json = json, apiCall = { petApiService.getPets() }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getAvailablePets(): Resource<List<Pet>> {
        return safeApiCall(json = json, apiCall = { petApiService.getPets(status = "DISPONIBLE_ADOPCION") }) { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun deletePet(petId: String): Resource<Unit> {
        val result = safeApiCall(json = json, apiCall = { petApiService.deletePet(petId) })
        if (result is Resource.Success) {
            medicalRecordDao.deleteByPetId(petId)
        }
        return result
    }
}
