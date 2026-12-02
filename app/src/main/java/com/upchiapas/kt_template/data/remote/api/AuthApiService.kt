package com.upchiapas.kt_template.data.remote.api

import com.upchiapas.kt_template.data.remote.dto.AuthResponseDto
import com.upchiapas.kt_template.data.remote.dto.ContactRequestDto
import com.upchiapas.kt_template.data.remote.dto.ContactResponseDto
import com.upchiapas.kt_template.data.remote.dto.LoginRequestDto
import com.upchiapas.kt_template.data.remote.dto.RegisterRequestDto
import com.upchiapas.kt_template.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @GET("api/v1/users/me")
    suspend fun getMe(): Response<UserDto>

    @POST("api/v1/contact")
    suspend fun sendContactMessage(@Body request: ContactRequestDto): Response<ContactResponseDto>
}
