package com.grafistencia.domain.model

/**
 * Aggregate container for the entire knowledge graph data.
 * This is the complete dataset loaded from the local data source.
 */
data class GraphData(
    val pathogens: List<Pathogen>,
    val mechanisms: List<Mechanism>,
    val antibiotics: List<Antibiotic>,
    val relations: List<Relation>
)
