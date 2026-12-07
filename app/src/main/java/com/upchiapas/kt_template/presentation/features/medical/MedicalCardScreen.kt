package com.upchiapas.kt_template.presentation.features.medical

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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.presentation.components.AudioPlayerBar
import com.upchiapas.kt_template.presentation.components.EmptyStateView
import com.upchiapas.kt_template.presentation.components.ErrorRetryView
import com.upchiapas.kt_template.presentation.components.LoadingView
import com.upchiapas.kt_template.presentation.components.PermissionHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalCardScreen(
    petId: String,
    onNavigateBack: () -> Unit,
    viewModel: MedicalCardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var requestRecordAudioPermission by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        viewModel.loadRecords(petId)
    }

    if (requestRecordAudioPermission) {
        PermissionHandler(
            permission = Manifest.permission.RECORD_AUDIO,
            rationaleTitle = "Permiso de Micrófono Requerido",
            rationaleMessage = "Para grabar la nota de voz clínica es necesario otorgar el permiso de micrófono.",
            onPermissionGranted = {
                requestRecordAudioPermission = false
                viewModel.startRecording()
            },
            onPermissionDenied = {
                requestRecordAudioPermission = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cartilla Médica Online") },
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.isOfflineCache) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Modo sin conexión: mostrando cartilla sincronizada localmente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            if (petId.isBlank()) {
                ErrorRetryView(
                    message = uiState.errorMessage ?: "Identificador de mascota inválido",
                    onRetry = onNavigateBack,
                )
            } else if (uiState.isLoading) {
                LoadingView()
            } else if (uiState.errorMessage != null && uiState.records.isEmpty() && uiState.createError == null) {
                ErrorRetryView(
                    message = uiState.errorMessage ?: "Error al cargar la cartilla médica",
                    onRetry = { viewModel.loadRecords(petId) },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.currentUserRole == UserRole.VETERINARIO_REFUGIO) {
                        item {
                            NewMedicalRecordForm(
                                uiState = uiState,
                                onRequestAudioPermission = { requestRecordAudioPermission = true },
                                onStopRecording = { viewModel.stopRecording() },
                                onCancelVoiceNote = { viewModel.cancelVoiceNote() },
                                onSubmitRecord = { type, title, diagnosis, nextDoseDate ->
                                    viewModel.createRecord(petId, type, title, diagnosis, nextDoseDate)
                                },
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Historial de Registros Médicos",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (uiState.records.isEmpty()) {
                        item {
                            EmptyStateView(message = "No hay registros médicos cargados para esta mascota.")
                        }
                    } else {
                        items(
                            items = uiState.records,
                            key = { it.id },
                        ) { record ->
                            MedicalRecordItemCard(record = record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalRecordItemCard(record: MedicalRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleSmall,
                )
                RecordTypeBadge(type = record.recordType)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fecha: ${record.createdAt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Atendido por: ${record.vetName?.takeIf { it.isNotBlank() } ?: "Veterinario certificado"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            if (!record.nextDoseDate.isNullOrBlank()) {
                Text(
                    text = "Próxima Dosis / Cita: ${record.nextDoseDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Diagnóstico / Observaciones:",
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = record.diagnosis,
                style = MaterialTheme.typography.bodyMedium,
            )

            if (!record.voiceNoteUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                AudioPlayerBar(audioUrl = record.voiceNoteUrl)
            }
        }
    }
}

@Composable
fun RecordTypeBadge(type: MedicalRecordType) {
    val (label, containerColor, labelColor) = when (type) {
        MedicalRecordType.VACUNA -> Triple(
            "Vacuna",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        MedicalRecordType.CONSULTA -> Triple(
            "Consulta",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
        MedicalRecordType.DESPARASITACION -> Triple(
            "Desparasitación",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }

    AssistChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor) },
        colors = AssistChipDefaults.assistChipColors(containerColor = containerColor),
    )
}

@Composable
fun NewMedicalRecordForm(
    uiState: MedicalCardUiState,
    onRequestAudioPermission: () -> Unit,
    onStopRecording: () -> Unit,
    onCancelVoiceNote: () -> Unit,
    onSubmitRecord: (MedicalRecordType, String, String, String?) -> Unit,
) {
    var selectedType by remember { mutableStateOf(MedicalRecordType.CONSULTA) }
    var title by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var nextDoseDate by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = "Nueva Nota Médica (Sólo Veterinarios)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.createError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = uiState.createError,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(8.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text("Tipo de Registro:", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MedicalRecordType.entries.forEach { type ->
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = (selectedType == type),
                                onClick = { selectedType = type },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = (selectedType == type), onClick = null)
                        Text(
                            text = type.name,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(start = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título de la atención") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isCreating,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = { Text("Diagnóstico / Observaciones") },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isCreating,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = nextDoseDate,
                onValueChange = { nextDoseDate = it },
                label = { Text("Fecha de Próxima Dosis / Refuerzo (Opcional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isCreating,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Sección Grabación Nota de Voz (Máx 30s)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Nota de Voz Clínica (Máx. 30 segundos)",
                        style = MaterialTheme.typography.labelMedium,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.isRecording) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Grabando: ${uiState.recordingElapsedSeconds}s / 30s",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = onStopRecording) {
                                Icon(imageVector = Icons.Outlined.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Detener")
                            }
                        }
                    } else if (uiState.recordedVoiceFile != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Nota grabada (${uiState.recordingElapsedSeconds}s)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            TextButton(onClick = onCancelVoiceNote) {
                                Text("Descartar")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRequestAudioPermission,
                            enabled = !uiState.isCreating,
                        ) {
                            Icon(imageVector = Icons.Outlined.Mic, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Grabar Nota de Voz (30s)")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onSubmitRecord(selectedType, title, diagnosis, nextDoseDate)
                },
                enabled = !uiState.isCreating && !uiState.isRecording,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                if (uiState.isCreating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                } else {
                    Text("Guardar Nota Médica")
                }
            }
        }
    }
}
