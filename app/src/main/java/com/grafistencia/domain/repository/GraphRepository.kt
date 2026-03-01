package com.grafistencia.domain.repository

import com.grafistencia.domain.model.GraphData
import com.grafistencia.domain.model.Relation
import com.grafistencia.domain.model.SearchResult
import com.grafistencia.domain.model.SynergyRecommendation

/**
 * Repository interface for accessing the antimicrobial resistance knowledge graph.
 * Implementations may source data from local JSON, Room database, or remote APIs.
 *
 * This interface belongs to the Domain layer and has NO Android dependencies.
 */
interface GraphRepository {

    /** Loads the complete knowledge graph data. */
    suspend fun getGraphData(): GraphData

    /** Returns all relations where the given mechanism is the source. */
    fun getRelationsForMechanism(mechanismId: String): List<Relation>

    /** Returns all relations where the given pathogen is the source. */
    fun getRelationsForPathogen(pathogenId: String): List<Relation>

    /** Searches nodes by name or SNOMED ID, returning ranked results. */
    fun searchNodes(query: String): List<SearchResult>

    /** Identifies synergistic drug combinations for a set of active resistance mechanisms. */
    fun getSynergies(mechanismIds: List<String>): List<SynergyRecommendation>
}
