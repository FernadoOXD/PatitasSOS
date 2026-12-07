package com.upchiapas.kt_template.presentation.features.pets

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.presentation.components.EmptyStateView
import com.upchiapas.kt_template.presentation.components.ErrorRetryView
import com.upchiapas.kt_template.presentation.components.LoadingView
import com.upchiapas.kt_template.presentation.components.PetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPetsScreen(
    onNavigateToCreatePet: () -> Unit,
    onNavigateToMedicalCard: (String) -> Unit,
    onNavigateToReportLost: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: PetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVet = uiState.currentUserRole == UserRole.VETERINARIO_REFUGIO
    var searchQuery by remember { mutableStateOf("") }
    var petPendingDeletion by remember { mutableStateOf<Pet?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.deleteError) {
        val message = uiState.deleteError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearDeleteError()
    }

    petPendingDeletion?.let { pet ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) petPendingDeletion = null },
            title = { Text("Eliminar mascota") },
            text = {
                Text("¿Eliminar a ${pet.name}? Se borrarán también su cartilla médica y alertas asociadas.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePet(pet.id)
                        petPendingDeletion = null
                    },
                    enabled = !uiState.isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { petPendingDeletion = null },
                    enabled = !uiState.isDeleting,
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
    val filteredPets = remember(uiState.pets, searchQuery, isVet) {
        if (!isVet || searchQuery.isBlank()) {
            uiState.pets
        } else {
            val query = searchQuery.trim()
            uiState.pets.filter { pet ->
                pet.name.contains(query, ignoreCase = true) ||
                    (pet.ownerName?.contains(query, ignoreCase = true) == true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isVet) "Pacientes Registrados" else "Mis Mascotas") },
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
            FloatingActionButton(onClick = onNavigateToCreatePet) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Registrar Mascota")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            uiState.errorMessage != null -> {
                ErrorRetryView(
                    message = uiState.errorMessage ?: "Error al cargar las mascotas",
                    onRetry = { viewModel.loadMyPets() },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            uiState.pets.isEmpty() -> {
                EmptyStateView(
                    message = if (isVet) {
                        "No hay pacientes registrados todavía."
                    } else {
                        "No tienes mascotas registradas todavía. ¡Haz clic en el botón '+' para agregar una!"
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isVet) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Buscar paciente o dueño") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Limpiar búsqueda",
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }

                    if (filteredPets.isEmpty()) {
                        EmptyStateView(
                            message = "No se encontraron pacientes que coincidan con \"$searchQuery\".",
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(
                                items = filteredPets,
                                key = { it.id },
                            ) { pet ->
                                PetCard(
                                    pet = pet,
                                    onMedicalCardClick = onNavigateToMedicalCard,
                                    onReportLostClick = onNavigateToReportLost,
                                    onDeleteClick = if (pet.ownerId == uiState.currentUserId) {
                                        { petPendingDeletion = pet }
                                    } else {
                                        null
                                    },
                                    showOwnerName = isVet,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
