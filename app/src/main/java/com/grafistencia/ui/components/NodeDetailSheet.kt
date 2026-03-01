package com.grafistencia.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grafistencia.domain.model.AntibioticStatus
import com.grafistencia.domain.model.NodeType
import com.grafistencia.domain.model.ResistanceState
import com.grafistencia.ui.graph.model.GraphNode
import com.grafistencia.ui.theme.*

/**
 * Bottom sheet showing detailed information about the selected node.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeDetailSheet(
    node: GraphNode,
    antibioticStatuses: List<AntibioticStatus>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = node.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val typeColor = when (node.nodeType) {
                    NodeType.PATHOGEN -> PathogenPurple
                    NodeType.MECHANISM -> MechanismOrange
                    NodeType.ANTIBIOTIC -> AntibioticTeal
                }
                val typeLabel = when (node.nodeType) {
                    NodeType.PATHOGEN -> "🦠 Patógeno"
                    NodeType.MECHANISM -> "🛡️ Mecanismo"
                    NodeType.ANTIBIOTIC -> "💊 Antibiótico"
                }

                SuggestionChip(
                    onClick = {},
                    label = { Text(typeLabel) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = typeColor.copy(alpha = 0.15f),
                        labelColor = typeColor
                    ),
                    border = null
                )
            }

            // Divider
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )

            // Impacted Antibiotics
            if (antibioticStatuses.isNotEmpty()) {
                Text(
                    text = "Impacto en Antibióticos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))

                antibioticStatuses.forEach { status ->
                    AntibioticStatusRow(status)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun AntibioticStatusRow(status: AntibioticStatus) {
    val (stateColor, stateIcon, stateLabel) = when (status.state) {
        ResistanceState.HYDROLYZED -> Triple(ResistanceRed, "🔴", "HIDROLIZADO")
        ResistanceState.ACTIVE -> Triple(ActiveGreen, "🟢", "ACTIVO")
        ResistanceState.POTENTIAL_SYNERGY -> Triple(SynergyAmber, "🟡", "SINERGIA")
        ResistanceState.PARTIAL -> Triple(PartialOrange, "🟠", "PARCIAL")
        ResistanceState.UNKNOWN -> Triple(UnknownGray, "⚪", "DESCONOCIDO")
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = stateColor.copy(alpha = 0.08f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = stateIcon, fontSize = 16.sp)
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status.antibiotic.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = status.antibiotic.family.name.replace("_", " "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        stateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = stateColor.copy(alpha = 0.2f),
                    labelColor = stateColor
                ),
                border = null
            )
        }
    }
}
