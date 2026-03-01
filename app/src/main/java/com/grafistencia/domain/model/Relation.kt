package com.grafistencia.domain.model

/**
 * Represents a directed relationship (edge) between two nodes in the knowledge graph.
 *
 * @property sourceId ID of the source node (e.g., mechanism or pathogen)
 * @property targetId ID of the target node (e.g., antibiotic or mechanism)
 * @property type Semantic type of the relationship
 * @property evidenceLevel Clinical evidence backing this relation
 * @property notes Optional clinical notes or references
 */
data class Relation(
    val sourceId: String,
    val targetId: String,
    val type: RelationType,
    val evidenceLevel: EvidenceLevel = EvidenceLevel.GUIDELINE,
    val notes: String = ""
)
