package com.upchiapas.kt_template.presentation.features.contact

data class ContactUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successTicketId: String? = null,
)
