package com.upchiapas.kt_template.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medical_records")
data class MedicalRecordEntity(
    @PrimaryKey val id: String,
    val petId: String,
    val vetId: String,
    val vetName: String? = null,
    val recordType: String,
    val title: String,
    val diagnosis: String,
    val voiceNoteUrl: String?,
    val voiceDurationSec: Int?,
    val nextDoseDate: String?,
    val createdAt: String,
)
