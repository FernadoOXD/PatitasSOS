package com.upchiapas.kt_template.data.mapper

import com.upchiapas.kt_template.data.remote.dto.LostAlertDto
import com.upchiapas.kt_template.data.remote.dto.SightingDto
import com.upchiapas.kt_template.domain.model.AlertStatus
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Sighting

fun LostAlertDto.toDomain(): LostAlert {
    val domainStatus = runCatching { AlertStatus.valueOf(status.uppercase()) }
        .getOrDefault(AlertStatus.ACTIVA)

    return LostAlert(
        id = id,
        petId = petId,
        petName = pet?.name?.takeIf { it.isNotBlank() } ?: petName ?: "Mascota",
        petPhotoUrl = pet?.photoUrl?.takeIf { it.isNotBlank() } ?: petPhotoUrl ?: "",
        petSpecies = pet?.species?.takeIf { it.isNotBlank() } ?: petSpecies ?: "OTRO",
        reporterId = reporterId,
        latitude = latitude,
        longitude = longitude,
        lastSeenReference = lastSeenReference,
        status = domainStatus,
        sightingsCount = sightingsCount ?: count?.sightings ?: 0,
        createdAt = createdAt,
    )
}

fun SightingDto.toDomain(): Sighting {
    return Sighting(
        id = id,
        alertId = alertId,
        observerId = observerId,
        observerName = observer?.fullName?.takeIf { it.isNotBlank() } ?: observerName ?: "Usuario",
        latitude = latitude,
        longitude = longitude,
        photoUrl = photoUrl,
        notes = notes,
        createdAt = createdAt,
    )
}
