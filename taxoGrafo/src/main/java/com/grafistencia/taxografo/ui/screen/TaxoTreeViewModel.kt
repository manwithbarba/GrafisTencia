package com.grafistencia.taxografo.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grafistencia.taxografo.data.repository.TaxonRepository
import com.grafistencia.taxografo.ui.tree.VisualNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaxoTreeViewModel(private val repository: TaxonRepository) : ViewModel() {

    private val _rootNode = MutableStateFlow<VisualNode?>(null)
    val rootNode: StateFlow<VisualNode?> = _rootNode.asStateFlow()

    init {
        loadTaxonomy()
    }

    private fun loadTaxonomy() {
        viewModelScope.launch {
            // Cargar los datos desde el JSON local
            val taxonomyDb = repository.loadFullTaxonomy()
            
            // Asumimos que el primer elemento es el ROOT (Patógenos de Interés Humano)
            val rootTaxon = taxonomyDb.firstOrNull()
            
            if (rootTaxon != null) {
                // Generar el nodo visual raíz. Inicialmente colapsado.
                _rootNode.value = VisualNode(taxonInfo = rootTaxon, parent = null)
            }
        }
    }

    /**
     * Alterna recursivamente la expansión de un nodo visual
     */
    fun onNodeTapped(node: VisualNode) {
        node.toggle()
        
        // Forzar la recomposición del StateFlow emitiendo una copia nueva (o el mismo con valores mutados)
        // Como VisualNode muta sus propiedades por rendimiento, re-emitimos para que Compose entere.
        _rootNode.value = _rootNode.value?.copy() // Superficial copy for Compose trigger
    }
}
