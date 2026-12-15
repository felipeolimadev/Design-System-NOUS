/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop.effects

import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.FloatRange
import androidx.compose.ui.graphics.asAndroidColorFilter
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.measureNativeEffect
import com.kyant.backdrop.measureEffectUniforms
import com.kyant.backdrop.cachedEffect
import com.kyant.backdrop.GammaAdjustmentShaderString
import kotlin.math.pow

fun BackdropEffectScope.colorFilter(colorFilter: ColorFilter) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

    val currentEffect = renderEffect
    renderEffect =
        if (currentEffect != null) {
            measureNativeEffect { RenderEffect.createColorFilterEffect(colorFilter, currentEffect) }
        } else {
            measureNativeEffect { RenderEffect.createColorFilterEffect(colorFilter) }
        }
}

fun BackdropEffectScope.colorFilter(colorFilter: androidx.compose.ui.graphics.ColorFilter) {
    colorFilter(colorFilter.asAndroidColorFilter())
}

fun BackdropEffectScope.opacity(@FloatRange(from = 0.0, to = 1.0) alpha: Float) {
    val colorMatrix = ColorMatrix(
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, alpha, 0f
        )
    )
    colorFilter(ColorMatrixColorFilter(colorMatrix))
}

fun BackdropEffectScope.colorControls(
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f
) {
    if (brightness == 0f && contrast == 1f && saturation == 1f) {
        return
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val input = renderEffect
    renderEffect = cachedEffect(ColorControlsKey(brightness, contrast, saturation, input)) {
        val filter = colorControlsColorFilter(brightness, contrast, saturation)
        if (input != null) measureNativeEffect { RenderEffect.createColorFilterEffect(filter, input) }
        else measureNativeEffect { RenderEffect.createColorFilterEffect(filter) }
    }
}

private data class ColorControlsKey(val brightness: Float, val contrast: Float, val saturation: Float, val input: RenderEffect?)

fun BackdropEffectScope.vibrancy() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val input = renderEffect
    renderEffect = cachedEffect(ColorControlsKey(0f, 1f, 1.5f, input)) {
        if (input != null) measureNativeEffect { RenderEffect.createColorFilterEffect(VibrantColorFilter, input) }
        else measureNativeEffect { RenderEffect.createColorFilterEffect(VibrantColorFilter) }
    }
}

private val VibrantColorFilter = colorControlsColorFilter(saturation = 1.5f)

fun BackdropEffectScope.exposureAdjustment(ev: Float) {
    val scale = 2f.pow(ev / 2.2f)
    val colorMatrix = ColorMatrix(
        floatArrayOf(
            scale, 0f, 0f, 0f, 0f,
            0f, scale, 0f, 0f, 0f,
            0f, 0f, scale, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    colorFilter(ColorMatrixColorFilter(colorMatrix))
}

fun BackdropEffectScope.gammaAdjustment(power: Float) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val shader = obtainRuntimeShader("GammaAdjustment", GammaAdjustmentShaderString)
    measureEffectUniforms { shader.setFloatUniform("power", power) }
    effect(measureNativeEffect { RenderEffect.createRuntimeShaderEffect(shader, "content") })
}

private fun colorControlsColorFilter(
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f
): ColorFilter {
    val invSat = 1f - saturation
    val r = 0.213f * invSat
    val g = 0.715f * invSat
    val b = 0.072f * invSat

    val c = contrast
    val t = (0.5f - c * 0.5f + brightness) * 255f
    val s = saturation

    val cr = c * r
    val cg = c * g
    val cb = c * b
    val cs = c * s

    val colorMatrix = ColorMatrix(
        floatArrayOf(
            cr + cs, cg, cb, 0f, t,
            cr, cg + cs, cb, 0f, t,
            cr, cg, cb + cs, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorMatrixColorFilter(colorMatrix)
}
