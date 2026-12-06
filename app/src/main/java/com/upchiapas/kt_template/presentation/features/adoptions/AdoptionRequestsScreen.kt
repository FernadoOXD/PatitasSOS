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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.presentation.components.EmptyStateView
import com.upchiapas.kt_template.presentation.components.ErrorRetryView
import com.upchiapas.kt_template.presentation.components.LoadingView
import com.upchiapas.kt_template.presentation.components.PetCard

private data class PendingEvaluation(
    val adoptionId: String,
    val approve: Boolean,
    val petName: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdoptionRequestsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPublishPet: () -> Unit,
    highlightedAdoptionId: String? = null,
    viewModel: AdoptionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingEvaluation by remember { mutableStateOf<PendingEvaluation?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val shelterPets = uiState.availablePets.filter { it.status == PetStatus.DISPONIBLE_ADOPCION }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        val message = uiState.actionSuccessMessage ?: return@LaunchedEffect
        pendingEvaluation = null
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessages()
    }

    pendingEvaluation?.let { pending ->
        EvaluateAdoptionDialog(
            petName = pending.petName,
            approve = pending.approve,
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.errorMessage,
            onDismiss = { if (!uiState.isSubmitting) pendingEvaluation = null },
            onConfirm = { notes ->
                viewModel.evaluateAdoption(pending.adoptionId, pending.approve, notes)
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adopciones del refugio") },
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
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToPublishPet) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Publicar mascota en adopción")
            }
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
                        text = { Text("Solicitudes Recibidas") },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Mis Publicaciones") },
                    )
                }

                if (selectedTab == 0) {
                    IncomingRequestsTab(
                        adoptions = uiState.adoptions,
                        errorMessage = uiState.errorMessage,
                        highlightedAdoptionId = highlightedAdoptionId,
                        actionsEnabled = !uiState.isSubmitting,
                        onRetry = viewModel::loadData,
                        onApprove = { adoption ->
                            pendingEvaluation = PendingEvaluation(
                                adoptionId = adoption.id,
                                approve = true,
                                petName = adoption.petName ?: "la mascota",
                            )
                        },
                        onReject = { adoption ->
                            pendingEvaluation = PendingEvaluation(
                                adoptionId = adoption.id,
                                approve = false,
                                petName = adoption.petName ?: "la mascota",
                            )
                        },
                    )
                } else {
                    ShelterPublicationsTab(
                        pets = shelterPets,
                        errorMessage = uiState.errorMessage,
                        onRetry = viewModel::loadData,
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomingRequestsTab(
    adoptions: List<AdoptionRequest>,
    errorMessage: String?,
    highlightedAdoptionId: String?,
    actionsEnabled: Boolean,
    onRetry: () -> Unit,
    onApprove: (AdoptionRequest) -> Unit,
    onReject: (AdoptionRequest) -> Unit,
) {
    when {
        errorMessage != null && adoptions.isEmpty() -> {
            ErrorRetryView(message = errorMessage, onRetry = onRetry)
        }
        adoptions.isEmpty() -> {
            EmptyStateView(message = "No hay solicitudes de adopción recibidas.")
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = adoptions, key = { it.id }) { adoption ->
                    IncomingAdoptionCard(
                        adoption = adoption,
                        highlighted = adoption.id == highlightedAdoptionId,
                        actionsEnabled = actionsEnabled,
                        onApprove = { onApprove(adoption) },
                        onReject = { onReject(adoption) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelterPublicationsTab(
    pets: List<com.upchiapas.kt_template.domain.model.Pet>,
    errorMessage: String?,
    onRetry: () -> Unit,
) {
    when {
        errorMessage != null && pets.isEmpty() -> {
            ErrorRetryView(message = errorMessage, onRetry = onRetry)
        }
        pets.isEmpty() -> {
            EmptyStateView(
                message = "Aún no hay mascotas publicadas. Usa + para publicar una en adopción.",
            )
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
                    )
                }
            }
        }
    }
}

@Composable
private fun EvaluateAdoptionDialog(
    petName: String,
    approve: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (notes: String) -> Unit,
) {
    var notes by remember { mutableStateOf("") }
    val title = if (approve) "Aprobar solicitud" else "Rechazar solicitud"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (approve) {
                        "Confirma la adopción de $petName. Puedes dejar observaciones para el solicitante."
                    } else {
                        "Confirma el rechazo de la solicitud de $petName e indica el motivo."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observaciones") },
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
                onClick = { onConfirm(notes) },
                enabled = !isSubmitting,
            ) {
                Text(if (approve) "Aprobar" else "Rechazar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancelar")
            }
        },
    )
}
