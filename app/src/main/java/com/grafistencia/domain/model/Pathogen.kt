package com.grafistencia.domain.model

/**
 * Represents a bacterial or fungal pathogen in the knowledge graph.
 *
 * @property id Unique identifier (e.g., "path_paeruginosa")
 * @property name Display name (e.g., "Pseudomonas aeruginosa")
 * @property gramType Gram stain classification
 * @property description Clinical context or notes
 */
data class Pathogen(
    val id: String,
    val name: String,
    val gramType: GramType,
    val description: String = ""
)
