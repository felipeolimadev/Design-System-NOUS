/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop.backdrops

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import com.kyant.backdrop.recordLayer
import com.kyant.backdrop.GlassDiagnostics

fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier =
    this then LayerBackdropElement(backdrop, false)

/** Record the default content once and reuse its display list for the visible scene.
 * Only use for layers that capture their entire visible content without filtering.
 */
fun Modifier.recordedLayerBackdrop(backdrop: LayerBackdrop): Modifier =
    this then LayerBackdropElement(backdrop, true)

private class LayerBackdropElement(
    val backdrop: LayerBackdrop,
    val renderRecorded: Boolean
) : ModifierNodeElement<LayerBackdropNode>() {

    override fun create(): LayerBackdropNode {
        return LayerBackdropNode(backdrop, renderRecorded)
    }

    override fun update(node: LayerBackdropNode) {
        if (node.backdrop != backdrop) {
            node.backdrop.layerCoordinates = null
            node.backdrop = backdrop
        }
        node.renderRecorded = renderRecorded
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "layerBackdrop"
        properties["backdrop"] = backdrop
        properties["renderRecorded"] = renderRecorded
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LayerBackdropElement) return false

        if (backdrop != other.backdrop || renderRecorded != other.renderRecorded) return false

        return true
    }

    override fun hashCode(): Int {
        return 31 * backdrop.hashCode() + renderRecorded.hashCode()
    }
}

private class LayerBackdropNode(
    var backdrop: LayerBackdrop,
    var renderRecorded: Boolean
) : DrawModifierNode, GlobalPositionAwareModifierNode, Modifier.Node() {

    override fun ContentDrawScope.draw() {
        // Preserve the original separate display/capture path for filtered backdrops.
        // The stage's full-screen content uses the identical recording for both purposes.
        if (!renderRecorded) drawContent()
        GlassDiagnostics.count(GlassDiagnostics.Event.StageCapture)
        GlassDiagnostics.pixels(GlassDiagnostics.Event.StageCapturePixels, size.width.toInt(), size.height.toInt())
        val started = GlassDiagnostics.beginTiming()
        try {
            recordLayer(backdrop.graphicsLayer) { backdrop.onDraw(this@draw) }
        } finally {
            GlassDiagnostics.endTiming(GlassDiagnostics.Event.StageRecordCpuNs, started)
        }
        if (renderRecorded) drawLayer(backdrop.graphicsLayer)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        if (coordinates.isAttached) {
            backdrop.layerCoordinates = coordinates
        }
    }

    override fun onDetach() {
        backdrop.layerCoordinates = null
    }
}
