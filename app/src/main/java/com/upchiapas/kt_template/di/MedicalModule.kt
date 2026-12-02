package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.remote.api.MedicalApiService
import com.upchiapas.kt_template.data.repository.MedicalRecordRepositoryImpl
import com.upchiapas.kt_template.domain.repository.MedicalRecordRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MedicalModule {

    @Binds
    @Singleton
    abstract fun bindMedicalRecordRepository(
        medicalRecordRepositoryImpl: MedicalRecordRepositoryImpl,
    ): MedicalRecordRepository

    companion object {
        @Provides
        @Singleton
        fun provideMedicalApiService(
            retrofit: Retrofit,
        ): MedicalApiService {
            return retrofit.create(MedicalApiService::class.java)
        }
    }
}
