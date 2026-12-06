package com.upchiapas.kt_template.presentation.features.adoptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.usecase.adoption.EvaluateAdoptionUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.GetAdoptionsUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.GetAvailablePetsUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.RequestAdoptionUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdoptionsViewModel @Inject constructor(
    private val getAvailablePetsUseCase: GetAvailablePetsUseCase,
    private val requestAdoptionUseCase: RequestAdoptionUseCase,
    private val getAdoptionsUseCase: GetAdoptionsUseCase,
    private val evaluateAdoptionUseCase: EvaluateAdoptionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdoptionsUiState())
    val uiState: StateFlow<AdoptionsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val petsResult = getAvailablePetsUseCase()
            val adoptionsResult = getAdoptionsUseCase()

            val pets = (petsResult as? Resource.Success)?.data
            val adoptions = (adoptionsResult as? Resource.Success)?.data
            val error = (petsResult as? Resource.Error)?.message
                ?: (adoptionsResult as? Resource.Error)?.message

            _uiState.update {
                it.copy(
                    isLoading = false,
                    availablePets = pets ?: emptyList(),
                    adoptions = adoptions ?: emptyList(),
                    errorMessage = error,
                )
            }
        }
    }

    fun selectPetToAdopt(pet: Pet) {
        _uiState.update { it.copy(selectedPetForRequest = pet) }
    }

    fun dismissAdoptDialog() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(selectedPetForRequest = null) }
    }

    fun submitAdoptionRequest(petId: String, housingType: String, motivation: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = requestAdoptionUseCase(petId, housingType, motivation)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedPetForRequest = null,
                            actionSuccessMessage = "Solicitud de adopción enviada",
                        )
                    }
                    loadData()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isSubmitting = true) }
                }
            }
        }
    }

    fun evaluateAdoption(adoptionId: String, approve: Boolean, notes: String) {
        val status = if (approve) AdoptionStatus.APROBADA else AdoptionStatus.RECHAZADA
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (
                val result = evaluateAdoptionUseCase(
                    adoptionId = adoptionId,
                    status = status,
                    reviewerNotes = notes.trim().ifBlank { null },
                )
            ) {
                is Resource.Success -> {
                    val message = if (approve) "Solicitud aprobada" else "Solicitud rechazada"
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            actionSuccessMessage = message,
                        )
                    }
                    loadData()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isSubmitting = true) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionSuccessMessage = null) }
    }
}
