package com.upchiapas.kt_template.di

import android.content.Context
import androidx.room.Room
import com.upchiapas.kt_template.data.local.room.PatitasDatabase
import com.upchiapas.kt_template.data.local.room.dao.MedicalRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): PatitasDatabase {
        return Room.databaseBuilder(
            context,
            PatitasDatabase::class.java,
            "patitassos_db",
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    @Singleton
    fun provideMedicalRecordDao(
        database: PatitasDatabase,
    ): MedicalRecordDao {
        return database.medicalRecordDao()
    }
}
