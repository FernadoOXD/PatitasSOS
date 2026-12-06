package com.upchiapas.kt_template.data.remote.api

import com.upchiapas.kt_template.data.remote.dto.AdoptionDto
import com.upchiapas.kt_template.data.remote.dto.CreateAdoptionRequestDto
import com.upchiapas.kt_template.data.remote.dto.EvaluateAdoptionRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AdoptionApiService {
    @POST("api/v1/adoptions")
    suspend fun createAdoption(@Body request: CreateAdoptionRequestDto): Response<AdoptionDto>

    @GET("api/v1/adoptions")
    suspend fun getAdoptions(): Response<List<AdoptionDto>>

    @PATCH("api/v1/adoptions/{id}/status")
    suspend fun evaluateAdoption(
        @Path("id") id: String,
        @Body request: EvaluateAdoptionRequestDto,
    ): Response<AdoptionDto>
}
