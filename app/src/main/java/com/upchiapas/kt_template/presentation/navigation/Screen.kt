package com.upchiapas.kt_template.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Login : Screen

    @Serializable
    data object Register : Screen

    @Serializable
    data object HomeVet : Screen

    @Serializable
    data object HomeOwner : Screen

    @Serializable
    data object Contact : Screen

    @Serializable
    data object PetsList : Screen

    @Serializable
    data class CreatePet(val initialStatus: String? = null) : Screen

    @Serializable
    data class AdoptionsList(val adoptionId: String? = null) : Screen

    @Serializable
    data class MedicalCard(val petId: String) : Screen

    @Serializable
    data object RadarList : Screen

    @Serializable
    data class LostAlertDetail(val alertId: String) : Screen
}
