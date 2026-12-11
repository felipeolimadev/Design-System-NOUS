package com.felipeserver.nous.designsystem.spatial

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlinx.browser.document
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// Opaque procedural materials are independent from Haze and transparency preferences.
internal val LocalWebProceduralEnabled = staticCompositionLocalOf { true }
// Reference-only finish selection; production default follows the canonical surface role.
internal val LocalWebMaterialFinish = staticCompositionLocalOf<String?> { null }

internal object WebShaderBackend {
    // One immutable compiled effect per document; drawWithCache owns size/palette-specific brushes.
    private var cachedProgram: String? = null
    private var cachedEffect: Result<RuntimeEffect>? = null

    fun make(program: String, pigment: Color, width: Float, height: Float, density: Float,
        kind: Float, preset: FloatArray, rough: Float, dark: Float, high: Float, low: Float,
        black: Float, white: Float): Shader {
        if (cachedProgram != program) {
            cachedProgram = program
            cachedEffect = runCatching { RuntimeEffect.makeForShader(program) }
        }
        val effect = checkNotNull(cachedEffect).getOrThrow()
        val builder = RuntimeShaderBuilder(effect)
        try {
            val srgb = pigment.convert(ColorSpaces.Srgb)
            builder.uniform("pigment", srgb.red, srgb.green, srgb.blue, srgb.alpha)
            builder.uniform("extent", width, height)
            builder.uniform("pixelDensity", density.coerceAtLeast(.5f))
            builder.uniform("kind", kind)
            builder.uniform("preset", preset)
            builder.uniform("finish", rough, dark, high, low)
            builder.uniform("safe", black, white)
            return builder.makeShader().asComposeShader()
        } finally {
            builder.close()
        }
    }
}

// The marker certifies that the brush reached the draw path, not pixel parity.
// Browser QA independently compares actual screenshots against the canonical fallback.
private fun report(material: SpatialMaterial, finish: String, status: String) {
    val root = document.documentElement ?: return
    val attribute = "data-nous-shader-" + material.name.lowercase() + "-" + finish.lowercase()
    if (root.getAttribute(attribute) != status) root.setAttribute(attribute, status)
}

internal fun Modifier.webProceduralMaterial(material: SpatialMaterial, finish: String,
    dark: Boolean, pigment: Color, foreground: Color, secondary: Color): Modifier = drawWithCache {
    val eligible = size.width > 0f && size.height > 0f &&
        size.width * size.height <= 1500000f && density.isFinite() && density > 0f
    val shader = if (eligible) SpatialProceduralMaterials.create(material, finish, dark, pigment,
        foreground, secondary, density, size.width/density, size.height/density) else null
    val brush = shader?.let { ShaderBrush(it) }
    onDrawBehind {
        if (brush != null) {
            val result = runCatching { drawRect(brush) }
            report(material, finish, if (result.isSuccess) "drawn" else "fallback")
        } else report(material, finish, "fallback")
    }
}
