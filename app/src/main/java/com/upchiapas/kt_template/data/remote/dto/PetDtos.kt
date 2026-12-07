package com.upchiapas.kt_template.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PetOwnerDto(
    val id: String = "",
    val fullName: String = "",
)

@Serializable
data class PetDto(
    val id: String,
    val name: String,
    val species: String,
    val breed: String,
    val ageMonths: Int,
    val description: String,
    val photoUrl: String,
    val status: String,
    val ownerId: String,
    val ownerName: String? = null,
    val owner: PetOwnerDto? = null,
)
