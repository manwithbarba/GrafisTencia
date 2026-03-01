package com.grafistencia.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grafistencia.domain.model.EvidenceLevel
import com.grafistencia.domain.model.SynergyRecommendation
import com.grafistencia.ui.theme.*

/**
 * Panel that displays synergistic drug combination recommendations.
 * Appears when a mechanism/pathogen with known synergies is selected.
 */
@Composable
fun SynergyPanel(
    synergies: List<SynergyRecommendation>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = synergies.isNotEmpty(),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚗️ Sinergias Sugeridas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                synergies.forEach { synergy ->
                    SynergyCard(synergy)
                    Spacer(Modifier.height(8.dp))
                }

                // Clinical disclaimer
                Text(
                    text = "⚠️ Herramienta de apoyo. Prevalece el juicio clínico y las guías institucionales.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SynergyCard(synergy: SynergyRecommendation) {
    val evidenceColor = when (synergy.evidenceLevel) {
        EvidenceLevel.GUIDELINE -> EvidenceGuideline
        EvidenceLevel.CLINICAL_STUDY -> EvidenceClinical
        EvidenceLevel.IN_VITRO -> EvidenceInVitro
        EvidenceLevel.EXPERT_OPINION -> EvidenceExpert
        EvidenceLevel.THEORETICAL -> EvidenceTheoretical
    }

    OutlinedCard(
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Drug combination
            Text(
                text = synergy.drugs.joinToString(" + ") { it.name },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = SynergyAmber
            )

            Spacer(Modifier.height(6.dp))

            // Rationale
            Text(
                text = synergy.rationale,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            // Evidence level chip
            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        "Evidencia: ${synergy.evidenceLevel.name.replace("_", " ")}",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = evidenceColor.copy(alpha = 0.15f),
                    labelColor = evidenceColor
                ),
                border = null
            )
        }
    }
}
