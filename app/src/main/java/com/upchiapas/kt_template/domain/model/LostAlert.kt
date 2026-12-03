package com.upchiapas.kt_template.domain.model

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
)

enum class AlertStatus {
    ACTIVA,
    RESUELTA,
}

data class LostAlert(
    val id: String,
    val petId: String,
    val petName: String,
    val petPhotoUrl: String,
    val petSpecies: String,
    val reporterId: String,
    val latitude: Double,
    val longitude: Double,
    val lastSeenReference: String,
    val status: AlertStatus,
    val sightingsCount: Int,
    val createdAt: String,
)

data class Sighting(
    val id: String,
    val alertId: String,
    val observerId: String,
    val observerName: String?,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String,
    val notes: String,
    val createdAt: String,
)
