package com.grafistencia.taxografo.ui.tree

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/**
 * Layout matemático que calcula las posiciones X,Y y dibuja el árbol.
 */
@Composable
fun CollapsibleTreeCanvas(
    rootNode: VisualNode?,
    modifier: Modifier = Modifier,
    onNodeTapped: (VisualNode) -> Unit
) {
    if (rootNode == null) return

    val textMeasurer = rememberTextMeasurer()

    // --- Variables de Cámara / Gestos ---
    var scale by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = max(0.2f, scale * zoomChange)
        pan += panChange
    }

    // --- Parámetros de Diseño Matemático ---
    val levelWidth = 500f // Espacio X entreliveles (ej. Reino -> Filo)
    val nodeHeight = 80f  // Altura base vertical por nodo visible
    
    val nodeRadius = 30f

    // Recalcular posiciones (x, y) recursivamente en base a quién está expandido
    DisposableEffect(rootNode, scale) {
        calculateNodePositions(
            node = rootNode,
            depthX = 300f, // Start padding X
            startY = 0f,
            levelWidth = levelWidth,
            nodeHeight = nodeHeight
        )
        onDispose { }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .transformable(state = transformableState)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    pan += dragAmount
                }
            }
            .pointerInput(rootNode) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        // Revertir Transformaciones del Canvas al mundo real para Hit Testing
                        val worldX = (tapOffset.x - pan.x) / scale
                        val worldY = (tapOffset.y - pan.y) / scale
                        
                        // Buscar recursivamente el nodo clickeado
                        val clickedNode = findNodeAtPosition(rootNode, worldX, worldY, nodeRadius * 2)
                        clickedNode?.let { onNodeTapped(it) }
                    }
                )
            }
    ) {
        // Guardar estado del canvas
        val cx = pan.x
        val cy = pan.y
        drawContext.transform.translate(cx, cy)
        drawContext.transform.scale(scale, scale, Offset.Zero)

        // Dibujar Aristas y Nodos (Recursivo)
        drawTree(rootNode, nodeRadius, textMeasurer)
    }
}

/**
 * Función matemática recursiva para asignar X e Y "Reingold-Tilford simplificado".
 * Retorna el bounding Y ocupado por el subárbol.
 */
private fun calculateNodePositions(
    node: VisualNode,
    depthX: Float,
    startY: Float,
    levelWidth: Float,
    nodeHeight: Float
): Float {
    node.x = depthX

    if (!node.isExpanded || node.visualChildren.isEmpty()) {
        // Nodo hoja (o colapsado). Toma solo 1 unidad de altura.
        node.y = startY + (nodeHeight / 2)
        return startY + nodeHeight
    }

    var currentY = startY
    for (child in node.visualChildren) {
        val childEndY = calculateNodePositions(
            node = child,
            depthX = depthX + levelWidth,
            startY = currentY,
            levelWidth = levelWidth,
            nodeHeight = nodeHeight
        )
        currentY = childEndY
    }

    // El padre se centra verticalmente respecto a sus hijos
    val firstChildY = node.visualChildren.first().y
    val lastChildY = node.visualChildren.last().y
    node.y = (firstChildY + lastChildY) / 2

    return currentY
}

/**
 * Hit Test: Busca si el click cayó dentro del radio de algún nodo visible.
 */
private fun findNodeAtPosition(
    node: VisualNode,
    targetX: Float,
    targetY: Float,
    tolerance: Float
): VisualNode? {
    val dx = node.x - targetX
    val dy = node.y - targetY
    if (dx * dx + dy * dy <= tolerance * tolerance) {
        return node
    }

    if (node.isExpanded) {
        for (child in node.visualChildren) {
            val found = findNodeAtPosition(child, targetX, targetY, tolerance)
            if (found != null) return found
        }
    }
    return null
}

/**
 * Función recursiva de renderizado en Compose Canvas.
 */
private fun DrawScope.drawTree(
    node: VisualNode,
    radius: Float,
    textMeasurer: TextMeasurer
) {
    val isLeaf = node.taxonInfo.children.isEmpty()

    // 1. Dibujar líneas hacia los hijos (si está expandido)
    if (node.isExpanded) {
        for (child in node.visualChildren) {
            val path = Path().apply {
                moveTo(node.x, node.y)
                // Curva de Bezier para mayor estética nativa (rama dendrograma orgánico)
                cubicTo(
                    node.x + 200f, node.y, 
                    child.x - 200f, child.y, 
                    child.x, child.y
                )
            }
            drawPath(
                path = path,
                color = Color.DarkGray,
                style = Stroke(width = 4f)
            )
            // Llamada recursiva
            drawTree(child, radius, textMeasurer)
        }
    }

    // 2. Dibujar el Nodo en sí (Coloreado por Grupo de Riesgo de ePATHogen)
    val nodeColor = when {
        node.taxonInfo.scientificName.startsWith("Índice") -> Color(0xFF9C27B0) // Púrpura para los organizadores de índice
        node.taxonInfo.riskGroup == 4 -> Color(0xFFB71C1C) // Rojo oscuro (Riesgo Crítico / Letal)
        node.taxonInfo.riskGroup == 3 -> Color(0xFFE53935) // Rojo (Riesgo Alto / Grave)
        node.taxonInfo.riskGroup == 2 -> Color(0xFFFF9800) // Naranja (Riesgo Moderado)
        node.taxonInfo.riskGroup == 1 -> Color(0xFF4CAF50) // Verde (Poco/Nulo riesgo)
        isLeaf -> Color(0xFF9E9E9E) // Gris si es hoja sin riesgo asignado
        node.isExpanded -> Color(0xFF2196F3) // Azul (Expandido)
        else -> Color(0xFF1976D2) // Azul Oscuro (Colapsado con hijos)
    }

    drawCircle(
        color = nodeColor,
        radius = radius,
        center = Offset(node.x, node.y)
    )

    // Contorno del nodo
    drawCircle(
        color = Color.White,
        radius = radius,
        center = Offset(node.x, node.y),
        style = Stroke(width = 3f)
    )

    // 3. Dibujar Nombre Científico y Rango
    val title = node.taxonInfo.scientificName
    val subtitle = if (node.taxonInfo.scientificName.startsWith("Índice")) {
        "(${node.taxonInfo.children.size} Géneros)"
    } else {
        node.taxonInfo.rank.displayName +
        (if (node.taxonInfo.riskGroup != null) " [RG-${node.taxonInfo.riskGroup}]" else "") +
        (if (!node.isExpanded && !isLeaf) " (+${node.taxonInfo.children.size})" else "")
    }

    drawText(
        textMeasurer = textMeasurer,
        text = title,
        style = TextStyle(color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold),
        topLeft = Offset(node.x + radius + 15f, node.y - 30f)
    )

    drawText(
        textMeasurer = textMeasurer,
        text = subtitle,
        style = TextStyle(color = Color.Cyan, fontSize = 16.sp),
        topLeft = Offset(node.x + radius + 15f, node.y + 10f)
    )
}
