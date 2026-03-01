package com.grafistencia.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.grafistencia.ui.components.*
import com.grafistencia.ui.graph.components.GraphCanvas

/**
 * Main screen of GrafisTencia — the Knowledge Graph Explorer.
 *
 * Displays an interactive force-directed graph of pathogens, mechanisms, and antibiotics,
 * with search, filtering, node detail sheets, and synergy recommendations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphScreen(
    viewModel: GraphViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "GrafisTencia",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                subtitle = {
                    Text(
                        text = "Grafo de Resistencia Antimicrobiana",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                actions = {
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filtros"
                        )
                    }
                    IconButton(onClick = { viewModel.toggleLegend() }) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Leyenda"
                        )
                    }
                    IconButton(onClick = { viewModel.clearSelection() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Reiniciar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    // Loading state
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Cargando grafo de resistencia...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                uiState.error != null -> {
                    // Error state
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "❌ ${uiState.error}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                else -> {
                    // Graph canvas (full screen background)
                    val filteredNodes = uiState.nodes.filter {
                        it.nodeType in uiState.activeFilters
                    }
                    val filteredNodeIds = filteredNodes.map { it.id }.toSet()
                    val filteredEdges = uiState.edges.filter {
                        it.sourceId in filteredNodeIds && it.targetId in filteredNodeIds
                    }

                    GraphCanvas(
                        nodes = filteredNodes,
                        edges = filteredEdges,
                        engine = viewModel.engine,
                        onNodeTapped = { node -> viewModel.onNodeTapped(node) },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Search bar overlay (top)
                    GraphSearchBar(
                        query = uiState.searchQuery,
                        results = uiState.searchResults,
                        onQueryChanged = { viewModel.onSearchQueryChanged(it) },
                        onResultSelected = { viewModel.onSearchResultSelected(it) },
                        onClear = { viewModel.onSearchQueryChanged("") },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // Filter chips (below search, visible when toggled)
                    AnimatedVisibility(
                        visible = showFilters,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                            .padding(top = 72.dp)
                    ) {
                        FilterChips(
                            activeFilters = uiState.activeFilters,
                            onToggle = { viewModel.toggleFilter(it) }
                        )
                    }

                    // Legend overlay (top-left)
                    LegendOverlay(
                        isVisible = uiState.showLegend,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 80.dp)
                    )

                    // Synergy panel (bottom)
                    if (uiState.showSynergyPanel) {
                        SynergyPanel(
                            synergies = uiState.synergies,
                            onDismiss = { viewModel.dismissSynergyPanel() },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            // Node detail bottom sheet
            uiState.selectedNode?.let { selectedNode ->
                NodeDetailSheet(
                    node = selectedNode,
                    antibioticStatuses = uiState.antibioticStatuses,
                    onDismiss = { viewModel.clearSelection() }
                )
            }
        }
    }
}

/**
 * Extension composable for TopAppBar with subtitle support.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    title: @Composable () -> Unit,
    subtitle: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    colors: TopAppBarColors
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                title()
                subtitle()
            }
        },
        actions = actions,
        colors = colors
    )
}
