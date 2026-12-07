package com.upchiapas.kt_template.presentation.features.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.hardware.CameraCaptureSource
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.domain.usecase.pet.CreatePetWithPhotoUseCase
import com.upchiapas.kt_template.domain.usecase.pet.DeletePetUseCase
import com.upchiapas.kt_template.domain.usecase.pet.GetAllPetsUseCase
import com.upchiapas.kt_template.domain.usecase.pet.GetMyPetsUseCase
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
class PetsViewModel @Inject constructor(
    private val getMyPetsUseCase: GetMyPetsUseCase,
    private val getAllPetsUseCase: GetAllPetsUseCase,
    private val createPetWithPhotoUseCase: CreatePetWithPhotoUseCase,
    private val deletePetUseCase: DeletePetUseCase,
    private val sessionManager: SessionManager,
    val cameraCaptureSource: CameraCaptureSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetsUiState())
    val uiState: StateFlow<PetsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = sessionManager.sessionFlow.firstOrNull()?.user
            val role = user?.role
            _uiState.update { state ->
                state.copy(
                    currentUserId = user?.id,
                    currentUserRole = role,
                    selectedStatus = resolveStatus(role, state.selectedStatus),
                )
            }
            loadPetsForRole(role)
        }
    }

    fun loadMyPets() {
        viewModelScope.launch {
            val role = _uiState.value.currentUserRole
                ?: sessionManager.sessionFlow.firstOrNull()?.user?.role
            loadPetsForRole(role)
        }
    }

    private suspend fun loadPetsForRole(role: UserRole?) {
        _uiState.update {
            it.copy(
                currentUserRole = role ?: it.currentUserRole,
                isLoading = true,
                errorMessage = null,
            )
        }
        val result = if (role == UserRole.VETERINARIO_REFUGIO) {
            getAllPetsUseCase()
        } else {
            getMyPetsUseCase()
        }
        when (result) {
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

    fun configureInitialStatus(statusName: String?) {
        val requested = statusName
            ?.let { runCatching { PetStatus.valueOf(it) }.getOrNull() }
            ?: PetStatus.CON_DUENO
        _uiState.update { state ->
            state.copy(selectedStatus = resolveStatus(state.currentUserRole, requested))
        }
    }

    fun selectStatus(status: PetStatus) {
        val role = _uiState.value.currentUserRole
        if (status !in allowedStatuses(role)) {
            _uiState.update {
                it.copy(createError = "Tu rol solo puede registrar mascotas con dueño")
            }
            return
        }
        _uiState.update { it.copy(selectedStatus = status, createError = null) }
    }

    fun createPet(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
    ) {
        val role = _uiState.value.currentUserRole
        val status = resolveStatus(role, _uiState.value.selectedStatus)
        if (status == PetStatus.DISPONIBLE_ADOPCION && role != UserRole.VETERINARIO_REFUGIO) {
            _uiState.update {
                it.copy(createError = "Solo un refugio puede publicar mascotas en adopción")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, createError = null, selectedStatus = status) }
            val photoFile = _uiState.value.capturedPhotoFile
            val result = createPetWithPhotoUseCase(
                name = name,
                species = species,
                breed = breed,
                ageMonths = ageMonths,
                description = description,
                photoFile = photoFile,
                status = status,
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

    private fun allowedStatuses(role: UserRole?): Set<PetStatus> {
        return when (role) {
            UserRole.VETERINARIO_REFUGIO -> setOf(
                PetStatus.CON_DUENO,
                PetStatus.DISPONIBLE_ADOPCION,
            )
            else -> setOf(PetStatus.CON_DUENO)
        }
    }

    private fun resolveStatus(role: UserRole?, requested: PetStatus): PetStatus {
        return if (requested in allowedStatuses(role)) requested else PetStatus.CON_DUENO
    }

    fun deletePet(petId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            when (val result = deletePetUseCase(petId)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    loadPetsForRole(_uiState.value.currentUserRole)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            deleteError = result.message,
                        )
                    }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isDeleting = true) }
                }
            }
        }
    }

    fun clearDeleteError() {
        _uiState.update { it.copy(deleteError = null) }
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
