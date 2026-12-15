/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop.effects

import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.FloatRange
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceAtMost
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.measureNativeEffect
import com.kyant.backdrop.measureEffectUniforms
import com.kyant.backdrop.cachedEffect
import com.kyant.backdrop.GlassDiagnostics
import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import com.kyant.backdrop.ScaledDispersionShaderString
import com.kyant.backdrop.OpticalResolution
import com.kyant.backdrop.logicalSpreadMultiplier
import com.kyant.shapes.RoundedRectangularShape

fun BackdropEffectScope.lens(
    @FloatRange(from = 0.0) refractionHeight: Float,
    @FloatRange(from = 0.0) refractionAmount: Float,
    depthEffect: Boolean = false,
    chromaticAberration: Boolean = false
) {
    applyLens(refractionHeight, refractionAmount, depthEffect, chromaticAberration, 1f)
}

/** Restricted candidate: no dispersion, with a uniform logical-to-raster conversion. */
internal fun BackdropEffectScope.scaledLens(
    refractionHeight: Float,
    refractionAmount: Float,
    resolution: com.kyant.backdrop.OpticalResolution,
) {
    applyLens(refractionHeight, refractionAmount, false, false, resolution.fraction)
}

/** Explicit reduced-raster dispersion, preserving logical branch thresholds. */
internal fun BackdropEffectScope.scaledDispersiveLens(
    refractionHeight: Float,
    refractionAmount: Float,
    resolution: OpticalResolution,
) {
    applyLens(refractionHeight, refractionAmount, false, true, resolution.fraction)
}

private fun BackdropEffectScope.applyLens(
    refractionHeight: Float,
    refractionAmount: Float,
    depthEffect: Boolean,
    chromaticAberration: Boolean,
    rasterScale: Float,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (refractionHeight <= 0f || refractionAmount <= 0f) return

    if (padding > 0f) {
        padding = (padding - refractionHeight).fastCoerceAtLeast(0f)
    }

    val logicalRadii = cornerRadii ?: throwUnsupportedSDFException()
    val cornerRadii = if (rasterScale == 1f) logicalRadii else
        FloatArray(logicalRadii.size) { logicalRadii[it] * rasterScale }
    val rasterWidth = size.width * rasterScale
    val rasterHeight = size.height * rasterScale
    val rasterPadding = padding * rasterScale
    val rasterRefractionHeight = refractionHeight * rasterScale
    val rasterRefractionAmount = refractionAmount * rasterScale
    val scaledDispersion = chromaticAberration && rasterScale != 1f
    val input = renderEffect
    // All uniforms and the preceding effect participate in equality. No rounding
    // or optical approximation; the shader is only mutated on a cache miss.
    renderEffect = cachedEffect(LensKey(rasterWidth, rasterHeight, rasterPadding,
        cornerRadii[0], cornerRadii[1], cornerRadii[2], cornerRadii[3],
        rasterRefractionHeight, rasterRefractionAmount, depthEffect, chromaticAberration,
        if (scaledDispersion) rasterScale else 1f, input)) {
            val shader =
                if (!chromaticAberration) {
                    obtainRuntimeShader(
                        "Refraction",
                        RoundedRectRefractionShaderString
                    )
                } else if (scaledDispersion) {
                    obtainRuntimeShader("ScaledRefractionWithDispersion", ScaledDispersionShaderString)
                } else {
                    obtainRuntimeShader(
                        "RefractionWithDispersion",
                        RoundedRectRefractionWithDispersionShaderString
                    )
                }
            GlassDiagnostics.count(GlassDiagnostics.Event.LensUniformBatch)
            if (chromaticAberration) GlassDiagnostics.count(GlassDiagnostics.Event.DispersionUniformBatch)
            measureEffectUniforms {
                shader.apply {
                    setFloatUniform("size", rasterWidth, rasterHeight)
                    setFloatUniform("offset", -rasterPadding, -rasterPadding)
                    setFloatUniform("cornerRadii", cornerRadii)
                    setFloatUniform("refractionHeight", rasterRefractionHeight)
                    setFloatUniform("refractionAmount", -rasterRefractionAmount)
                    setFloatUniform("depthEffect", if (depthEffect) 1f else 0f)
                    if (chromaticAberration) {
                        setFloatUniform("chromaticAberration", 1f)
                        if (scaledDispersion) {
                            setFloatUniform("logicalSpreadMultiplier", logicalSpreadMultiplier(rasterScale))
                        }
                    }
                }
            }
            val effect = measureNativeEffect { RenderEffect.createRuntimeShaderEffect(shader, "content") }
            if (input != null) measureNativeEffect { RenderEffect.createChainEffect(effect, input) } else effect
    }
}

private data class LensKey(
    val width: Float, val height: Float, val padding: Float,
    val topLeft: Float, val topRight: Float, val bottomRight: Float, val bottomLeft: Float,
    val heightPx: Float, val amount: Float, val depth: Boolean, val dispersion: Boolean,
    val dispersionRasterScale: Float, val input: RenderEffect?
)

private val BackdropEffectScope.cornerRadii: FloatArray?
    get() = when (val shape = shape) {
        is RoundedRectangularShape -> {
            shape.cornerRadii(size, layoutDirection, this)
        }

        is CornerBasedShape -> {
            val size = size
            val maxRadius = size.minDimension / 2f
            val isLtr = layoutDirection == LayoutDirection.Ltr
            val topLeft =
                if (isLtr) shape.topStart.toPx(size, this)
                else shape.topEnd.toPx(size, this)
            val topRight =
                if (isLtr) shape.topEnd.toPx(size, this)
                else shape.topStart.toPx(size, this)
            val bottomRight =
                if (isLtr) shape.bottomEnd.toPx(size, this)
                else shape.bottomStart.toPx(size, this)
            val bottomLeft =
                if (isLtr) shape.bottomStart.toPx(size, this)
                else shape.bottomEnd.toPx(size, this)
            floatArrayOf(
                topLeft.fastCoerceAtMost(maxRadius),
                topRight.fastCoerceAtMost(maxRadius),
                bottomRight.fastCoerceAtMost(maxRadius),
                bottomLeft.fastCoerceAtMost(maxRadius)
            )
        }

        else -> null
    }

private fun throwUnsupportedSDFException(): Nothing {
    throw UnsupportedOperationException(
        "Only RoundedRectangularShape or CornerBasedShape is supported in lens effects."
    )
}
