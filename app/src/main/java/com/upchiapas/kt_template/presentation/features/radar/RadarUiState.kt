package com.upchiapas.kt_template.presentation.features.radar

import com.upchiapas.kt_template.domain.model.GeoPoint
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Pet

data class RadarUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val alerts: List<LostAlert> = emptyList(),
    val myPets: List<Pet> = emptyList(),
    val isFetchingLocation: Boolean = false,
    val currentGeoPoint: GeoPoint? = null,
    val isCreatingSos: Boolean = false,
    val isSosSuccess: Boolean = false,
    val sosError: String? = null,
)
