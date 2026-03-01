package com.grafistencia.data.repository

import com.grafistencia.data.datasource.LocalDataSource
import com.grafistencia.data.mapper.DtoMapper
import com.grafistencia.domain.model.*
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete implementation of [GraphRepository].
 */
@Singleton
class GraphRepositoryImpl @Inject constructor(
    private val localDataSource: LocalDataSource
) : GraphRepository {

    private var graphData: GraphData? = null
    private var synergies: List<SynergyRecommendation> = emptyList()

    override suspend fun getGraphData(): GraphData {
        return graphData ?: loadData()
    }

    override fun getRelationsForMechanism(mechanismId: String): List<Relation> {
        return graphData?.relations
            ?.filter { it.sourceId == mechanismId }
            ?: emptyList()
    }

    override fun getRelationsForPathogen(pathogenId: String): List<Relation> {
        return graphData?.relations
            ?.filter { it.sourceId == pathogenId }
            ?: emptyList()
    }

    override fun searchNodes(query: String): List<SearchResult> {
        val data = graphData ?: return emptyList()
        val normalizedQuery = query.lowercase().trim()
        val results = mutableListOf<SearchResult>()

        data.pathogens.forEach { pathogen ->
            val score = calculateMatchScore(normalizedQuery, pathogen.name)
            if (score > 0f) {
                results.add(
                    SearchResult(
                        id = pathogen.id,
                        name = pathogen.name,
                        nodeType = NodeType.PATHOGEN,
                        matchScore = score
                    )
                )
            }
        }

        data.mechanisms.forEach { mechanism ->
            val score = calculateMatchScore(normalizedQuery, mechanism.name)
            if (score > 0f) {
                results.add(
                    SearchResult(
                        id = mechanism.id,
                        name = mechanism.name,
                        nodeType = NodeType.MECHANISM,
                        matchScore = score
                    )
                )
            }
        }

        data.antibiotics.forEach { antibiotic ->
            val score = calculateMatchScore(normalizedQuery, antibiotic.name)
            if (score > 0f) {
                results.add(
                    SearchResult(
                        id = antibiotic.id,
                        name = antibiotic.name,
                        nodeType = NodeType.ANTIBIOTIC,
                        matchScore = score
                    )
                )
            }
        }

        return results.sortedByDescending { it.matchScore }
    }

    override fun getSynergies(mechanismIds: List<String>): List<SynergyRecommendation> {
        return synergies.filter { synergy ->
            synergy.targetMechanisms.any { it in mechanismIds }
        }
    }

    private suspend fun loadData(): GraphData {
        val dto = localDataSource.getResistomeData()
        val data = DtoMapper.mapResistome(dto)
        graphData = data

        val antibioticsMap = data.antibiotics.associateBy { it.id }
        synergies = DtoMapper.mapSynergies(dto.synergies, antibioticsMap)

        return data
    }

    private fun calculateMatchScore(query: String, name: String): Float {
        val normalizedName = name.lowercase()

        return when {
            normalizedName == query -> 1.0f
            normalizedName.startsWith(query) -> 0.8f
            normalizedName.contains(query) -> 0.5f
            normalizedName.split(" ", "-", "(", ")").any { it.startsWith(query) } -> 0.4f
            else -> 0.0f
        }
    }
}
