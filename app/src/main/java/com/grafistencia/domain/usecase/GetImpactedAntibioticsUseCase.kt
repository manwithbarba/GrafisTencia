package com.grafistencia.domain.usecase

import com.grafistencia.domain.model.AntibioticStatus
import com.grafistencia.domain.model.RelationType
import com.grafistencia.domain.model.ResistanceState
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject

/**
 * Given a resistance mechanism, determines which antibiotics are hydrolyzed (inactive),
 * which retain activity, and which have synergistic potential.
 *
 * This is the core clinical logic of GrafisTencia: translating microbiological
 * resistance data into actionable therapeutic decisions.
 */
class GetImpactedAntibioticsUseCase @Inject constructor(
    private val repository: GraphRepository
) {
    suspend operator fun invoke(mechanismId: String): List<AntibioticStatus> {
        val graphData = repository.getGraphData()
        val relations = repository.getRelationsForMechanism(mechanismId)
        val mechanism = graphData.mechanisms.find { it.id == mechanismId }
        val antibioticsMap = graphData.antibiotics.associateBy { it.id }

        return relations.mapNotNull { relation ->
            val antibiotic = antibioticsMap[relation.targetId] ?: return@mapNotNull null

            val state = when (relation.type) {
                RelationType.HYDROLYZES -> ResistanceState.HYDROLYZED
                RelationType.RETAINS_ACTIVITY -> ResistanceState.ACTIVE
                RelationType.SYNERGY -> ResistanceState.POTENTIAL_SYNERGY
                RelationType.PARTIAL_ACTIVITY -> ResistanceState.PARTIAL
                else -> ResistanceState.UNKNOWN
            }

            AntibioticStatus(
                antibiotic = antibiotic,
                state = state,
                causedByMechanism = mechanism
            )
        }
    }
}
