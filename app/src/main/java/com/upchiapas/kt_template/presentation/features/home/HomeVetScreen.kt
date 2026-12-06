package com.upchiapas.kt_template.presentation.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.ContactSupport
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
                        onClick = {
                            viewModel.logout(onLogout)
                        },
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bienvenido, Veterinario/Refugio",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Gestiona fichas médicas, refugios y alertas sanitarias.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onNavigateToPets,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(imageVector = Icons.Outlined.Pets, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Gestión de Mascotas")
            }

            Button(
                onClick = onNavigateToAdoptions,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(imageVector = Icons.Outlined.VolunteerActivism, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Solicitudes de Adopción")
            }

            Button(
                onClick = onNavigateToRadar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(imageVector = Icons.Outlined.Radar, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Radar de Extravíos")
            }

            OutlinedButton(
                onClick = onNavigateToContact,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(imageVector = Icons.AutoMirrored.Outlined.ContactSupport, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Soporte / Contáctanos")
            }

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
