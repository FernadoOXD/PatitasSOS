package com.upchiapas.kt_template.data.mapper

import com.upchiapas.kt_template.data.remote.dto.PetDto
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus

fun PetDto.toDomain(): Pet {
    val domainSpecies = runCatching { PetSpecies.valueOf(species.uppercase()) }
        .getOrDefault(PetSpecies.OTRO)

    val domainStatus = runCatching { PetStatus.valueOf(status.uppercase()) }
        .getOrDefault(PetStatus.CON_DUENO)

    return Pet(
        id = id,
        name = name,
        species = domainSpecies,
        breed = breed,
        ageMonths = ageMonths,
        description = description,
        photoUrl = photoUrl,
        status = domainStatus,
        ownerId = ownerId,
        ownerName = owner?.fullName?.takeIf { it.isNotBlank() } ?: ownerName?.takeIf { it.isNotBlank() },
    )
}
