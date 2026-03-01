package com.grafistencia.domain.usecase

import com.grafistencia.domain.model.SynergyRecommendation
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject

/**
 * Identifies potential synergistic drug combinations for a set of active resistance mechanisms.
 *
 * Example: For a pathogen producing both KPC and MBL, this use case might suggest
 * Ceftazidime-Avibactam + Aztreonam (CZA + ATM), since CZA covers KPC and
 * Aztreonam is stable against MBL while protected by Avibactam from KPC.
 */
class GetSynergiesUseCase @Inject constructor(
    private val repository: GraphRepository
) {
    operator fun invoke(mechanismIds: List<String>): List<SynergyRecommendation> {
        if (mechanismIds.isEmpty()) return emptyList()
        return repository.getSynergies(mechanismIds)
    }
}
