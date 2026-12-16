package com.nous.probe

import com.kyant.backdrop.RoundedRectRefractionShaderString
import com.kyant.backdrop.RoundedRectRefractionWithDispersionShaderString
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

/** Lens-local coordinates sample an existing source image at an explicit origin.
 * The original optical programs remain unchanged. This is a fixed-DPR fixture,
 * not a generic scene transform or a renderer for arbitrary Compose layers.
 */
internal val PositionAdapterSource = """
    uniform shader source;
    uniform float2 origin;
    half4 main(float2 p) { return source.eval(p + origin); }
""".trimIndent()

internal class PositionedLens(
    source: Shader, x: Float, y: Float, programs: LensPrograms,
    private val reuseAdapter: Boolean = false,
) {
    private val before = programs.adapterCompilationCount
    private val adapter = if (reuseAdapter) programs.obtainPositionAdapter()
        else RuntimeEffect.makeForShader(PositionAdapterSource)
    val adapterCompilations = if (reuseAdapter) programs.adapterCompilationCount - before else 1
    private val builders = mutableListOf<RuntimeShaderBuilder>()
    private val shaders = mutableListOf<Shader>()
    private val lensBefore = programs.compilationCount
    val builderCount: Int get() = builders.size
    val lensCompilations: Int
    val refraction: Shader
    val dispersion: Shader

    init {
        try {
            val input = RuntimeShaderBuilder(adapter).also { builders.add(it) }.run {
                child("source", source)
                uniform("origin", x, y)
                makeShader().also { shaders.add(it) }
            }
            fun lens(code: String, chromatic: Boolean): Shader =
                RuntimeShaderBuilder(programs.obtain(code)).also { builders.add(it) }.run {
                    child("content", input)
                    uniform("size", 128f, 80f)
                    uniform("offset", 0f, 0f)
                    uniform("cornerRadii", 16f, 16f, 16f, 16f)
                    uniform("refractionHeight", 12f)
                    uniform("refractionAmount", -16f)
                    uniform("depthEffect", 0f)
                    if (chromatic) uniform("chromaticAberration", 1f)
                    makeShader().also { shaders.add(it) }
                }
            refraction = lens(RoundedRectRefractionShaderString, false)
            dispersion = lens(RoundedRectRefractionWithDispersionShaderString, true)
            lensCompilations = programs.compilationCount - lensBefore
        } catch (failure: Throwable) {
            close()
            throw failure
        }
    }

    fun close() {
        shaders.asReversed().forEach { it.close() }
        builders.asReversed().forEach { it.close() }
        if (!reuseAdapter) adapter.close()
    }
}
