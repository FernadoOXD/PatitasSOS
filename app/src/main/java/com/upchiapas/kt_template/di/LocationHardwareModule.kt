package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.hardware.FusedLocationTrackerImpl
import com.upchiapas.kt_template.domain.hardware.LocationTrackerSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationHardwareModule {

    @Binds
    @Singleton
    abstract fun bindLocationTrackerSource(
        fusedLocationTrackerImpl: FusedLocationTrackerImpl,
    ): LocationTrackerSource
}
