package com.upchiapas.kt_template.data.remote.api

import com.upchiapas.kt_template.data.remote.dto.MedicalRecordDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface MedicalApiService {
    @GET("api/v1/pets/{petId}/medical-records")
    suspend fun getPetMedicalRecords(
        @Path("petId") petId: String,
    ): Response<List<MedicalRecordDto>>

    @Multipart
    @POST("api/v1/medical-records")
    suspend fun createMedicalRecord(
        @Part voiceNote: MultipartBody.Part?,
        @Part("petId") petId: RequestBody,
        @Part("recordType") recordType: RequestBody,
        @Part("title") title: RequestBody,
        @Part("diagnosis") diagnosis: RequestBody,
        @Part("nextDoseDate") nextDoseDate: RequestBody?,
        @Part("voiceDurationSec") voiceDurationSec: RequestBody?,
    ): Response<MedicalRecordDto>
}
