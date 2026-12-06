package com.upchiapas.kt_template.presentation.features.adoptions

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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus

@Composable
fun AdoptionHistoryCard(
    adoption: AdoptionRequest,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (highlighted) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = adoption.petName ?: "Mascota",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                AdoptionStatusBadge(status = adoption.status)
            }
            val speciesLine = listOfNotNull(adoption.petSpecies, adoption.petBreed)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            if (speciesLine.isNotBlank()) {
                Text(
                    text = speciesLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Vivienda: ${adoption.housingType}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = adoption.motivation,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!adoption.reviewerNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Observaciones del refugio: ${adoption.reviewerNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun IncomingAdoptionCard(
    adoption: AdoptionRequest,
    highlighted: Boolean,
    actionsEnabled: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (highlighted) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!adoption.petPhotoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = adoption.petPhotoUrl,
                        contentDescription = adoption.petName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = adoption.petName ?: "Mascota",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    AdoptionStatusBadge(status = adoption.status)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Solicitante: ${adoption.applicantName ?: "Sin nombre"}",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!adoption.applicantPhone.isNullOrBlank()) {
                Text(
                    text = "Teléfono: ${adoption.applicantPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Vivienda: ${adoption.housingType}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Motivo: ${adoption.motivation}",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!adoption.reviewerNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Observaciones: ${adoption.reviewerNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (adoption.status == AdoptionStatus.PENDIENTE) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        enabled = actionsEnabled,
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Text("Rechazar")
                    }
                    Button(onClick = onApprove, enabled = actionsEnabled) {
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}

@Composable
fun AdoptionStatusBadge(status: AdoptionStatus) {
    val (label, container, content) = when (status) {
        AdoptionStatus.PENDIENTE -> Triple(
            "PENDIENTE",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        AdoptionStatus.APROBADA -> Triple(
            "APROBADA",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        AdoptionStatus.RECHAZADA -> Triple(
            "RECHAZADA",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
    }
    AssistChip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall, color = content) },
        colors = AssistChipDefaults.assistChipColors(containerColor = container),
    )
}
