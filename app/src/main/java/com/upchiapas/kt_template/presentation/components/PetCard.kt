package com.upchiapas.kt_template.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetStatus

@Composable
fun PetCard(
    pet: Pet,
    onMedicalCardClick: (String) -> Unit,
    onReportLostClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRequestAdoptionClick: ((String) -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    showOwnerActions: Boolean = true,
    showPublisher: Boolean = false,
    showOwnerName: Boolean = false,
) {
    Card(
        onClick = { onMedicalCardClick(pet.id) },
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = pet.photoUrl,
                    contentDescription = pet.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${pet.species.name} • ${pet.breed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${pet.ageMonths} meses",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    StatusBadge(status = pet.status)

                    if (showPublisher) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Publicado por: ${pet.ownerName?.takeIf { it.isNotBlank() } ?: "Refugio autorizado"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    if (showOwnerName) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dueño: ${pet.ownerName?.takeIf { it.isNotBlank() } ?: "Propietario registrado"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                if (onDeleteClick != null) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar mascota",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            if (pet.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pet.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                )
            }

            if (showOwnerActions || onRequestAdoptionClick != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (showOwnerActions) {
                    OutlinedButton(
                        onClick = { onMedicalCardClick(pet.id) },
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MedicalInformation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cartilla Médica", style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = { onReportLostClick(pet.id) },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reportar Extravío", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (onRequestAdoptionClick != null) {
                    Button(onClick = { onRequestAdoptionClick(pet.id) }) {
                        Icon(
                            imageVector = Icons.Outlined.VolunteerActivism,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Solicitar Adopción", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            }
        }
    }
}

@Composable
fun StatusBadge(status: PetStatus) {
    val (text, containerColor, labelColor) = when (status) {
        PetStatus.DISPONIBLE_ADOPCION -> Triple(
            "En Adopción",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        PetStatus.CON_DUENO -> Triple(
            "Con Dueño",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
        PetStatus.EXTRAVIADA -> Triple(
            "Extraviada",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
    }

    AssistChip(
        onClick = {},
        label = { Text(text = text, style = MaterialTheme.typography.labelSmall, color = labelColor) },
        colors = AssistChipDefaults.assistChipColors(containerColor = containerColor),
    )
}
