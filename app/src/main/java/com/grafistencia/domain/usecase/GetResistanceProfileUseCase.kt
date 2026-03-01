package com.grafistencia.domain.usecase

import com.grafistencia.domain.model.AntibioticStatus
import com.grafistencia.domain.model.Mechanism
import com.grafistencia.domain.model.RelationType
import com.grafistencia.domain.model.ResistanceState
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject

/**
 * Given a pathogen, builds the complete resistance profile:
 * - Which mechanisms does the pathogen express?
 * - For each mechanism, which antibiotics are affected?
 *
 * This aggregates across all mechanisms to produce a unified therapeutic landscape.
 */
class GetResistanceProfileUseCase @Inject constructor(
    private val repository: GraphRepository
) {
    data class ResistanceProfile(
        val mechanisms: List<Mechanism>,
        val antibioticStatuses: List<AntibioticStatus>
    )

    suspend operator fun invoke(pathogenId: String): ResistanceProfile {
        val graphData = repository.getGraphData()
        val pathogenRelations = repository.getRelationsForPathogen(pathogenId)
        val antibioticsMap = graphData.antibiotics.associateBy { it.id }
        val mechanismsMap = graphData.mechanisms.associateBy { it.id }

        // Find all mechanisms expressed by this pathogen
        val expressedMechanismIds = pathogenRelations
            .filter { it.type == RelationType.EXPRESSES }
            .map { it.targetId }

        val expressedMechanisms = expressedMechanismIds.mapNotNull { mechanismsMap[it] }

        // For each mechanism, get impacted antibiotics
        val allStatuses = mutableMapOf<String, AntibioticStatus>()

        for (mechId in expressedMechanismIds) {
            val mechanism = mechanismsMap[mechId] ?: continue
            val mechRelations = repository.getRelationsForMechanism(mechId)

            for (relation in mechRelations) {
                val antibiotic = antibioticsMap[relation.targetId] ?: continue
                val newState = when (relation.type) {
                    RelationType.HYDROLYZES -> ResistanceState.HYDROLYZED
                    RelationType.RETAINS_ACTIVITY -> ResistanceState.ACTIVE
                    RelationType.SYNERGY -> ResistanceState.POTENTIAL_SYNERGY
                    RelationType.PARTIAL_ACTIVITY -> ResistanceState.PARTIAL
                    else -> ResistanceState.UNKNOWN
                }

                val existing = allStatuses[antibiotic.id]
                // Worst-case precedence: HYDROLYZED > PARTIAL > UNKNOWN > SYNERGY > ACTIVE
                if (existing == null || newState.ordinal < existing.state.ordinal) {
                    allStatuses[antibiotic.id] = AntibioticStatus(
                        antibiotic = antibiotic,
                        state = newState,
                        causedByMechanism = mechanism
                    )
                }
            }
        }

        // Include intrinsic resistances from pathogen directly
        pathogenRelations
            .filter { it.type == RelationType.INTRINSIC_RESISTANCE }
            .forEach { relation ->
                val antibiotic = antibioticsMap[relation.targetId] ?: return@forEach
                allStatuses[antibiotic.id] = AntibioticStatus(
                    antibiotic = antibiotic,
                    state = ResistanceState.HYDROLYZED,
                    causedByMechanism = null
                )
            }

        return ResistanceProfile(
            mechanisms = expressedMechanisms,
            antibioticStatuses = allStatuses.values.toList()
        )
    }
}
