package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.hardware.CameraXCaptureImpl
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {

    @Binds
    @Singleton
    abstract fun bindCameraCaptureSource(
        cameraXCaptureImpl: CameraXCaptureImpl,
    ): CameraCaptureSource
}
