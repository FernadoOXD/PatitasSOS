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
import androidx.compose.material.icons.outlined.Pets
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
fun HomeOwnerScreen(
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
                title = { Text("Panel Dueño / Adoptante") },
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
                badgeText = "Dueño / Adoptante",
                title = "Bienvenido a Patitas SOS",
                subtitle = "Cuida a tus mascotas, explora adopciones responsables y colabora en el radar comunitario.",
                badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            HomeActionCard(
                title = "Mis Mascotas y Cartilla Médica",
                description = "Consulta tus mascotas, su cartilla médica offline con audio y activa alertas SOS.",
                icon = Icons.Outlined.Pets,
                onClick = onNavigateToPets,
            )

            HomeActionCard(
                title = "Explorar Adopciones",
                description = "Explora mascotas disponibles en adopción y revisa el estado de tus solicitudes.",
                icon = Icons.Outlined.VolunteerActivism,
                onClick = onNavigateToAdoptions,
            )

            HomeActionCard(
                title = "Radar de Extravíos SOS",
                description = "Revisa alertas activas cercanas y reporta avistamientos con cámara y GPS.",
                icon = Icons.Outlined.Radar,
                onClick = onNavigateToRadar,
            )

            HomeActionCard(
                title = "Mi Perfil y Contáctame",
                description = "Soporte API, contacto por correo, llamada o WhatsApp y gestión de sesión.",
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
