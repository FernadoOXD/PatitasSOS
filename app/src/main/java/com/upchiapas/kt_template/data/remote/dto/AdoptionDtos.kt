package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateAdoptionRequestDto(
    val petId: String,
    val housingType: String,
    val motivation: String,
)

@Serializable
data class EvaluateAdoptionRequestDto(
    val status: String,
    val reviewerNotes: String? = null,
)

@Serializable
data class AdoptionPetSummaryDto(
    val id: String,
    val name: String,
    val species: String = "",
    val breed: String = "",
    val photoUrl: String = "",
    val status: String = "",
)

@Serializable
data class AdoptionApplicantSummaryDto(
    val id: String,
    val fullName: String,
    val email: String = "",
    val phone: String = "",
)

@Serializable
data class AdoptionDto(
    val id: String,
    val petId: String,
    val applicantId: String,
    val housingType: String,
    val motivation: String,
    val status: String,
    val reviewerNotes: String? = null,
    val createdAt: String = "",
    val pet: AdoptionPetSummaryDto? = null,
    val applicant: AdoptionApplicantSummaryDto? = null,
)
