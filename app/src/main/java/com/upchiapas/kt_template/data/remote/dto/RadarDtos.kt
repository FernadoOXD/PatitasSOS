package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LostAlertPetDto(
    val id: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val photoUrl: String = "",
)

@Serializable
data class SightingObserverDto(
    val id: String = "",
    val fullName: String = "",
)

@Serializable
data class AlertCountDto(
    val sightings: Int = 0,
)

@Serializable
data class LostAlertDto(
    val id: String,
    val petId: String,
    val petName: String? = null,
    val petPhotoUrl: String? = null,
    val petSpecies: String? = null,
    val pet: LostAlertPetDto? = null,
    val reporterId: String,
    val latitude: Double,
    val longitude: Double,
    val lastSeenReference: String = "",
    val status: String = "ACTIVA",
    val sightingsCount: Int? = null,
    @SerialName("_count")
    val count: AlertCountDto? = null,
    val createdAt: String = "",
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
    val observer: SightingObserverDto? = null,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String = "",
    val notes: String = "",
    val createdAt: String = "",
)
