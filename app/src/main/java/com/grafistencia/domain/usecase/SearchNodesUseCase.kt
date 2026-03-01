package com.grafistencia.domain.usecase

import com.grafistencia.domain.model.SearchResult
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject

/**
 * Searches the knowledge graph by name or SNOMED CT ID.
 * Supports partial matching and ranking by relevance.
 */
class SearchNodesUseCase @Inject constructor(
    private val repository: GraphRepository
) {
    operator fun invoke(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        return repository.searchNodes(query.trim())
    }
}
