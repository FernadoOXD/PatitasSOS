package com.upchiapas.kt_template.data.mapper

import com.upchiapas.kt_template.data.remote.dto.AdoptionDto
import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus

fun AdoptionDto.toDomain(): AdoptionRequest {
    return AdoptionRequest(
        id = id,
        petId = petId,
        applicantId = applicantId,
        housingType = housingType,
        motivation = motivation,
        status = when (status.uppercase()) {
            "PENDIENTE" -> AdoptionStatus.PENDIENTE
            "APROBADA" -> AdoptionStatus.APROBADA
            "RECHAZADA" -> AdoptionStatus.RECHAZADA
            else -> AdoptionStatus.PENDIENTE
        },
        reviewerNotes = reviewerNotes,
        createdAt = createdAt,
        petName = pet?.name,
        petSpecies = pet?.species,
        petBreed = pet?.breed,
        petPhotoUrl = pet?.photoUrl,
        applicantName = applicant?.fullName,
        applicantPhone = applicant?.phone,
    )
}
