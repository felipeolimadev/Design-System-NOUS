/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop

import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.scaledLens
import com.kyant.backdrop.effects.scaledDispersiveLens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightElement
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.InnerShadowElement
import com.kyant.backdrop.shadow.Shadow
import com.kyant.backdrop.shadow.ShadowElement
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ThrottleIntervalMs = 100L

private val DefaultHighlight = { Highlight.Default }
private val DefaultShadow = { Shadow.Default }
private val DefaultOnDrawBackdrop: DrawScope.(DrawScope.() -> Unit) -> Unit = { it() }

fun Modifier.drawPlainBackdrop(
    backdrop: Backdrop,
    shape: () -> Shape,
    effects: BackdropEffectScope.() -> Unit,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    exportedBackdrop: LayerBackdrop? = null,
    onDrawBehind: (DrawScope.() -> Unit)? = null,
    onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit = DefaultOnDrawBackdrop,
    onDrawSurface: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null
): Modifier {
    val shapeProvider = ShapeProvider(shape)
    return this
        .then(
            if (layerBlock != null) {
                Modifier.graphicsLayer(layerBlock)
            } else {
                Modifier
            }
        )
        .then(
            DrawBackdropElement(
                backdrop = backdrop,
                shapeProvider = shapeProvider,
                effects = effects,
                layerBlock = layerBlock,
                exportedBackdrop = exportedBackdrop,
                onDrawBehind = onDrawBehind,
                onDrawBackdrop = onDrawBackdrop,
                onDrawSurface = onDrawSurface,
                onDrawFront = onDrawFront
            )
        )
}

fun Modifier.drawBackdrop(
    backdrop: Backdrop,
    shape: () -> Shape,
    effects: BackdropEffectScope.() -> Unit,
    highlight: (() -> Highlight?)? = DefaultHighlight,
    shadow: (() -> Shadow?)? = DefaultShadow,
    innerShadow: (() -> InnerShadow?)? = null,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
    exportedBackdrop: LayerBackdrop? = null,
    onDrawBehind: (DrawScope.() -> Unit)? = null,
    onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit = DefaultOnDrawBackdrop,
    onDrawSurface: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null
): Modifier {
    val shapeProvider = ShapeProvider(shape)
    return this
        .then(
            if (layerBlock != null) {
                Modifier.graphicsLayer(layerBlock)
            } else {
                Modifier
            }
        )
        .then(
            if (innerShadow != null) {
                InnerShadowElement(
                    shapeProvider = shapeProvider,
                    shadow = innerShadow
                )
            } else {
                Modifier
            }
        )
        .then(
            if (shadow != null) {
                ShadowElement(
                    shapeProvider = shapeProvider,
                    shadow = shadow
                )
            } else {
                Modifier
            }
        )
        .then(
            if (highlight != null) {
                HighlightElement(
                    shapeProvider = shapeProvider,
                    highlight = highlight
                )
            } else {
                Modifier
            }
        )
        .then(
            DrawBackdropElement(
                backdrop = backdrop,
                shapeProvider = shapeProvider,
                effects = effects,
                layerBlock = layerBlock,
                exportedBackdrop = exportedBackdrop,
                onDrawBehind = onDrawBehind,
                onDrawBackdrop = onDrawBackdrop,
                onDrawSurface = onDrawSurface,
                onDrawFront = onDrawFront
            )
        )
}

/**
 * Experimental, explicitly opt-in export of a plain, single LayerBackdrop source.
 * No custom draw callbacks or layer transforms: only the recorded optical layer
 * may be reused within the same draw invocation. Never caches across frames.
 * The exported layer still excludes interactive child content, as in drawPlainBackdrop.
 */
fun Modifier.drawPlainBackdropSharedExport(
    backdrop: LayerBackdrop,
    shape: () -> Shape,
    effects: BackdropEffectScope.() -> Unit,
    exportedBackdrop: LayerBackdrop,
): Modifier {
    require(backdrop.graphicsLayer !== exportedBackdrop.graphicsLayer) { "Backdrop cannot export into its own source" }
    return this.then(
        DrawBackdropElement(
            backdrop = backdrop,
            shapeProvider = ShapeProvider(shape),
            effects = effects,
            layerBlock = null,
            exportedBackdrop = exportedBackdrop,
            onDrawBehind = null,
            onDrawBackdrop = DefaultOnDrawBackdrop,
            onDrawSurface = null,
            onDrawFront = null,
            reuseExportCapture = true,
        )
    )
}

/**
 * Experimental lower-resolution frosted surface. Only a single LayerBackdrop
 * and clamp blur are supported: no lens, export, custom callbacks or layer
 * transforms. Foreground children and shape clipping remain at native resolution.
 * API <31 uses the full-size unblurred legacy fallback.
 */
fun Modifier.drawScaledFrostedBackdrop(
    backdrop: LayerBackdrop,
    shape: () -> Shape,
    radius: Dp,
    resolution: OpticalResolution,
): Modifier {
    require(radius.value.isFinite() && radius.value >= 0f)
    val effective = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) resolution else OpticalResolution.Full
    return this.then(
        DrawBackdropElement(
            backdrop = backdrop,
            shapeProvider = ShapeProvider(shape),
            effects = { blur(radius.toPx() * effective.fraction) },
            layerBlock = null,
            exportedBackdrop = null,
            onDrawBehind = null,
            onDrawBackdrop = DefaultOnDrawBackdrop,
            onDrawSurface = null,
            onDrawFront = null,
            opticalResolution = effective,
        )
    )
}

/**
 * Experimental non-dispersive lens on a reduced optical target. The only
 * effects are clamp blur followed by one lens, so padding remains zero.
 * The shape must be supported by lens (rounded rectangular/corner-based).
 * Native foreground/clipping, no export, custom drawing or transforms.
 * On API <33 uses the original full-size blur fallback without a lens.
 */
fun Modifier.drawScaledRefractiveBackdrop(
    backdrop: LayerBackdrop,
    shape: () -> Shape,
    radius: Dp,
    refractionHeight: Dp,
    refractionAmount: Dp,
    resolution: OpticalResolution,
): Modifier {
    require(radius.value.isFinite() && radius.value >= 0f &&
        refractionHeight.value.isFinite() && refractionHeight.value >= 0f &&
        refractionAmount.value.isFinite() && refractionAmount.value >= 0f)
    val effective = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) resolution else OpticalResolution.Full
    return this.then(
        DrawBackdropElement(
            backdrop = backdrop,
            shapeProvider = ShapeProvider(shape),
            effects = {
                blur(radius.toPx() * effective.fraction)
                scaledLens(refractionHeight.toPx(), refractionAmount.toPx(), effective)
            },
            layerBlock = null,
            exportedBackdrop = null,
            onDrawBehind = null,
            onDrawBackdrop = DefaultOnDrawBackdrop,
            onDrawSurface = null,
            onDrawFront = null,
            opticalResolution = effective,
        )
    )
}

/**
 * Experimental reduced target with the original 1/3/7-sample dispersion.
 * Thresholds are expressed in logical pixels, with raster-space sample offsets.
 * No depth, export, padding, transforms or callbacks; full resolution uses
 * the existing dispersive shader. API <33 falls back to full-size blur.
 */
fun Modifier.drawScaledDispersiveBackdrop(
    backdrop: LayerBackdrop,
    shape: () -> Shape,
    radius: Dp,
    refractionHeight: Dp,
    refractionAmount: Dp,
    resolution: OpticalResolution,
): Modifier {
    require(radius.value.isFinite() && radius.value >= 0f &&
        refractionHeight.value.isFinite() && refractionHeight.value >= 0f &&
        refractionAmount.value.isFinite() && refractionAmount.value >= 0f)
    val effective = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) resolution else OpticalResolution.Full
    return this.then(
        DrawBackdropElement(
            backdrop = backdrop,
            shapeProvider = ShapeProvider(shape),
            effects = {
                blur(radius.toPx() * effective.fraction)
                scaledDispersiveLens(refractionHeight.toPx(), refractionAmount.toPx(), effective)
            },
            layerBlock = null,
            exportedBackdrop = null,
            onDrawBehind = null,
            onDrawBackdrop = DefaultOnDrawBackdrop,
            onDrawSurface = null,
            onDrawFront = null,
            opticalResolution = effective,
        )
    )
}

private class DrawBackdropElement(
    val backdrop: Backdrop,
    val shapeProvider: ShapeProvider,
    val effects: BackdropEffectScope.() -> Unit,
    val layerBlock: (GraphicsLayerScope.() -> Unit)?,
    val exportedBackdrop: LayerBackdrop?,
    val onDrawBehind: (DrawScope.() -> Unit)?,
    val onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit,
    val onDrawSurface: (DrawScope.() -> Unit)?,
    val onDrawFront: (DrawScope.() -> Unit)?,
    val reuseExportCapture: Boolean = false,
    val opticalResolution: OpticalResolution = OpticalResolution.Full,
) : ModifierNodeElement<DrawBackdropNode>() {

    override fun create(): DrawBackdropNode {
        return DrawBackdropNode(
            backdrop = backdrop,
            shapeProvider = shapeProvider,
            effects = effects,
            layerBlock = layerBlock,
            exportedBackdrop = exportedBackdrop,
            onDrawBehind = onDrawBehind,
            onDrawBackdrop = onDrawBackdrop,
            onDrawSurface = onDrawSurface,
            onDrawFront = onDrawFront,
            reuseExportCapture = reuseExportCapture,
            opticalResolution = opticalResolution,
        )
    }

    override fun update(node: DrawBackdropNode) {
        val opticalInputsChanged = node.shapeProvider.shapeBlock != shapeProvider.shapeBlock ||
            node.effects != effects || node.opticalResolution != opticalResolution
        if (node.backdrop != backdrop) node.replaceBackdrop(backdrop)
        if (node.shapeProvider.shapeBlock != shapeProvider.shapeBlock) node.shapeProvider = shapeProvider
        node.effects = effects
        node.layerBlock = layerBlock
        if (node.exportedBackdrop != exportedBackdrop) {
            node.exportedBackdrop?.layerCoordinates = null
            node.exportedBackdrop = exportedBackdrop
        }
        node.onDrawBehind = onDrawBehind
        node.onDrawBackdrop = onDrawBackdrop
        node.onDrawSurface = onDrawSurface
        node.onDrawFront = onDrawFront
        node.reuseExportCapture = reuseExportCapture
        node.opticalResolution = opticalResolution
        // Wash, foreground callbacks and source changes do not alter optical uniforms.
        // Compose still invalidates drawing/layout as required by the updated element.
        if (!GlassDiagnostics.experiments.selectiveInvalidation || opticalInputsChanged) node.invalidateDrawCache()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "drawBackdrop"
        properties["backdrop"] = backdrop
        properties["shapeProvider"] = shapeProvider
        properties["effects"] = effects
        properties["layerBlock"] = layerBlock
        properties["exportedBackdrop"] = exportedBackdrop
        properties["onDrawBehind"] = onDrawBehind
        properties["onDrawBackdrop"] = onDrawBackdrop
        properties["onDrawSurface"] = onDrawSurface
        properties["onDrawFront"] = onDrawFront
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DrawBackdropElement) return false

        if (backdrop != other.backdrop) return false
        if (shapeProvider != other.shapeProvider) return false
        if (effects != other.effects) return false
        if (layerBlock != other.layerBlock) return false
        if (exportedBackdrop != other.exportedBackdrop) return false
        if (onDrawBehind != other.onDrawBehind) return false
        if (onDrawBackdrop != other.onDrawBackdrop) return false
        if (onDrawSurface != other.onDrawSurface) return false
        if (onDrawFront != other.onDrawFront) return false
        if (reuseExportCapture != other.reuseExportCapture) return false
        if (opticalResolution != other.opticalResolution) return false

        return true
    }

    override fun hashCode(): Int {
        var result = backdrop.hashCode()
        result = 31 * result + shapeProvider.hashCode()
        result = 31 * result + effects.hashCode()
        result = 31 * result + (layerBlock?.hashCode() ?: 0)
        result = 31 * result + (exportedBackdrop?.hashCode() ?: 0)
        result = 31 * result + (onDrawBehind?.hashCode() ?: 0)
        result = 31 * result + onDrawBackdrop.hashCode()
        result = 31 * result + (onDrawSurface?.hashCode() ?: 0)
        result = 31 * result + (onDrawFront?.hashCode() ?: 0)
        result = 31 * result + reuseExportCapture.hashCode()
        result = 31 * result + opticalResolution.hashCode()
        return result
    }
}

private class DrawBackdropNode(
    var backdrop: Backdrop,
    var shapeProvider: ShapeProvider,
    var effects: BackdropEffectScope.() -> Unit,
    var layerBlock: (GraphicsLayerScope.() -> Unit)?,
    var exportedBackdrop: LayerBackdrop?,
    var onDrawBehind: (DrawScope.() -> Unit)?,
    var onDrawBackdrop: DrawScope.(drawBackdrop: DrawScope.() -> Unit) -> Unit,
    var onDrawSurface: (DrawScope.() -> Unit)?,
    var onDrawFront: (DrawScope.() -> Unit)?,
    var reuseExportCapture: Boolean,
    var opticalResolution: OpticalResolution,
) : LayoutModifierNode, DrawModifierNode, GlobalPositionAwareModifierNode, ObserverModifierNode, Modifier.Node() {

    private val effectScope =
        object : BackdropEffectScopeImpl() {

            override val shape: Shape get() = shapeProvider.innerShape
        }

    private var graphicsLayer: GraphicsLayer? = null
    private var appliedEffect: android.graphics.RenderEffect? = null

    private val layoutLayerBlock: GraphicsLayerScope.() -> Unit = {
        clip = true
        shape = shapeProvider.shape
        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
    }

    private var layoutCoordinates: LayoutCoordinates? by mutableStateOf(null, neverEqualPolicy())

    private var padding by mutableFloatStateOf(0f)

    private val recordBackdropBlock: (DrawScope.() -> Unit) = {
        val canvas = drawContext.canvas
        val padding = padding

        if (padding != 0f) {
            canvas.translate(padding, padding)
        }
        onDrawBackdrop {
            with(backdrop) {
                drawBackdrop(
                    density = effectScope,
                    coordinates = layoutCoordinates,
                    layerBlock = layerBlock
                )
            }
        }
        if (padding != 0f) {
            canvas.translate(-padding, -padding)
        }
    }

    private val drawBackdropLayer: DrawScope.() -> Unit = {
        val layer = graphicsLayer
        if (layer != null) {
            val padding = padding

            GlassDiagnostics.count(GlassDiagnostics.Event.BackdropCapture)
            val captureSize = IntSize(
                size.width.toInt() + padding.toInt() * 2,
                size.height.toInt() + padding.toInt() * 2
            )
            // Reduced target is permitted only by the explicit restricted APIs,
            // which never request padding, export, or inverse layer transforms.
            val resolution = opticalResolution
            val target = if (resolution == OpticalResolution.Full) captureSize else resolution.captureExtent(captureSize)
            GlassDiagnostics.pixels(GlassDiagnostics.Event.BackdropCapturePixels, target.width, target.height)
            val started = GlassDiagnostics.beginTiming()
            try {
                if (resolution == OpticalResolution.Full) {
                    recordLayer(layer, size = captureSize, block = recordBackdropBlock)
                } else {
                    GlassDiagnostics.count(GlassDiagnostics.Event.ScaledBackdropCapture)
                    GlassDiagnostics.pixels(GlassDiagnostics.Event.ScaledBackdropLogicalPixels, captureSize.width, captureSize.height)
                    recordLayer(layer, size = target) {
                        scale(resolution.fraction, resolution.fraction, pivot = Offset.Zero) {
                            recordBackdropBlock()
                        }
                    }
                }
            } finally {
                GlassDiagnostics.endTiming(GlassDiagnostics.Event.BackdropRecordCpuNs, started)
            }

            layer.topLeft =
                if (padding != 0f) IntOffset(-padding.toInt(), -padding.toInt())
                else IntOffset.Zero
            if (resolution == OpticalResolution.Full) {
                drawLayer(layer)
            } else {
                val inverse = 1f / resolution.fraction
                scale(inverse, inverse, pivot = Offset.Zero) { drawLayer(layer) }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(IntOffset.Zero, layerBlock = layoutLayerBlock)
        }
    }

    override fun ContentDrawScope.draw() {
        if (effectScope.update(this)) {
            // Refresh snapshot subscriptions when density/size/layout changes.
            observeEffects()
        }

        val recorded = if (reuseExportCapture) graphicsLayer else null
        val recordedSize = if (recorded != null) size else null
        val recordedPadding = if (recorded != null) padding else 0f
        val recordedDensity = if (recorded != null) density else 0f
        val recordedFontScale = if (recorded != null) fontScale else 0f
        val recordedDirection = if (recorded != null) layoutDirection else null
        onDrawBehind?.invoke(this)
        drawBackdropLayer()
        onDrawSurface?.invoke(this)
        drawContent()
        onDrawFront?.invoke(this)

        exportedBackdrop?.graphicsLayer?.let { layer ->
            GlassDiagnostics.count(GlassDiagnostics.Event.ExportCapture)
            GlassDiagnostics.pixels(GlassDiagnostics.Event.ExportCapturePixels, size.width.toInt(), size.height.toInt())
            val started = GlassDiagnostics.beginTiming()
            try {
                recordLayer(layer) {
                    onDrawBehind?.invoke(this)
                    // The source has already been recorded in this draw invocation.
                    // Fall back if the export scope has different geometry or density.
                    if (recorded != null && recorded === graphicsLayer && recorded !== layer &&
                        size == recordedSize && padding == recordedPadding &&
                        density == recordedDensity && fontScale == recordedFontScale &&
                        layoutDirection == recordedDirection
                    ) {
                        GlassDiagnostics.count(GlassDiagnostics.Event.ExportBackdropReuse)
                        drawLayer(recorded)
                    } else {
                        drawBackdropLayer()
                    }
                    onDrawSurface?.invoke(this)
                    onDrawFront?.invoke(this)
                }
            } finally {
                GlassDiagnostics.endTiming(GlassDiagnostics.Event.ExportRecordCpuNs, started)
            }
        }
    }

    private var throttle: ThrottleBackdropsNode? = null
    private var throttleLooked = false
    private var lastCoordinatesWrite = 0L
    private var pendingCoordinates: LayoutCoordinates? = null
    private var settleJob: Job? = null
    private var lastPositionKey = UnknownPosition

    fun replaceBackdrop(value: Backdrop) {
        backdrop = value
        lastPositionKey = UnknownPosition
        settleJob?.cancel()
        settleJob = null
        pendingCoordinates = null
        val coordinates = layoutCoordinates
        if (value.isCoordinatesDependent && coordinates != null && coordinates.isAttached) {
            layoutCoordinates = coordinates
        } else {
            layoutCoordinates = null
        }
    }

    private fun publishCoordinates(coordinates: LayoutCoordinates) {
        // moved, but not against what it samples (a chip scrolled with its card): the blur it holds
        // is still right, so don't re-record it
        val key = backdrop.positionKey(coordinates)
        if (key != UnknownPosition && key == lastPositionKey && layoutCoordinates != null && pendingCoordinates == null) return
        lastPositionKey = key
        if (!throttleLooked) {
            throttle = findBackdropThrottle()
            throttleLooked = true
        }
        val now = SystemClock.uptimeMillis()
        val gate = throttle
        if (gate == null || layoutCoordinates == null || !gate.moving() ||
            now - lastCoordinatesWrite >= ThrottleIntervalMs
        ) {
            layoutCoordinates = coordinates
            lastCoordinatesWrite = now
            pendingCoordinates = null
            return
        }
        pendingCoordinates = coordinates
        if (settleJob == null) {
            settleJob = coroutineScope.launch {
                delay((lastCoordinatesWrite + ThrottleIntervalMs - now).coerceAtLeast(1L))
                settleJob = null
                val latest = pendingCoordinates
                pendingCoordinates = null
                if (latest != null && latest.isAttached) {
                    layoutCoordinates = latest
                    lastCoordinatesWrite = SystemClock.uptimeMillis()
                }
            }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        if (coordinates.isAttached) {
            if (backdrop.isCoordinatesDependent) {
                publishCoordinates(coordinates)
            } else {
                if (layoutCoordinates != null) {
                    layoutCoordinates = null
                }
            }
            exportedBackdrop?.layerCoordinates = coordinates
        }
    }

    override fun onObservedReadsChanged() {
        invalidateDrawCache()
    }

    fun invalidateDrawCache() {
        observeEffects()
    }

    private fun observeEffects() {
        observeReads { updateEffects() }
    }

    private fun updateEffects() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            GlassDiagnostics.count(GlassDiagnostics.Event.EffectUpdate)
            val started = GlassDiagnostics.beginTiming()
            try {
                effectScope.apply(effects)
                val effect = effectScope.renderEffect
                if (effect !== appliedEffect) {
                    graphicsLayer?.let { layer ->
                        val assignmentStarted = GlassDiagnostics.beginTiming()
                        try {
                            layer.renderEffect = effect?.asComposeRenderEffect()
                            GlassDiagnostics.count(GlassDiagnostics.Event.EffectLayerAssignment)
                        } finally {
                            GlassDiagnostics.endTiming(GlassDiagnostics.Event.EffectLayerAssignmentCpuNs, assignmentStarted)
                        }
                    }
                    appliedEffect = effect
                }
                padding = effectScope.padding
            } finally {
                GlassDiagnostics.endTiming(GlassDiagnostics.Event.EffectUpdateCpuNs, started)
            }
        }
    }

    override fun onAttach() {
        val graphicsContext = requireGraphicsContext()
        graphicsLayer = graphicsContext.createGraphicsLayer()

        observeEffects()
    }

    override fun onDetach() {
        val graphicsContext = requireGraphicsContext()
        graphicsLayer?.let { layer ->
            graphicsContext.releaseGraphicsLayer(layer)
            graphicsLayer = null
        }

        effectScope.reset()
        appliedEffect = null
        settleJob = null
        pendingCoordinates = null
        throttle = null
        throttleLooked = false
        lastPositionKey = UnknownPosition
        layoutCoordinates = null
        exportedBackdrop?.layerCoordinates = null
    }
}
