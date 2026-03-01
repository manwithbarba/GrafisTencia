package com.grafistencia.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.grafistencia.domain.model.NodeType
import com.grafistencia.ui.theme.*

/**
 * Filter chips to toggle visibility of node types in the graph.
 */
@Composable
fun FilterChips(
    activeFilters: Set<NodeType>,
    onToggle: (NodeType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = NodeType.PATHOGEN in activeFilters,
            onClick = { onToggle(NodeType.PATHOGEN) },
            label = { Text("🦠 Patógenos") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = PathogenPurple.copy(alpha = 0.2f),
                selectedLabelColor = PathogenPurple
            )
        )

        FilterChip(
            selected = NodeType.MECHANISM in activeFilters,
            onClick = { onToggle(NodeType.MECHANISM) },
            label = { Text("🛡️ Mecanismos") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MechanismOrange.copy(alpha = 0.2f),
                selectedLabelColor = MechanismOrange
            )
        )

        FilterChip(
            selected = NodeType.ANTIBIOTIC in activeFilters,
            onClick = { onToggle(NodeType.ANTIBIOTIC) },
            label = { Text("💊 Antibióticos") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = AntibioticTeal.copy(alpha = 0.2f),
                selectedLabelColor = AntibioticTeal
            )
        )
    }
}
