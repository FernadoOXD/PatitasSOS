package com.upchiapas.kt_template.data.remote.api

import com.upchiapas.kt_template.data.remote.dto.PetDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PetApiService {
    @Multipart
    @POST("api/v1/pets")
    suspend fun createPet(
        @Part photo: MultipartBody.Part,
        @Part("name") name: RequestBody,
        @Part("species") species: RequestBody,
        @Part("breed") breed: RequestBody,
        @Part("ageMonths") ageMonths: RequestBody,
        @Part("description") description: RequestBody,
        @Part("status") status: RequestBody,
    ): Response<PetDto>

    @GET("api/v1/pets")
    suspend fun getPets(
        @Query("mine") mine: Boolean? = null,
        @Query("status") status: String? = null,
    ): Response<List<PetDto>>

    @DELETE("api/v1/pets/{id}")
    suspend fun deletePet(
        @Path("id") petId: String,
    ): Response<Unit>
}
