package com.upchiapas.kt_template.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.upchiapas.kt_template.data.local.room.entity.MedicalRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicalRecordDao {
    @Query("SELECT * FROM medical_records WHERE petId = :petId ORDER BY createdAt DESC")
    fun observeByPetId(petId: String): Flow<List<MedicalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MedicalRecordEntity>)

    @Query("DELETE FROM medical_records WHERE petId = :petId")
    suspend fun deleteByPetId(petId: String)
}
