package com.upchiapas.kt_template.domain.model

enum class AdoptionStatus {
    PENDIENTE,
    APROBADA,
    RECHAZADA,
}

data class AdoptionRequest(
    val id: String,
    val petId: String,
    val applicantId: String,
    val housingType: String,
    val motivation: String,
    val status: AdoptionStatus,
    val reviewerNotes: String? = null,
    val createdAt: String,
    // Datos resumidos de la mascota (opcional)
    val petName: String? = null,
    val petSpecies: String? = null,
    val petBreed: String? = null,
    val petPhotoUrl: String? = null,
    // Datos resumidos del solicitante (opcional)
    val applicantName: String? = null,
    val applicantPhone: String? = null,
)
