package com.upchiapas.kt_template.presentation.features.radar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.hardware.LocationTrackerSource
import com.upchiapas.kt_template.domain.usecase.pet.GetMyPetsUseCase
import com.upchiapas.kt_template.domain.usecase.radar.CreateLostAlertUseCase
import com.upchiapas.kt_template.domain.usecase.radar.GetActiveLostAlertsUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RadarViewModel @Inject constructor(
    private val getActiveLostAlertsUseCase: GetActiveLostAlertsUseCase,
    private val createLostAlertUseCase: CreateLostAlertUseCase,
    private val getMyPetsUseCase: GetMyPetsUseCase,
    private val locationTrackerSource: LocationTrackerSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RadarUiState())
    val uiState: StateFlow<RadarUiState> = _uiState.asStateFlow()

    init {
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

    override fun onCleared() {
        locationTrackerSource.cancelLocationUpdates()
    }
}
