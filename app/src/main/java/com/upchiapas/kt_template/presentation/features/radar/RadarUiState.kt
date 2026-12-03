package com.upchiapas.kt_template.presentation.features.radar

import com.upchiapas.kt_template.domain.model.GeoPoint
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.Sighting
import java.io.File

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
    // Detalle de alerta y avistamientos
    val currentUserId: String? = null,
    val selectedAlert: LostAlert? = null,
    val sightings: List<Sighting> = emptyList(),
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    // Formulario de reporte de avistamiento
    val sightingPhotoFile: File? = null,
    val sightingGeoPoint: GeoPoint? = null,
    val isFetchingSightingLocation: Boolean = false,
    val isReportingSighting: Boolean = false,
    val isReportSightingSuccess: Boolean = false,
    val reportSightingError: String? = null,
    // Cierre de alerta
    val isResolvingAlert: Boolean = false,
    val isResolveSuccess: Boolean = false,
    val resolveError: String? = null,
)
