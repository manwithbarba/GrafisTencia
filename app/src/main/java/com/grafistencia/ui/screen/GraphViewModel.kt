package com.grafistencia.ui.screen

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grafistencia.domain.model.*
import com.grafistencia.domain.usecase.*
import com.grafistencia.ui.graph.engine.ForceDirectedEngine
import com.grafistencia.ui.graph.model.GraphEdge
import com.grafistencia.ui.graph.model.GraphNode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Knowledge Graph screen.
 */
data class GraphUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val nodes: List<GraphNode> = emptyList(),
    val edges: List<GraphEdge> = emptyList(),
    val selectedNode: GraphNode? = null,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val antibioticStatuses: List<AntibioticStatus> = emptyList(),
    val synergies: List<SynergyRecommendation> = emptyList(),
    val resistanceProfile: GetResistanceProfileUseCase.ResistanceProfile? = null,
    val activeFilters: Set<NodeType> = NodeType.entries.toSet(),
    val showLegend: Boolean = false,
    val showSynergyPanel: Boolean = false
)

/**
 * ViewModel for the Knowledge Graph Explorer.
 */
@HiltViewModel
class GraphViewModel @Inject constructor(
    private val getGraphDataUseCase: GetGraphDataUseCase,
    private val getImpactedAntibioticsUseCase: GetImpactedAntibioticsUseCase,
    private val getResistanceProfileUseCase: GetResistanceProfileUseCase,
    private val searchNodesUseCase: SearchNodesUseCase,
    private val getSynergiesUseCase: GetSynergiesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GraphUiState())
    val uiState: StateFlow<GraphUiState> = _uiState.asStateFlow()

    val engine = ForceDirectedEngine()

    private var graphData: GraphData? = null

    init {
        loadGraph()
    }

    private fun loadGraph() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }

                val data = getGraphDataUseCase()
                graphData = data

                val nodes = buildVisualNodes(data)
                val edges = buildVisualEdges(data)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        nodes = nodes,
                        edges = edges
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar datos: ${e.message}"
                    )
                }
            }
        }
    }

    fun onNodeTapped(node: GraphNode) {
        viewModelScope.launch {
            // Reset state and hide everything first
            _uiState.value.nodes.forEach {
                it.isSelected = false
                it.isHighlighted = false
                it.isVisible = false
                it.resistanceState = ResistanceState.UNKNOWN
            }
            _uiState.value.edges.forEach {
                it.isHighlighted = false
                it.isVisible = false
            }

            node.isSelected = true
            node.isVisible = true

            when (node.nodeType) {
                NodeType.MECHANISM -> handleMechanismSelected(node)
                NodeType.PATHOGEN -> handlePathogenSelected(node)
                NodeType.ANTIBIOTIC -> handleAntibioticSelected(node)
            }

            engine.wake()

            _uiState.update {
                it.copy(selectedNode = node)
            }
        }
    }

    private suspend fun handleMechanismSelected(node: GraphNode) {
        val statuses = getImpactedAntibioticsUseCase(node.id)
        val nodesMap = _uiState.value.nodes.associateBy { it.id }

        statuses.forEach { status ->
            nodesMap[status.antibiotic.id]?.apply {
                isVisible = true
                isHighlighted = true
                resistanceState = status.state
            }
        }

        _uiState.value.edges.forEach { edge ->
            if (edge.sourceId == node.id || edge.targetId == node.id) {
                edge.isVisible = true
                edge.isHighlighted = true
                // Also make the other end visible (though in this case it's usually mechanism -> antibiotic)
                nodesMap[edge.sourceId]?.isVisible = true
                nodesMap[edge.targetId]?.isVisible = true
            }
        }

        val synergies = getSynergiesUseCase(listOf(node.id))

        _uiState.update {
            it.copy(
                antibioticStatuses = statuses,
                synergies = synergies,
                showSynergyPanel = synergies.isNotEmpty()
            )
        }
    }

    private suspend fun handlePathogenSelected(node: GraphNode) {
        val profile = getResistanceProfileUseCase(node.id)
        val nodesMap = _uiState.value.nodes.associateBy { it.id }

        // Pathogens show their mechanisms and the impacted antibiotics
        profile.mechanisms.forEach { mechanism ->
            nodesMap[mechanism.id]?.apply {
                isVisible = true
                isHighlighted = true
            }
        }

        profile.antibioticStatuses.forEach { status ->
            nodesMap[status.antibiotic.id]?.apply {
                isVisible = true
                isHighlighted = true
                resistanceState = status.state
            }
        }

        _uiState.value.edges.forEach { edge ->
            val isFromPathogen = edge.sourceId == node.id || edge.targetId == node.id
            val isRelevantMech = profile.mechanisms.any { it.id == edge.sourceId || it.id == edge.targetId }
            val isRelevantAbx = profile.antibioticStatuses.any {
                it.antibiotic.id == edge.sourceId || it.antibiotic.id == edge.targetId
            }
            
            if (isFromPathogen || isRelevantMech || isRelevantAbx) {
                // To keep it clean, only show edges connecting visible nodes
                val sourceVisible = nodesMap[edge.sourceId]?.isVisible == true
                val targetVisible = nodesMap[edge.targetId]?.isVisible == true
                if (sourceVisible && targetVisible) {
                    edge.isVisible = true
                    edge.isHighlighted = true
                }
            }
        }

        val mechIds = profile.mechanisms.map { it.id }
        val synergies = getSynergiesUseCase(mechIds)

        _uiState.update {
            it.copy(
                resistanceProfile = profile,
                antibioticStatuses = profile.antibioticStatuses,
                synergies = synergies,
                showSynergyPanel = synergies.isNotEmpty()
            )
        }
    }

    private fun handleAntibioticSelected(node: GraphNode) {
        val nodesMap = _uiState.value.nodes.associateBy { it.id }

        _uiState.value.edges.forEach { edge ->
            if (edge.targetId == node.id || edge.sourceId == node.id) {
                edge.isVisible = true
                edge.isHighlighted = true
                nodesMap[edge.sourceId]?.apply {
                    isVisible = true
                    isHighlighted = true
                }
                nodesMap[edge.targetId]?.apply {
                    isVisible = true
                    isHighlighted = true
                }
            }
        }
    }

    fun clearSelection() {
        _uiState.value.nodes.forEach {
            it.isSelected = false
            it.isHighlighted = false
            it.isVisible = true // Show everything again
            it.resistanceState = ResistanceState.UNKNOWN
        }
        _uiState.value.edges.forEach {
            it.isHighlighted = false
            it.isVisible = true // Show everything again
        }

        engine.wake()

        _uiState.update {
            it.copy(
                selectedNode = null,
                antibioticStatuses = emptyList(),
                synergies = emptyList(),
                resistanceProfile = null,
                showSynergyPanel = false
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        val results = searchNodesUseCase(query)
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchResults = results
            )
        }
    }

    fun onSearchResultSelected(result: SearchResult) {
        val node = _uiState.value.nodes.find { it.id == result.id }
        if (node != null) {
            onNodeTapped(node)
        }
        _uiState.update {
            it.copy(searchQuery = "", searchResults = emptyList())
        }
    }

    fun toggleFilter(nodeType: NodeType) {
        _uiState.update { state ->
            val newFilters = state.activeFilters.toMutableSet()
            if (newFilters.contains(nodeType)) {
                newFilters.remove(nodeType)
            } else {
                newFilters.add(nodeType)
            }
            state.copy(activeFilters = newFilters)
        }
    }

    fun toggleLegend() {
        _uiState.update { it.copy(showLegend = !it.showLegend) }
    }

    fun dismissSynergyPanel() {
        _uiState.update { it.copy(showSynergyPanel = false) }
    }

    private fun buildVisualNodes(data: GraphData): List<GraphNode> {
        val nodes = mutableListOf<GraphNode>()

        data.pathogens.forEach { p ->
            nodes.add(
                GraphNode(
                    id = p.id,
                    label = p.name,
                    nodeType = NodeType.PATHOGEN,
                    radius = 34f
                )
            )
        }

        data.mechanisms.forEach { m ->
            nodes.add(
                GraphNode(
                    id = m.id,
                    label = m.name,
                    nodeType = NodeType.MECHANISM,
                    radius = 28f
                )
            )
        }

        data.antibiotics.forEach { a ->
            nodes.add(
                GraphNode(
                    id = a.id,
                    label = a.name,
                    nodeType = NodeType.ANTIBIOTIC,
                    radius = 22f
                )
            )
        }

        return nodes
    }

    private fun buildVisualEdges(data: GraphData): List<GraphEdge> {
        return data.relations.map { relation ->
            GraphEdge(
                sourceId = relation.sourceId,
                targetId = relation.targetId,
                relationType = relation.type
            )
        }
    }
}
