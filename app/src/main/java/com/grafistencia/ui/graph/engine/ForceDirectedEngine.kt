package com.grafistencia.ui.graph.engine

import androidx.compose.ui.geometry.Offset
import com.grafistencia.ui.graph.model.GraphEdge
import com.grafistencia.ui.graph.model.GraphNode
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Force-Directed Graph Layout Engine.
 *
 * Implements a modified Fruchterman-Reingold algorithm optimized for
 * the antimicrobial resistance knowledge graph (~60 nodes).
 *
 * Forces applied:
 * 1. **Repulsion** (Coulomb's law): All nodes repel each other.
 * 2. **Attraction** (Hooke's law): Connected nodes attract each other.
 * 3. **Central gravity**: Prevents the graph from drifting off-screen.
 * 4. **Damping**: Gradually reduces velocity for convergence.
 *
 * The engine is designed to run at 60fps via Compose's frame callbacks.
 */
class ForceDirectedEngine(
    private val repulsionStrength: Float = 8000f,
    private val attractionStrength: Float = 0.008f,
    private val centralGravity: Float = 0.02f,
    private val damping: Float = 0.85f,
    private val minDistance: Float = 1f,
    private val maxVelocity: Float = 50f
) {
    private var isStable = false
    private val stabilityThreshold = 0.5f

    /**
     * Performs one tick of the physics simulation.
     *
     * @param nodes All nodes in the graph (positions are mutated in place)
     * @param edges All edges in the graph
     * @param canvasCenter Center of the viewport for gravity calculations
     * @param deltaTime Time step (typically 1/60 for 60fps)
     * @return true if the simulation has stabilized (low total kinetic energy)
     */
    fun tick(
        nodes: List<GraphNode>,
        edges: List<GraphEdge>,
        canvasCenter: Offset,
        deltaTime: Float = 1f
    ): Boolean {
        if (nodes.isEmpty() || isStable) return true

        val forces = HashMap<String, Offset>(nodes.size)
        nodes.forEach { forces[it.id] = Offset.Zero }

        // 1. Repulsion: every pair of nodes repels each other
        for (i in nodes.indices) {
            for (j in i + 1 until nodes.size) {
                val nodeA = nodes[i]
                val nodeB = nodes[j]
                val delta = nodeA.position - nodeB.position
                val distance = max(delta.getDistance(), minDistance)
                val forceMagnitude = repulsionStrength / (distance * distance)
                val forceDir = delta / distance

                val force = forceDir * forceMagnitude
                forces[nodeA.id] = forces[nodeA.id]!! + force
                forces[nodeB.id] = forces[nodeB.id]!! - force
            }
        }

        // 2. Attraction: connected nodes attract each other
        val nodeMap = nodes.associateBy { it.id }
        for (edge in edges) {
            val source = nodeMap[edge.sourceId] ?: continue
            val target = nodeMap[edge.targetId] ?: continue
            val delta = target.position - source.position
            val distance = max(delta.getDistance(), minDistance)
            val forceDir = delta / distance

            val idealLength = (source.baseRadius + target.baseRadius) * 3f
            val displacement = distance - idealLength
            val force = forceDir * (displacement * attractionStrength)

            forces[source.id] = forces[source.id]!! + force
            forces[target.id] = forces[target.id]!! - force
        }

        // 3. Central gravity: pull all nodes towards center
        for (node in nodes) {
            val toCenter = canvasCenter - node.position
            val gravityForce = toCenter * centralGravity
            forces[node.id] = forces[node.id]!! + gravityForce
        }

        // 4. Apply forces, damping, and update positions
        var totalKineticEnergy = 0f

        for (node in nodes) {
            if (node.isDragging) continue

            val force = forces[node.id] ?: Offset.Zero
            val acceleration = force / node.mass

            // Update velocity with damping
            var newVelocity = (node.velocity + acceleration * deltaTime) * damping

            // Clamp velocity to prevent instability
            val speed = newVelocity.getDistance()
            if (speed > maxVelocity) {
                newVelocity = newVelocity / speed * maxVelocity
            }

            node.velocity = newVelocity
            node.position = node.position + newVelocity * deltaTime

            totalKineticEnergy += speed * speed * node.mass
        }

        // Check stability
        isStable = totalKineticEnergy < stabilityThreshold
        return isStable
    }

    /**
     * Initializes node positions in a radial layout grouped by type.
     */
    fun initializePositions(nodes: List<GraphNode>, center: Offset, spread: Float = 300f) {
        isStable = false

        val pathogens = nodes.filter { it.nodeType == com.grafistencia.domain.model.NodeType.PATHOGEN }
        val mechanisms = nodes.filter { it.nodeType == com.grafistencia.domain.model.NodeType.MECHANISM }
        val antibiotics = nodes.filter { it.nodeType == com.grafistencia.domain.model.NodeType.ANTIBIOTIC }

        // Pathogens in inner ring
        distributeInRing(pathogens, center, spread * 0.3f)
        // Mechanisms in middle ring
        distributeInRing(mechanisms, center, spread * 0.65f)
        // Antibiotics in outer ring
        distributeInRing(antibiotics, center, spread * 1.0f)
    }

    private fun distributeInRing(nodes: List<GraphNode>, center: Offset, radius: Float) {
        if (nodes.isEmpty()) return
        val angleStep = (2.0 * Math.PI / nodes.size).toFloat()
        nodes.forEachIndexed { index, node ->
            val angle = angleStep * index
            node.position = Offset(
                x = center.x + radius * kotlin.math.cos(angle),
                y = center.y + radius * kotlin.math.sin(angle)
            )
            node.velocity = Offset.Zero
        }
    }

    /** Wakes up the engine to recompute layout (e.g., after selecting a node). */
    fun wake() {
        isStable = false
    }

    /** Returns whether the simulation has converged. */
    fun isConverged(): Boolean = isStable
}
