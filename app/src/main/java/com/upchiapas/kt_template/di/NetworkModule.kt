package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.remote.api.AuthApiService
import com.upchiapas.kt_template.data.remote.api.DeviceApiService
import com.upchiapas.kt_template.data.remote.interceptor.AuthInterceptor
import com.upchiapas.kt_template.data.remote.interceptor.UnauthorizedInterceptor
import com.upchiapas.kt_template.data.repository.AuthRepositoryImpl
import com.upchiapas.kt_template.data.repository.DeviceTokenRepositoryImpl
import com.upchiapas.kt_template.domain.repository.AuthRepository
import com.upchiapas.kt_template.domain.repository.DeviceTokenRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindDeviceTokenRepository(
        deviceTokenRepositoryImpl: DeviceTokenRepositoryImpl
    ): DeviceTokenRepository

    companion object {

        private const val BASE_URL = "https://patitassos-api.onrender.com/"

        @Provides
        @Singleton
        fun provideJson(): Json {
            return Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            }
        }

        @Provides
        @Singleton
        fun provideOkHttpClient(
            authInterceptor: AuthInterceptor,
            unauthorizedInterceptor: UnauthorizedInterceptor
        ): OkHttpClient {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            return OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(unauthorizedInterceptor)
                .addInterceptor(loggingInterceptor)
                .build()
        }

        @Provides
        @Singleton
        fun provideRetrofit(
            okHttpClient: OkHttpClient,
            json: Json
        ): Retrofit {
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
        }

        @Provides
        @Singleton
        fun provideAuthApiService(
            retrofit: Retrofit
        ): AuthApiService {
            return retrofit.create(AuthApiService::class.java)
        }

        @Provides
        @Singleton
        fun provideDeviceApiService(
            retrofit: Retrofit
        ): DeviceApiService {
            return retrofit.create(DeviceApiService::class.java)
        }
    }
}
