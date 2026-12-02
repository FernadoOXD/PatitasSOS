package com.upchiapas.kt_template.domain.model

enum class PetSpecies {
    PERRO,
    GATO,
    OTRO,
}

enum class PetStatus {
    DISPONIBLE_ADOPCION,
    CON_DUENO,
    EXTRAVIADA,
}

data class Pet(
    val id: String,
    val name: String,
    val species: PetSpecies,
    val breed: String,
    val ageMonths: Int,
    val description: String,
    val photoUrl: String,
    val status: PetStatus,
    val ownerId: String,
    val ownerName: String? = null,
)
