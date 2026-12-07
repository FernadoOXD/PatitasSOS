package com.upchiapas.kt_template.presentation.features.pets

import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.model.UserRole
import java.io.File

data class PetsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pets: List<Pet> = emptyList(),
    val isCreating: Boolean = false,
    val isCreateSuccess: Boolean = false,
    val createError: String? = null,
    val capturedPhotoFile: File? = null,
    val currentUserId: String? = null,
    val currentUserRole: UserRole? = null,
    val selectedStatus: PetStatus = PetStatus.CON_DUENO,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
)
