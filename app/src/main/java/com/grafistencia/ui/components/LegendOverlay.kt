package com.grafistencia.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grafistencia.ui.theme.*

/**
 * Legend overlay explaining the color coding and node types in the graph.
 */
@Composable
fun LegendOverlay(
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Leyenda",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                Text(
                    "Tipos de Nodo",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LegendItem("🟣", "Patógeno", PathogenPurple)
                LegendItem("🟠", "Mecanismo de Resistencia", MechanismOrange)
                LegendItem("🟢", "Antibiótico", AntibioticTeal)

                Spacer(Modifier.height(4.dp))
                Text(
                    "Estados de Resistencia",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LegendItem("🔴", "Hidrolizado (Inactivo)", ResistanceRed)
                LegendItem("🟢", "Activo (Efectivo)", ActiveGreen)
                LegendItem("🟡", "Sinergia Potencial", SynergyAmber)
                LegendItem("🟠", "Actividad Parcial", PartialOrange)
                LegendItem("⚪", "Desconocido", UnknownGray)
            }
        }
    }
}

@Composable
private fun LegendItem(
    icon: String,
    label: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 1.dp)
    ) {
        Text(text = icon, modifier = Modifier.width(22.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
