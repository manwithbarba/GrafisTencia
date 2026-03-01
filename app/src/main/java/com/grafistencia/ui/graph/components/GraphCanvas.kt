package com.grafistencia.ui.graph.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.sp
import com.grafistencia.domain.model.NodeType
import com.grafistencia.domain.model.RelationType
import com.grafistencia.domain.model.ResistanceState
import com.grafistencia.ui.graph.engine.ForceDirectedEngine
import com.grafistencia.ui.graph.model.GraphEdge
import com.grafistencia.ui.graph.model.GraphNode
import com.grafistencia.ui.theme.*
import kotlinx.coroutines.android.awaitFrame
import kotlin.math.*

/**
 * Interactive knowledge graph canvas.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun GraphCanvas(
    nodes: List<GraphNode>,
    edges: List<GraphEdge>,
    engine: ForceDirectedEngine,
    onNodeTapped: (GraphNode) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isInitialized by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    // Physics only for visible nodes
    val visibleNodes = remember(nodes) { nodes.filter { it.isVisible } }
    val visibleEdges = remember(edges) { edges.filter { it.isVisible } }

    LaunchedEffect(nodes, edges) {
        if (nodes.isEmpty()) return@LaunchedEffect
        while (true) {
            awaitFrame()
            engine.tick(
                nodes = nodes, // The engine needs all nodes for stability, but we can optimize
                edges = edges,
                canvasCenter = Offset(540f, 960f),
                deltaTime = 0.16f
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.3f, 3.0f)
                    offset += pan
                }
            }
            .pointerInput(nodes) {
                detectTapGestures { tapOffset ->
                    val transformedTap = (tapOffset - offset) / scale
                    val tappedNode = nodes.filter { it.isVisible }.minByOrNull {
                        (it.position - transformedTap).getDistance()
                    }
                    if (tappedNode != null) {
                        val dist = (tappedNode.position - transformedTap).getDistance()
                        if (dist < tappedNode.baseRadius * 1.5f) {
                            onNodeTapped(tappedNode)
                        }
                    } else {
                        // Optional: clear selection if tapping empty space
                    }
                }
            }
    ) {
        val canvasCenter = Offset(size.width / 2f, size.height / 2f)

        if (!isInitialized && nodes.isNotEmpty()) {
            engine.initializePositions(nodes, canvasCenter, minOf(size.width, size.height) * 0.35f)
            isInitialized = true
        }

        translate(left = offset.x, top = offset.y) {
            scale(scale = scale, pivot = canvasCenter) {

                // --- Draw Edges ---
                for (edge in edges) {
                    if (!edge.isVisible) continue
                    
                    val source = nodes.find { it.id == edge.sourceId } ?: continue
                    val target = nodes.find { it.id == edge.targetId } ?: continue

                    if (!source.isVisible || !target.isVisible) continue

                    val edgeColor = when {
                        edge.isHighlighted && (edge.relationType == RelationType.HYDROLYZES || edge.relationType == RelationType.INTRINSIC_RESISTANCE) ->
                            Color(0xFFFF4444)
                        edge.isHighlighted && edge.relationType == RelationType.RETAINS_ACTIVITY ->
                            Color(0xFF44FF88)
                        edge.isHighlighted && (edge.relationType == RelationType.SYNERGY || edge.relationType == RelationType.PARTIAL_ACTIVITY) ->
                            Color(0xFFFFBB33)
                        edge.isHighlighted ->
                            Color(0xFF88CCFF)
                        else ->
                            Color(0xFF2D333B)
                    }

                    val strokeWidth = if (edge.isHighlighted) 3.0f else 1.0f
                    val alpha = if (edge.isHighlighted) 0.9f else 0.25f

                    drawLine(
                        color = edgeColor,
                        start = source.position,
                        end = target.position,
                        strokeWidth = strokeWidth,
                        alpha = alpha,
                        cap = StrokeCap.Round
                    )

                    if (edge.isHighlighted) {
                        drawArrowHead(source.position, target.position, target.baseRadius, edgeColor)
                    }
                }

                // --- Draw Nodes ---
                for (node in nodes) {
                    if (!node.isVisible) continue

                    val nodeColor = getNodeColor(node)
                    val radius = if (node.isSelected) node.baseRadius * 1.3f else node.baseRadius

                    if (node.isSelected || node.isHighlighted) {
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.25f),
                            radius = radius * 1.6f,
                            center = node.position
                        )
                    }

                    drawCircle(
                        color = nodeColor,
                        radius = radius,
                        center = node.position,
                        style = Stroke(width = 2.5f)
                    )

                    drawCircle(
                        color = nodeColor.copy(alpha = 0.15f),
                        radius = radius,
                        center = node.position
                    )

                    drawCircle(
                        color = nodeColor,
                        radius = radius * 0.25f,
                        center = node.position
                    )

                    drawNodeTypeIcon(node, nodeColor)

                    val label = if (node.label.length > 14) {
                        node.label.take(12) + "…"
                    } else {
                        node.label
                    }

                    val textLayout = textMeasurer.measure(
                        text = AnnotatedString(label),
                        style = TextStyle(
                            color = if (node.isSelected || node.isHighlighted)
                                Color.White else Color(0xFFADBBC8),
                            fontSize = if (node.isSelected) 11.sp else 9.sp,
                            background = Color(0xCC0D1117)
                        )
                    )

                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(
                            x = node.position.x - textLayout.size.width / 2f,
                            y = node.position.y + radius + 6f
                        )
                    )
                }
            }
        }
    }
}

private fun getNodeColor(node: GraphNode): Color {
    if (node.isHighlighted || node.isSelected) {
        return when (node.resistanceState) {
            ResistanceState.HYDROLYZED -> Color(0xFFFF4444)
            ResistanceState.PARTIAL -> Color(0xFFFFBB33)
            ResistanceState.POTENTIAL_SYNERGY -> Color(0xFFFFBB33)
            ResistanceState.ACTIVE -> Color(0xFF44FF88)
            ResistanceState.UNKNOWN -> getDefaultNodeColor(node.nodeType)
        }
    }
    return getDefaultNodeColor(node.nodeType)
}

private fun getDefaultNodeColor(nodeType: NodeType): Color {
    return when (nodeType) {
        NodeType.PATHOGEN -> Color(0xFF7C4DFF)
        NodeType.MECHANISM -> Color(0xFFFF6D00)
        NodeType.ANTIBIOTIC -> Color(0xFF00BFA5)
    }
}

private fun DrawScope.drawNodeTypeIcon(node: GraphNode, color: Color) {
    val center = node.position
    val iconSize = node.baseRadius * 0.35f

    when (node.nodeType) {
        NodeType.PATHOGEN -> {
            drawCircle(color = color, radius = iconSize * 0.5f, center = center)
            for (angle in listOf(0f, 72f, 144f, 216f, 288f)) {
                val rad = Math.toRadians(angle.toDouble())
                val end = Offset(
                    center.x + iconSize * cos(rad).toFloat(),
                    center.y + iconSize * sin(rad).toFloat()
                )
                drawLine(color, center, end, strokeWidth = 1.5f, cap = StrokeCap.Round)
            }
        }
        NodeType.MECHANISM -> {
            val path = Path().apply {
                moveTo(center.x, center.y - iconSize)
                lineTo(center.x + iconSize * 0.8f, center.y + iconSize * 0.6f)
                lineTo(center.x - iconSize * 0.8f, center.y + iconSize * 0.6f)
                close()
            }
            drawPath(path, color, style = Stroke(width = 1.5f))
        }
        NodeType.ANTIBIOTIC -> {
            drawLine(
                color, 
                Offset(center.x - iconSize * 0.6f, center.y),
                Offset(center.x + iconSize * 0.6f, center.y),
                strokeWidth = iconSize * 0.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawArrowHead(
    from: Offset,
    to: Offset,
    targetRadius: Float,
    color: Color
) {
    val angle = atan2(to.y - from.y, to.x - from.x)
    val arrowLength = 12f
    val arrowAngle = Math.toRadians(25.0).toFloat()

    val arrowTip = Offset(
        to.x - targetRadius * cos(angle),
        to.y - targetRadius * sin(angle)
    )

    val left = Offset(
        arrowTip.x - arrowLength * cos(angle - arrowAngle),
        arrowTip.y - arrowLength * sin(angle - arrowAngle)
    )
    val right = Offset(
        arrowTip.x - arrowLength * cos(angle + arrowAngle),
        arrowTip.y - arrowLength * sin(angle + arrowAngle)
    )

    val path = Path().apply {
        moveTo(arrowTip.x, arrowTip.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawPath(path, color)
}
