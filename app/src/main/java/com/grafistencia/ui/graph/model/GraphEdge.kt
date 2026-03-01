package com.grafistencia.ui.graph.model

import com.grafistencia.domain.model.RelationType

/**
 * Visual representation of an edge (relationship) in the force-directed graph.
 */
data class GraphEdge(
    val sourceId: String,
    val targetId: String,
    val relationType: RelationType,
    var isHighlighted: Boolean = false,
    var isVisible: Boolean = true,
    var alpha: Float = 0.6f
)
