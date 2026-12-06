package com.upchiapas.kt_template.presentation.features.adoptions

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.Pet

data class AdoptionsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val availablePets: List<Pet> = emptyList(),
    val adoptions: List<AdoptionRequest> = emptyList(),
    val selectedPetForRequest: Pet? = null,
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
)
