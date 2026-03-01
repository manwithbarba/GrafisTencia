package com.grafistencia.domain.model

/**
 * Represents a search result from the search across the knowledge graph.
 *
 * @property id Entity ID
 * @property name Display name
 * @property nodeType Type of node (PATHOGEN, MECHANISM, ANTIBIOTIC)
 * @property matchScore Relevance score for ranking (0.0 to 1.0)
 */
data class SearchResult(
    val id: String,
    val name: String,
    val nodeType: NodeType,
    val matchScore: Float = 1.0f
)
