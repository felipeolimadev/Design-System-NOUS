/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

sealed interface BackdropEffectScope : Density, RuntimeShaderCache {

    val size: Size

    val layoutDirection: LayoutDirection

    val shape: Shape

    var padding: Float

    var renderEffect: RenderEffect?
}

internal abstract class BackdropEffectScopeImpl : BackdropEffectScope, RuntimeShaderCache {

    override var density: Float = 1f
    override var fontScale: Float = 1f
    override var size: Size = Size.Unspecified
    override var layoutDirection: LayoutDirection = LayoutDirection.Ltr
    override var padding: Float = 0f
    override var renderEffect: RenderEffect? = null

    private val runtimeShaderCache = RuntimeShaderCacheImpl()

    // Keep only the most recent effect per position in the chain, never a global
    // cache of mutable shader objects or an unbounded history of animated values.
    private data class CachedEffect(val key: Any, val value: RenderEffect)
    private val effectCache = ArrayList<CachedEffect>(8)
    private var effectIndex = 0

    fun memoizeEffect(key: Any, create: () -> RenderEffect): RenderEffect {
        val index = effectIndex++
        if (!GlassDiagnostics.experiments.effectCache || index >= 8) {
            GlassDiagnostics.count(GlassDiagnostics.Event.EffectMiss)
            return create()
        }
        val previous = effectCache.getOrNull(index)
        if (previous != null && previous.key == key) {
            GlassDiagnostics.count(GlassDiagnostics.Event.EffectHit)
            return previous.value
        }
        GlassDiagnostics.count(GlassDiagnostics.Event.EffectMiss)
        val result = create()
        val cached = CachedEffect(key, result)
        if (index < effectCache.size) effectCache[index] = cached else effectCache.add(cached)
        return result
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun obtainRuntimeShader(key: String, string: String): RuntimeShader {
        return runtimeShaderCache.obtainRuntimeShader(key, string)
    }

    fun update(scope: DrawScope): Boolean {
        val newDensity = scope.density
        val newFontScale = scope.fontScale
        val newSize = scope.size
        val newLayoutDirection = scope.layoutDirection

        val changed = newDensity != density ||
                newFontScale != fontScale ||
                newSize != size ||
                newLayoutDirection != layoutDirection

        if (changed) {
            density = newDensity
            fontScale = newFontScale
            size = newSize
            layoutDirection = newLayoutDirection
        }

        return changed
    }

    fun apply(effects: BackdropEffectScope.() -> Unit) {
        padding = 0f
        renderEffect = null
        effectIndex = 0
        if (!GlassDiagnostics.experiments.effectCache) effectCache.clear()
        effects()
        while (effectCache.size > effectIndex) effectCache.removeAt(effectCache.lastIndex)
    }

    fun reset() {
        effectCache.clear()
        effectIndex = 0
        density = 1f
        fontScale = 1f
        size = Size.Unspecified
        layoutDirection = LayoutDirection.Ltr
        padding = 0f
        renderEffect = null
    }
}

/** Internal exact-key cache; external effect implementations keep their existing behavior. */
internal fun BackdropEffectScope.cachedEffect(key: Any, create: () -> RenderEffect): RenderEffect =
    if (this is BackdropEffectScopeImpl) memoizeEffect(key, create) else create()
