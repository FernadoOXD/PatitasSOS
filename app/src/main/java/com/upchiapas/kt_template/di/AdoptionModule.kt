package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.remote.api.AdoptionApiService
import com.upchiapas.kt_template.data.repository.AdoptionRepositoryImpl
import com.upchiapas.kt_template.domain.repository.AdoptionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdoptionModule {

    @Binds
    @Singleton
    abstract fun bindAdoptionRepository(
        adoptionRepositoryImpl: AdoptionRepositoryImpl,
    ): AdoptionRepository

    companion object {
        @Provides
        @Singleton
        fun provideAdoptionApiService(
            retrofit: Retrofit,
        ): AdoptionApiService {
            return retrofit.create(AdoptionApiService::class.java)
        }
    }
}
