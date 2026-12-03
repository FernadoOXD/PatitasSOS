package com.upchiapas.kt_template.presentation.features.radar

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.upchiapas.kt_template.domain.model.LostAlert
import com.upchiapas.kt_template.presentation.components.EmptyStateView
import com.upchiapas.kt_template.presentation.components.ErrorRetryView
import com.upchiapas.kt_template.presentation.components.LoadingView
import com.upchiapas.kt_template.presentation.components.PermissionHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadarListScreen(
    onNavigateToAlertDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RadarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSosDialog by remember { mutableStateOf(false) }
    var requestLocationPermission by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSosSuccess) {
        if (uiState.isSosSuccess) {
            showSosDialog = false
            viewModel.resetSosState()
        }
    }

    if (requestLocationPermission) {
        PermissionHandler(
            permission = Manifest.permission.ACCESS_FINE_LOCATION,
            rationaleTitle = "Permiso de Ubicación Requerido",
            rationaleMessage = "Para fijar el punto GPS del extravío es necesario acceder a la ubicación del dispositivo.",
            onPermissionGranted = {
                requestLocationPermission = false
                viewModel.fetchGpsLocation()
            },
            onPermissionDenied = {
                requestLocationPermission = false
            },
        )
    }

    if (showSosDialog) {
        CreateSosAlertDialog(
            uiState = uiState,
            onRequestGps = { requestLocationPermission = true },
            onDismiss = {
                showSosDialog = false
                viewModel.resetSosState()
            },
            onSubmitSos = { petId, reference ->
                viewModel.createSosAlert(petId, reference)
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Radar de Extravíos SOS") },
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
            ExtendedFloatingActionButton(
                onClick = { showSosDialog = true },
                icon = { Icon(Icons.Outlined.Warning, contentDescription = null) },
                text = { Text("Alerta SOS") },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            uiState.errorMessage != null -> {
                ErrorRetryView(
                    message = uiState.errorMessage ?: "Error al cargar el radar de extravíos",
                    onRetry = { viewModel.loadActiveAlerts() },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            uiState.alerts.isEmpty() -> {
                EmptyStateView(
                    message = "No hay alertas de extravío activas en este momento.",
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
                        items = uiState.alerts,
                        key = { it.id },
                    ) { alert ->
                        LostAlertCard(
                            alert = alert,
                            onClick = { onNavigateToAlertDetail(alert.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LostAlertCard(
    alert: LostAlert,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = alert.petPhotoUrl,
                contentDescription = alert.petName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = alert.petName,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text("SOS ACTIVA", style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            labelColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                    )
                }

                Text(
                    text = "Especie: ${alert.petSpecies}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = alert.lastSeenReference,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                    )
                }

                Text(
                    text = "Avistamientos reportados: ${alert.sightingsCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Ver detalle",
            )
        }
    }
}

@Composable
fun CreateSosAlertDialog(
    uiState: RadarUiState,
    onRequestGps: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitSos: (petId: String, reference: String) -> Unit,
) {
    var selectedPetId by remember { mutableStateOf(uiState.myPets.firstOrNull()?.id ?: "") }
    var referenceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Emitir Alerta SOS de Extravío") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (uiState.sosError != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = uiState.sosError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text("1. Selecciona la mascota extraviada:", style = MaterialTheme.typography.labelMedium)
                if (uiState.myPets.isEmpty()) {
                    Text(
                        text = "No tienes mascotas registradas. Registra una mascota antes de emitir una alerta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    Column {
                        uiState.myPets.forEach { pet ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = (selectedPetId == pet.id),
                                        onClick = { selectedPetId = pet.id },
                                        role = Role.RadioButton,
                                    )
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = (selectedPetId == pet.id),
                                    onClick = null,
                                )
                                Text(
                                    text = "${pet.name} (${pet.species.name})",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("2. Ubicación GPS Actual:", style = MaterialTheme.typography.labelMedium)
                val point = uiState.currentGeoPoint
                if (point != null) {
                    Text(
                        text = "Lat: ${"%.5f".format(point.latitude)}, Lng: ${"%.5f".format(point.longitude)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    OutlinedButton(
                        onClick = onRequestGps,
                        enabled = !uiState.isFetchingLocation,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        if (uiState.isFetchingLocation) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Icon(imageVector = Icons.Outlined.MyLocation, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Capturar GPS Actual")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = referenceText,
                    onValueChange = { referenceText = it },
                    label = { Text("Referencia del último lugar visto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitSos(selectedPetId, referenceText) },
                enabled = !uiState.isCreatingSos && selectedPetId.isNotBlank() && uiState.currentGeoPoint != null,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            ) {
                if (uiState.isCreatingSos) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onError, modifier = Modifier.size(20.dp))
                } else {
                    Text("Publicar SOS")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}
