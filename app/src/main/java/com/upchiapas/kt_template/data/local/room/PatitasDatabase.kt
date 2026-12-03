package com.upchiapas.kt_template.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upchiapas.kt_template.data.local.room.dao.MedicalRecordDao
import com.upchiapas.kt_template.data.local.room.entity.MedicalRecordEntity

@Database(entities = [MedicalRecordEntity::class], version = 1, exportSchema = false)
abstract class PatitasDatabase : RoomDatabase() {
    abstract fun medicalRecordDao(): MedicalRecordDao
}
