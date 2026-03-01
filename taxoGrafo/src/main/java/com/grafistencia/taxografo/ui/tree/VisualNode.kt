package com.grafistencia.taxografo.ui.tree

import com.grafistencia.taxografo.domain.model.TaxonNode

/**
 * Representa un nodo *visual* en el árbol jerárquico, conteniendo no solo
 * los datos biológicos, sino también el estado espacial y de expansión de la UI.
 * 
 * Es fundamental para renderizar el Collapsible Tree.
 */
data class VisualNode(
    val taxonInfo: TaxonNode,
    var x: Float = 0f,
    var y: Float = 0f,
    var isExpanded: Boolean = false,
    val visualChildren: MutableList<VisualNode> = mutableListOf(),
    var parent: VisualNode? = null
) {
    /**
     * Alterna la expansión de los hijos de este nodo.
     * Si no se habían poblado sus hijos visuales, se crean basados en info del dominio.
     */
    fun toggle() {
        if (!isExpanded && visualChildren.isEmpty() && taxonInfo.children.isNotEmpty()) {
            // First time expansion: generate visual children
            visualChildren.addAll(taxonInfo.children.map { VisualNode(taxonInfo = it, parent = this) })
        }
        isExpanded = !isExpanded
    }

    /**
     * Recuenta cuántos "hojas abiertas" cuelgan de este nodo en el árbol que estamos
     * pintando. Se usa para calcular la distribución uniforme (Y axis separation) 
     * entre nodos de la misma jerarquía y que no colisionen.
     */
    fun getVisibleLeafCount(): Int {
        if (!isExpanded || visualChildren.isEmpty()) return 1
        return visualChildren.sumOf { it.getVisibleLeafCount() }
    }
}
