package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusEventModifierNode

/**
 * Pocket drop shadow for a floating element (`e-1`…`e-3`).
 * Read the colours with `MyLoggizTheme.colors` at the call site.
 */
fun Modifier.pocketShadow(
    elevation: PocketElevation,
    colors: MyLoggizColors,
    shape: Shape,
): Modifier = dropShadow(shape = shape, shadow = elevation.shadow(colors))

/**
 * The Pocket focus ring: a 2dp ring in [color], drawn just inside the edge of
 * the visual control while it, or a child, has focus (keyboard / d-pad), so a
 * focused control keeps the same size as in every other state. [color] is
 * `c-primary`, or `c-onPrimary` on a `c-primary` container.
 *
 * Place it before the focusable in the modifier chain. When the control is
 * drawn smaller than its layout (a 44dp button inside a 48dp touch target),
 * pass the visual size so the ring hugs the control, not the touch target.
 */
fun Modifier.pocketFocusRing(
    shape: Shape,
    color: Color,
    visualWidth: Dp = Dp.Unspecified,
    visualHeight: Dp = Dp.Unspecified,
): Modifier = this then FocusRingElement(shape, color, visualWidth, visualHeight)

private val FocusRingWidth = 2.dp

private data class FocusRingElement(
    val shape: Shape,
    val color: Color,
    val visualWidth: Dp,
    val visualHeight: Dp,
) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(shape, color, visualWidth, visualHeight)

    override fun update(node: FocusRingNode) {
        node.shape = shape
        node.color = color
        node.visualWidth = visualWidth
        node.visualHeight = visualHeight
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pocketFocusRing"
    }
}

private class FocusRingNode(
    var shape: Shape,
    var color: Color,
    var visualWidth: Dp,
    var visualHeight: Dp,
) : Modifier.Node(), DrawModifierNode, FocusEventModifierNode {

    private var isFocused = false

    override fun onFocusEvent(focusState: FocusState) {
        if (focusState.hasFocus != isFocused) {
            isFocused = focusState.hasFocus
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!isFocused) return
        val width = if (visualWidth == Dp.Unspecified) size.width else minOf(visualWidth.toPx(), size.width)
        val height = if (visualHeight == Dp.Unspecified) size.height else minOf(visualHeight.toPx(), size.height)
        // Centre the stroke half its width inside the edge so it never draws outside.
        val strokePx = FocusRingWidth.toPx()
        val inset = strokePx / 2
        val ringSize = Size(width - inset * 2, height - inset * 2)
        val topLeft = Offset(
            x = (size.width - width) / 2 + inset,
            y = (size.height - height) / 2 + inset,
        )
        val outline = shape.createOutline(ringSize, layoutDirection, this)
        translate(topLeft.x, topLeft.y) {
            drawOutline(outline = outline, color = color, style = Stroke(width = strokePx))
        }
    }
}
