package com.upchiapas.kt_template.presentation.features.radar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.hardware.LocationTrackerSource
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.domain.usecase.pet.GetMyPetsUseCase
import com.upchiapas.kt_template.domain.usecase.radar.CreateLostAlertUseCase
import com.upchiapas.kt_template.domain.usecase.radar.GetActiveLostAlertsUseCase
import com.upchiapas.kt_template.domain.usecase.radar.GetAlertSightingsUseCase
import com.upchiapas.kt_template.domain.usecase.radar.ReportSightingUseCase
import com.upchiapas.kt_template.domain.usecase.radar.ResolveLostAlertUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RadarViewModel @Inject constructor(
    private val getActiveLostAlertsUseCase: GetActiveLostAlertsUseCase,
    private val createLostAlertUseCase: CreateLostAlertUseCase,
    private val getMyPetsUseCase: GetMyPetsUseCase,
    private val getAlertSightingsUseCase: GetAlertSightingsUseCase,
    private val reportSightingUseCase: ReportSightingUseCase,
    private val resolveLostAlertUseCase: ResolveLostAlertUseCase,
    private val locationTrackerSource: LocationTrackerSource,
    val cameraCaptureSource: CameraCaptureSource,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RadarUiState())
    val uiState: StateFlow<RadarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val session = sessionManager.sessionFlow.firstOrNull()
            _uiState.update { it.copy(currentUserId = session?.user?.id) }
        }
        loadActiveAlerts()
        loadMyPets()
    }

    fun loadActiveAlerts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getActiveLostAlertsUseCase()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            alerts = result.data,
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun loadMyPets() {
        viewModelScope.launch {
            when (val result = getMyPetsUseCase()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(myPets = result.data) }
                }
                is Resource.Error -> {}
                is Resource.Loading -> {}
            }
        }
    }

    fun loadAlertDetail(alertId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailLoading = true,
                    detailError = null,
                    selectedAlert = it.selectedAlert?.takeIf { current -> current.id == alertId },
                )
            }

            var alert = _uiState.value.alerts.find { it.id == alertId }
            if (alert == null) {
                when (val alertsResult = getActiveLostAlertsUseCase()) {
                    is Resource.Success -> {
                        alert = alertsResult.data.find { it.id == alertId }
                        _uiState.update { it.copy(alerts = alertsResult.data) }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isDetailLoading = false,
                                detailError = alertsResult.message,
                            )
                        }
                        return@launch
                    }
                    is Resource.Loading -> Unit
                }
            }

            if (alert == null) {
                _uiState.update {
                    it.copy(
                        isDetailLoading = false,
                        detailError = "No se encontró la alerta de extravío.",
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(selectedAlert = alert) }
            loadSightings(alertId)
        }
    }

    fun loadSightings(alertId: String) {
        viewModelScope.launch {
            when (val result = getAlertSightingsUseCase(alertId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            sightings = result.data,
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isDetailLoading = true) }
                }
            }
        }
    }

    fun fetchGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingLocation = true, sosError = null) }
            when (val result = locationTrackerSource.getCurrentLocation()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isFetchingLocation = false,
                            currentGeoPoint = result.data,
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isFetchingLocation = false,
                            sosError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isFetchingLocation = true) }
                }
            }
        }
    }

    fun fetchSightingGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingSightingLocation = true, reportSightingError = null) }
            when (val result = locationTrackerSource.getCurrentLocation()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isFetchingSightingLocation = false,
                            sightingGeoPoint = result.data,
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isFetchingSightingLocation = false,
                            reportSightingError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isFetchingSightingLocation = true) }
                }
            }
        }
    }

    fun captureSightingPhoto() {
        viewModelScope.launch {
            when (val result = cameraCaptureSource.captureCompressedPhoto()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(sightingPhotoFile = result.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(reportSightingError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun reportSighting(alertId: String, notes: String) {
        viewModelScope.launch {
            val point = _uiState.value.sightingGeoPoint
            if (point == null) {
                _uiState.update { it.copy(reportSightingError = "Debes capturar tu ubicación GPS actual") }
                return@launch
            }

            _uiState.update { it.copy(isReportingSighting = true, reportSightingError = null) }
            val photoFile = _uiState.value.sightingPhotoFile
            val result = reportSightingUseCase(
                alertId = alertId,
                latitude = point.latitude,
                longitude = point.longitude,
                photoFile = photoFile,
                notes = notes,
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isReportingSighting = false,
                            isReportSightingSuccess = true,
                            sightingPhotoFile = null,
                            sightingGeoPoint = null,
                        )
                    }
                    loadSightings(alertId)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isReportingSighting = false,
                            reportSightingError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isReportingSighting = true) }
                }
            }
        }
    }

    fun resolveAlert(alertId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingAlert = true, resolveError = null) }
            when (val result = resolveLostAlertUseCase(alertId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isResolvingAlert = false,
                            isResolveSuccess = true,
                            selectedAlert = result.data,
                        )
                    }
                    loadActiveAlerts()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isResolvingAlert = false,
                            resolveError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isResolvingAlert = true) }
                }
            }
        }
    }

    fun createSosAlert(petId: String, lastSeenReference: String) {
        viewModelScope.launch {
            val point = _uiState.value.currentGeoPoint
            if (point == null) {
                _uiState.update { it.copy(sosError = "Primero debes capturar tu ubicación GPS actual") }
                return@launch
            }

            _uiState.update { it.copy(isCreatingSos = true, sosError = null) }
            val result = createLostAlertUseCase(
                petId = petId,
                latitude = point.latitude,
                longitude = point.longitude,
                lastSeenReference = lastSeenReference,
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isCreatingSos = false,
                            isSosSuccess = true,
                        )
                    }
                    loadActiveAlerts()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isCreatingSos = false,
                            sosError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isCreatingSos = true) }
                }
            }
        }
    }

    fun resetSosState() {
        _uiState.update {
            it.copy(
                isCreatingSos = false,
                isSosSuccess = false,
                sosError = null,
                currentGeoPoint = null,
            )
        }
    }

    fun resetSightingState() {
        _uiState.update {
            it.copy(
                isReportingSighting = false,
                isReportSightingSuccess = false,
                reportSightingError = null,
                sightingPhotoFile = null,
                sightingGeoPoint = null,
            )
        }
    }

    override fun onCleared() {
        locationTrackerSource.cancelLocationUpdates()
    }
}
