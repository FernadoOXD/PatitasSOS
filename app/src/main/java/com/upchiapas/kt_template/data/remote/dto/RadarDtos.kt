package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LostAlertDto(
    val id: String,
    val petId: String,
    val petName: String,
    val petPhotoUrl: String,
    val petSpecies: String,
    val reporterId: String,
    val latitude: Double,
    val longitude: Double,
    val lastSeenReference: String,
    val status: String,
    val sightingsCount: Int,
    val createdAt: String,
)

@Serializable
data class CreateLostAlertRequestDto(
    val petId: String,
    val latitude: Double,
    val longitude: Double,
    val lastSeenReference: String,
)

@Serializable
data class SightingDto(
    val id: String,
    val alertId: String,
    val observerId: String,
    val observerName: String? = null,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String,
    val notes: String,
    val createdAt: String,
)
