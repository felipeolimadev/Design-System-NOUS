package com.nous.probe

import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

/** Experimental, single-source and single-owner pool. The mutable builders are
 * never shared across lenses or threads. Each update publishes new shaders;
 * prior frames must remain immutable (verified by the raster contract).
 */
internal class ReusablePositionBuilders(source: Shader, programs: LensPrograms) {
    private val builders = mutableListOf<RuntimeShaderBuilder>()
    private var closed = false
    private val adapter: RuntimeShaderBuilder
    private val refract: RuntimeShaderBuilder
    private val disperse: RuntimeShaderBuilder
    val builderCreations: Int get() = builders.size
    private val adapterBefore = programs.adapterCompilationCount
    private val lensBefore = programs.compilationCount
    val adapterCompilations: Int
    val lensCompilations: Int

    init {
        try {
            adapter = RuntimeShaderBuilder(programs.obtainPositionAdapter()).also { builders.add(it) }
            adapter.child("source", source)
            fun build(code: String, chromatic: Boolean): RuntimeShaderBuilder =
                RuntimeShaderBuilder(programs.obtain(code)).also { builders.add(it) }.apply {
                    uniform("size", 128f, 80f)
                    uniform("offset", 0f, 0f)
                    uniform("cornerRadii", 16f, 16f, 16f, 16f)
                    uniform("refractionHeight", 12f)
                    uniform("refractionAmount", -16f)
                    uniform("depthEffect", 0f)
                    if (chromatic) uniform("chromaticAberration", 1f)
                }
            refract = build(RoundedRectRefractionShaderString, false)
            disperse = build(RoundedRectRefractionWithDispersionShaderString, true)
            adapterCompilations = programs.adapterCompilationCount - adapterBefore
            lensCompilations = programs.compilationCount - lensBefore
        } catch (failure: Throwable) {
            close()
            throw failure
        }
    }

    fun frame(x: Float, y: Float): PositionedFrame {
        check(!closed)
        val shaders = mutableListOf<Shader>()
        try {
            adapter.uniform("origin", x, y)
            val input = adapter.makeShader().also { shaders.add(it) }
            refract.child("content", input)
            disperse.child("content", input)
            val r = refract.makeShader().also { shaders.add(it) }
            val d = disperse.makeShader().also { shaders.add(it) }
            return object : PositionedFrame {
                override val refraction = r
                override val dispersion = d
                override val adapterCompilations = 0
                override val lensCompilations = 0
                override val builderCount = 0
                private var released = false
                override fun close() {
                    if (released) return
                    released = true
                    shaders.asReversed().forEach { it.close() }
                }
            }
        } catch (failure: Throwable) {
            shaders.asReversed().forEach { it.close() }
            throw failure
        }
    }

    fun close() {
        if (closed) return
        closed = true
        builders.asReversed().forEach { it.close() }
        builders.clear()
    }
}
