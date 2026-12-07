package com.upchiapas.kt_template.presentation.features.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kt_template.domain.usecase.auth.SendContactMessageUseCase
import com.upchiapas.kt_template.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sendContactMessageUseCase: SendContactMessageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun sendMessage(subject: String, message: String, contactChannel: String? = "APP_FORM") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successTicketId = null) }
            val channel = if (contactChannel.isNullOrBlank()) "APP_FORM" else contactChannel
            when (val result = sendContactMessageUseCase(subject, message, channel)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successTicketId = result.data.ticketId,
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

    fun resetState() {
        _uiState.update { ContactUiState() }
    }
}
