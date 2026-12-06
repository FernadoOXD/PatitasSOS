package com.upchiapas.kt_template.presentation.features.pets

import android.Manifest
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_template.data.hardware.CameraXCaptureImpl
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.presentation.components.CameraPreviewCapture
import com.upchiapas.kt_template.presentation.components.PermissionHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePetScreen(
    onPetCreated: () -> Unit,
    onNavigateBack: () -> Unit,
    initialStatus: String? = null,
    viewModel: PetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var requestCameraPermission by remember { mutableStateOf(false) }

    LaunchedEffect(initialStatus, uiState.currentUserRole) {
        viewModel.configureInitialStatus(initialStatus)
    }

    LaunchedEffect(uiState.isCreateSuccess) {
        if (uiState.isCreateSuccess) {
            viewModel.resetCreateState()
            onPetCreated()
        }
    }

    if (requestCameraPermission) {
        PermissionHandler(
            permission = Manifest.permission.CAMERA,
            rationaleTitle = "Permiso de Cámara Requerido",
            rationaleMessage = "Para capturar la fotografía de la mascota es necesario otorgar el permiso de cámara.",
            onPermissionGranted = {
                requestCameraPermission = false
                viewModel.capturePhoto()
            },
            onPermissionDenied = {
                requestCameraPermission = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Mascota") },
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
        CreatePetContent(
            uiState = uiState,
            onRequestCamera = { requestCameraPermission = true },
            onStatusSelected = viewModel::selectStatus,
            onSubmitPet = { name, species, breed, ageMonths, description ->
                viewModel.createPet(name, species, breed, ageMonths, description)
            },
            modifier = Modifier.padding(innerPadding),
        )
    }

    CameraPreviewCapture(cameraCaptureImpl = viewModel.cameraCaptureSource as CameraXCaptureImpl)
}

@Composable
fun CreatePetContent(
    uiState: PetsUiState,
    onRequestCamera: () -> Unit,
    onStatusSelected: (PetStatus) -> Unit,
    onSubmitPet: (String, PetSpecies, String, Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var selectedSpecies by remember { mutableStateOf(PetSpecies.PERRO) }
    var breed by remember { mutableStateOf("") }
    var ageMonthsText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (uiState.createError != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = uiState.createError,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Sección de Captura de Fotografía
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val photoFile = uiState.capturedPhotoFile
                if ((photoFile != null) && photoFile.exists()) {
                    val bitmap = remember(photoFile) {
                        BitmapFactory.decodeFile(photoFile.absolutePath)
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Fotografía capturada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Fotografía capturada", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aún no has tomado una foto de la mascota",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onRequestCamera,
                    enabled = !uiState.isCreating,
                ) {
                    Icon(imageVector = Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (photoFile == null) "Tomar Fotografía" else "Volver a Tomar")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la mascota") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isCreating,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Especie:",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PetSpecies.entries.forEach { species ->
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = (selectedSpecies == species),
                            onClick = { selectedSpecies = species },
                            role = Role.RadioButton,
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (selectedSpecies == species),
                        onClick = null,
                    )
                    Text(
                        text = species.name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = breed,
            onValueChange = { breed = it },
            label = { Text("Raza (ej. Mestizo, Poodle)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isCreating,
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = ageMonthsText,
            onValueChange = { ageMonthsText = it.filter { char -> char.isDigit() } },
            label = { Text("Edad en meses (ej. 12)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isCreating,
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (uiState.currentUserRole) {
            UserRole.VETERINARIO_REFUGIO -> {
                Text(
                    text = "Estado de la mascota:",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                    StatusOption(
                        label = "Con dueño",
                        selected = uiState.selectedStatus == PetStatus.CON_DUENO,
                        enabled = !uiState.isCreating,
                        onClick = { onStatusSelected(PetStatus.CON_DUENO) },
                    )
                    StatusOption(
                        label = "Disponible para adopción",
                        selected = uiState.selectedStatus == PetStatus.DISPONIBLE_ADOPCION,
                        enabled = !uiState.isCreating,
                        onClick = { onStatusSelected(PetStatus.DISPONIBLE_ADOPCION) },
                    )
                }
            }
            UserRole.DUENO_ADOPTANTE -> {
                Text(
                    text = "Se registrará como mascota con dueño.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            null -> Unit
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción / Notas sobre la mascota") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isCreating,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val age = ageMonthsText.toIntOrNull() ?: 0
                onSubmitPet(name, selectedSpecies, breed, age, description)
            },
            enabled = !uiState.isCreating && uiState.currentUserRole != null,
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
                Text("Registrar Mascota")
            }
        }
    }
}

@Composable
private fun StatusOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                enabled = enabled,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}
