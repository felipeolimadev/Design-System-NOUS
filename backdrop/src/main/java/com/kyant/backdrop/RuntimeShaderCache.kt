/*
 * Adapted from AndroidLiquidGlass by kyant0.
 * Source: https://github.com/Kyant0/AndroidLiquidGlass
 * Licensed under the Apache License, Version 2.0.
 */

package com.kyant.backdrop

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import org.intellij.lang.annotations.Language

sealed interface RuntimeShaderCache {

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun obtainRuntimeShader(
        key: String,
        @Language("AGSL") string: String
    ): RuntimeShader
}

/**
 * Share compiled programs on the calling thread, including idle warmup on UI.
 * Match both label and full AGSL source; keep at most 16 cached programs per
 * participating thread. A custom program cannot replace a built-in by label.
 * Uniforms remain mutable: callers must configure all relevant uniforms before
 * creating an effect or paint, and must not transfer shader instances across
 * threads. No change to shader code, effect order, or uniform values here.
 */
private val threadShaders = object : ThreadLocal<ShaderProgramCache<RuntimeShader>>() {
    override fun initialValue() = ShaderProgramCache<RuntimeShader>(16)
}

internal class RuntimeShaderCacheImpl : RuntimeShaderCache {

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun obtainRuntimeShader(key: String, string: String): RuntimeShader {
        GlassDiagnostics.count(GlassDiagnostics.Event.ShaderLookup)
        return requireNotNull(threadShaders.get()).obtain(key, string) {
            GlassDiagnostics.count(GlassDiagnostics.Event.ShaderCompile)
            val started = GlassDiagnostics.beginTiming()
            try {
                RuntimeShader(string)
            } finally {
                GlassDiagnostics.endTiming(GlassDiagnostics.Event.ShaderCompileCpuNs, started)
            }
        }
    }
}

/**
 * Compiles the glass shaders ahead of the first glass that needs them. Call [next] from an idle
 * handler until it returns false: one shader per call, so no single call holds the UI thread long.
 */
object GlassShaderWarmup {
    private var step = 0

    @Suppress("NewApi")
    fun next(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val cache = RuntimeShaderCacheImpl()
        when (step++) {
            0 -> cache.obtainRuntimeShader("Refraction", RoundedRectRefractionShaderString)
            1 -> cache.obtainRuntimeShader("RefractionWithDispersion", RoundedRectRefractionWithDispersionShaderString)
            2 -> cache.obtainRuntimeShader("Default", DefaultHighlightShaderString)
            3 -> cache.obtainRuntimeShader("Ambient", AmbientHighlightShaderString)
            else -> return false
        }
        return step < 4
    }
}
