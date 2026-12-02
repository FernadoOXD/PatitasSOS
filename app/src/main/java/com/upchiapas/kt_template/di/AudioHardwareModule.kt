package com.upchiapas.kt_template.di

import com.upchiapas.kt_template.data.hardware.MediaRecorderAudioImpl
import com.upchiapas.kt_template.domain.hardware.AudioRecorderSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioHardwareModule {

    @Binds
    @Singleton
    abstract fun bindAudioRecorderSource(
        mediaRecorderAudioImpl: MediaRecorderAudioImpl,
    ): AudioRecorderSource
}
