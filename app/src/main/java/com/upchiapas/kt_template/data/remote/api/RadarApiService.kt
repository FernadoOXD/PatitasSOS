package com.upchiapas.kt_template.data.remote.api

import com.upchiapas.kt_template.data.remote.dto.CreateLostAlertRequestDto
import com.upchiapas.kt_template.data.remote.dto.LostAlertDto
import com.upchiapas.kt_template.data.remote.dto.SightingDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface RadarApiService {
    @GET("api/v1/lost-alerts")
    suspend fun getLostAlerts(
        @Query("status") status: String? = "ACTIVA",
    ): Response<List<LostAlertDto>>

    @GET("api/v1/lost-alerts/{id}")
    suspend fun getAlertDetail(
        @Path("id") alertId: String,
    ): Response<LostAlertDto>

    @POST("api/v1/lost-alerts")
    suspend fun createLostAlert(
        @Body request: CreateLostAlertRequestDto,
    ): Response<LostAlertDto>

    @GET("api/v1/lost-alerts/{id}/sightings")
    suspend fun getSightings(
        @Path("id") alertId: String,
    ): Response<List<SightingDto>>

    @Multipart
    @POST("api/v1/lost-alerts/{id}/sightings")
    suspend fun createSighting(
        @Path("id") alertId: String,
        @Part photo: MultipartBody.Part,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("notes") notes: RequestBody,
    ): Response<SightingDto>

    @PATCH("api/v1/lost-alerts/{id}/resolve")
    suspend fun resolveAlert(
        @Path("id") alertId: String,
    ): Response<LostAlertDto>
}
