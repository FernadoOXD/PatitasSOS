package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.remote.api.RadarApiService
import com.upchiapas.kt_template.data.repository.LostAlertRepositoryImpl
import com.upchiapas.kt_template.domain.repository.LostAlertRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RadarModule {

    @Binds
    @Singleton
    abstract fun bindLostAlertRepository(
        lostAlertRepositoryImpl: LostAlertRepositoryImpl,
    ): LostAlertRepository

    companion object {
        @Provides
        @Singleton
        fun provideRadarApiService(
            retrofit: Retrofit,
        ): RadarApiService {
            return retrofit.create(RadarApiService::class.java)
        }
    }
}
