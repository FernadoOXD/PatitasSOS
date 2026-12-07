package com.upchiapas.kt_template.presentation.features.adoptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.presentation.components.EmptyStateView
import com.upchiapas.kt_template.presentation.components.ErrorRetryView
import com.upchiapas.kt_template.presentation.components.LoadingView
import com.upchiapas.kt_template.presentation.components.PetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionCatalogScreen(
    onNavigateBack: () -> Unit,
    highlightedAdoptionId: String? = null,
    viewModel: AdoptionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(if (highlightedAdoptionId != null) 1 else 0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.actionSuccessMessage) {
        val message = uiState.actionSuccessMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessages()
    }

    uiState.selectedPetForRequest?.let { pet ->
        RequestAdoptionDialog(
            petName = pet.name,
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.errorMessage,
            onDismiss = viewModel::dismissAdoptDialog,
            onSubmit = { housingType, motivation ->
                viewModel.submitAdoptionRequest(pet.id, housingType, motivation)
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adopciones") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (uiState.isLoading && uiState.availablePets.isEmpty() && uiState.adoptions.isEmpty()) {
            LoadingView(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Disponibles") },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Mis Solicitudes") },
                    )
                }

                if (selectedTab == 0) {
                    AvailablePetsTab(
                        pets = uiState.availablePets,
                        errorMessage = uiState.errorMessage,
                        onRetry = viewModel::loadData,
                        onRequestAdoption = viewModel::selectPetToAdopt,
                    )
                } else {
                    MyRequestsTab(
                        adoptions = uiState.adoptions,
                        errorMessage = uiState.errorMessage,
                        highlightedAdoptionId = highlightedAdoptionId,
                        onRetry = viewModel::loadData,
                    )
                }
            }
        }
    }
}

@Composable
private fun AvailablePetsTab(
    pets: List<Pet>,
    errorMessage: String?,
    onRetry: () -> Unit,
    onRequestAdoption: (Pet) -> Unit,
) {
    when {
        errorMessage != null && pets.isEmpty() -> {
            ErrorRetryView(message = errorMessage, onRetry = onRetry)
        }
        pets.isEmpty() -> {
            EmptyStateView(message = "No hay mascotas disponibles para adopción en este momento.")
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(items = pets, key = { it.id }) { pet ->
                    PetCard(
                        pet = pet,
                        onMedicalCardClick = {},
                        onReportLostClick = {},
                        showOwnerActions = false,
                        showPublisher = true,
                        onRequestAdoptionClick = { onRequestAdoption(pet) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MyRequestsTab(
    adoptions: List<AdoptionRequest>,
    errorMessage: String?,
    highlightedAdoptionId: String?,
    onRetry: () -> Unit,
) {
    when {
        errorMessage != null && adoptions.isEmpty() -> {
            ErrorRetryView(message = errorMessage, onRetry = onRetry)
        }
        adoptions.isEmpty() -> {
            EmptyStateView(message = "Aún no has enviado solicitudes de adopción.")
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = adoptions, key = { it.id }) { adoption ->
                    AdoptionHistoryCard(
                        adoption = adoption,
                        highlighted = adoption.id == highlightedAdoptionId,
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestAdoptionDialog(
    petName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (housingType: String, motivation: String) -> Unit,
) {
    var housingType by remember { mutableStateOf("") }
    var motivation by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Solicitar adopción") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Postúlate para adoptar a $petName.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = housingType,
                    onValueChange = { housingType = it },
                    label = { Text("Tipo de vivienda") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it },
                    label = { Text("Motivo de adopción") },
                    minLines = 3,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(housingType, motivation) },
                enabled = !isSubmitting,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(2.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("Enviar solicitud")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancelar")
            }
        },
    )
}
