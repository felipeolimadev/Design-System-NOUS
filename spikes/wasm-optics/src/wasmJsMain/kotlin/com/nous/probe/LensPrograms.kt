package com.nous.probe

import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import org.jetbrains.skia.RuntimeEffect

/** Experimental scope-local reuse of the two immutable compiled lens programs.
 * Builders and child shaders remain specimen-local. No global mutable cache.
 */
internal class LensPrograms {
    private val programs = mutableMapOf<String, RuntimeEffect>()
    private var closed = false
    var compilationCount = 0
        private set

    fun obtain(source: String): RuntimeEffect {
        check(!closed)
        require(source == RoundedRectRefractionShaderString ||
            source == RoundedRectRefractionWithDispersionShaderString)
        return programs.getOrPut(source) {
            RuntimeEffect.makeForShader(source).also { compilationCount++ }
        }
    }

    fun close() {
        if (closed) return
        closed = true
        programs.values.forEach { it.close() }
        programs.clear()
    }
}
