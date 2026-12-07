package com.upchiapas.kt_template.presentation.features.pets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(
                        items = uiState.pets,
                        key = { it.id },
                    ) { pet ->
                        PetCard(
                            pet = pet,
                            onMedicalCardClick = onNavigateToMedicalCard,
                            onReportLostClick = onNavigateToReportLost,
                        )
                    }
                }
            }
        }
    }
}
