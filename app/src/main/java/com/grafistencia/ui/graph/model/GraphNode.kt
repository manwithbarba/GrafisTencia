package com.grafistencia.ui.graph.model

import androidx.compose.ui.geometry.Offset
import com.grafistencia.domain.model.NodeType
import com.grafistencia.domain.model.ResistanceState

/**
 * Visual representation of a node in the force-directed graph.
 */
data class GraphNode(
    val id: String,
    val label: String,
    val nodeType: NodeType,
    var position: Offset = Offset.Zero,
    var velocity: Offset = Offset.Zero,
    var radius: Float = 28f,
    var isSelected: Boolean = false,
    var isHighlighted: Boolean = false,
    var isVisible: Boolean = true,
    var resistanceState: ResistanceState = ResistanceState.UNKNOWN,
    var isDragging: Boolean = false
) {
    val mass: Float
        get() = when (nodeType) {
            NodeType.PATHOGEN -> 3.0f
            NodeType.MECHANISM -> 2.0f
            NodeType.ANTIBIOTIC -> 1.5f
        }

    val baseRadius: Float
        get() = when (nodeType) {
            NodeType.PATHOGEN -> 34f
            NodeType.MECHANISM -> 28f
            NodeType.ANTIBIOTIC -> 22f
        }
}
