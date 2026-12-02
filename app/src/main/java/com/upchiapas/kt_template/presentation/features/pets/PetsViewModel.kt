package com.upchiapas.kt_template.presentation.features.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.usecase.pet.CreatePetWithPhotoUseCase
import com.upchiapas.kt_template.domain.usecase.pet.GetMyPetsUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PetsViewModel @Inject constructor(
    private val getMyPetsUseCase: GetMyPetsUseCase,
    private val createPetWithPhotoUseCase: CreatePetWithPhotoUseCase,
    private val cameraCaptureSource: CameraCaptureSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetsUiState())
    val uiState: StateFlow<PetsUiState> = _uiState.asStateFlow()

    init {
        loadMyPets()
    }

    fun loadMyPets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getMyPetsUseCase()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pets = result.data,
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

    fun capturePhoto() {
        viewModelScope.launch {
            when (val result = cameraCaptureSource.captureCompressedPhoto()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(capturedPhotoFile = result.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(createError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun createPet(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, createError = null) }
            val photoFile = _uiState.value.capturedPhotoFile
            val result = createPetWithPhotoUseCase(
                name = name,
                species = species,
                breed = breed,
                ageMonths = ageMonths,
                description = description,
                photoFile = photoFile,
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isCreating = false,
                            isCreateSuccess = true,
                            capturedPhotoFile = null,
                        )
                    }
                    loadMyPets()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isCreating = false,
                            createError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun resetCreateState() {
        _uiState.update {
            it.copy(
                isCreating = false,
                isCreateSuccess = false,
                createError = null,
                capturedPhotoFile = null,
            )
        }
    }
}
