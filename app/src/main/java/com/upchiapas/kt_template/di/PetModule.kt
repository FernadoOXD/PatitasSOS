package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.hardware.FakeCameraCaptureSource
import com.upchiapas.kt_template.data.remote.api.PetApiService
import com.upchiapas.kt_template.data.repository.PetRepositoryImpl
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.repository.PetRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PetModule {

    // TODO: Reemplazar por CameraXCaptureImpl en T1-07
    @Binds
    @Singleton
    abstract fun bindCameraCaptureSource(
        fakeCameraCaptureSource: FakeCameraCaptureSource,
    ): CameraCaptureSource

    @Binds
    @Singleton
    abstract fun bindPetRepository(
        petRepositoryImpl: PetRepositoryImpl,
    ): PetRepository

    companion object {
        @Provides
        @Singleton
        fun providePetApiService(
            retrofit: Retrofit,
        ): PetApiService {
            return retrofit.create(PetApiService::class.java)
        }
    }
}
