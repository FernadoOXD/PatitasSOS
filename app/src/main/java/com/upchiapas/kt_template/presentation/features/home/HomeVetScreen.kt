package com.upchiapas.kt_template.presentation.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.ContactSupport
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.upchiapas.kt_template.presentation.components.NotificationPermissionRequester

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeVetScreen(
    onNavigateToPets: () -> Unit,
    onNavigateToAdoptions: () -> Unit,
    onNavigateToRadar: () -> Unit,
    onNavigateToContact: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Veterinario / Refugio") },
                actions = {
                    IconButton(
                        onClick = { viewModel.logout(onLogout) },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        NotificationPermissionRequester()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HomeRoleHeaderCard(
                badgeText = "Clínica Veterinaria / Refugio",
                title = "Gestión Operativa y Clínica",
                subtitle = "Administra adopciones del refugio, atiende pacientes registrados y supervisa alertas.",
                badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )

            HomeActionCard(
                title = "Gestión de Adopciones (Refugio)",
                description = "Dictamina solicitudes (Aprobar / Rechazar) y publica mascotas en adopción con CameraX.",
                icon = Icons.Outlined.VolunteerActivism,
                onClick = onNavigateToAdoptions,
                accentColor = MaterialTheme.colorScheme.tertiary,
            )

            HomeActionCard(
                title = "Pacientes y Control Clínico",
                description = "Atiende mascotas del refugio o de dueños y registra consultas/vacunas con nota de voz.",
                icon = Icons.Outlined.MedicalServices,
                onClick = onNavigateToPets,
                accentColor = MaterialTheme.colorScheme.primary,
            )

            HomeActionCard(
                title = "Radar Comunitario",
                description = "Supervisa alertas de extravío activas y avistamientos reportados por la comunidad.",
                icon = Icons.Outlined.Radar,
                onClick = onNavigateToRadar,
            )

            HomeActionCard(
                title = "Mi Perfil y Contáctame",
                description = "Soporte API, canales de contacto directo y administración de sesión.",
                icon = Icons.AutoMirrored.Outlined.ContactSupport,
                onClick = onNavigateToContact,
                accentColor = MaterialTheme.colorScheme.secondary,
            )

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = { viewModel.logout(onLogout) },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}
