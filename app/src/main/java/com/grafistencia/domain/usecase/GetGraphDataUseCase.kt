package com.grafistencia.domain.usecase

import com.grafistencia.domain.model.GraphData
import com.grafistencia.domain.repository.GraphRepository
import javax.inject.Inject

/**
 * Loads the complete knowledge graph for initial rendering.
 */
class GetGraphDataUseCase @Inject constructor(
    private val repository: GraphRepository
) {
    suspend operator fun invoke(): GraphData {
        return repository.getGraphData()
    }
}
