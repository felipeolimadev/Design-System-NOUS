package com.felipeserver.nous.designsystem.spatial

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousPalette
import com.felipeserver.nous.designsystem.foundation.NousGeneratedTokens
import com.felipeserver.nous.designsystem.materials.NousGlassStyle
import com.felipeserver.nous.designsystem.materials.NousMaterial
import com.felipeserver.nous.designsystem.materials.NousOpticalQuality

/** Candidate solid finishes. No new renderer or public Haze dependency.
 * Light always comes from the upper edge; the gradient stays behind content.
 * Gradient strengths resolve from generated experimental tokens; visual approval remains pending. */
@Immutable
internal data class SpatialFinish(
    val base: Color,
    val foreground: Color,
    val top: Color,
    val bottom: Color,
    val border: Color?,
    val elevation: Int
)

internal object SpatialFinishPolicy {
    fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
    }

    fun resolve(material: SpatialMaterial, layer: SpatialLayer, palette: NousPalette,
        art: SpatialArtProfile): SpatialFinish {
        val dark = palette.canvas.luminance() < .5f
        val raised = layer == SpatialLayer.Navigation || layer == SpatialLayer.Contextual
        val base = when (material) {
            SpatialMaterial.Paper -> palette.canvas
            SpatialMaterial.Graphite -> NousDarkPalette.surface
            SpatialMaterial.Mineral -> palette.olive
            else -> palette.surface
        }
        val foreground = when (material) {
            SpatialMaterial.Graphite -> NousDarkPalette.ink
            SpatialMaterial.Mineral -> if (dark) palette.canvas else palette.surface
            else -> palette.ink
        }
        val strengths = when (material) {
            SpatialMaterial.Paper -> NousGeneratedTokens.spatialMaterialPaperTop to NousGeneratedTokens.spatialMaterialPaperBottom
            SpatialMaterial.Porcelain -> (if (dark) NousGeneratedTokens.spatialMaterialPorcelainDarkTop else NousGeneratedTokens.spatialMaterialPorcelainLightTop) to NousGeneratedTokens.spatialMaterialPorcelainBottom
            SpatialMaterial.Graphite -> NousGeneratedTokens.spatialMaterialGraphiteTop to NousGeneratedTokens.spatialMaterialGraphiteBottom
            SpatialMaterial.Mineral -> NousGeneratedTokens.spatialMaterialMineralTop to NousGeneratedTokens.spatialMaterialMineralBottom
            // Opaque substitutes for optical materials. No simulated transparency.
            SpatialMaterial.Frost -> NousGeneratedTokens.spatialMaterialFrostTop to NousGeneratedTokens.spatialMaterialFrostBottom
            SpatialMaterial.Optical -> NousGeneratedTokens.spatialMaterialOpticalTop to NousGeneratedTokens.spatialMaterialOpticalBottom
        }
        fun safeTint(tint: Color, strength: Float): Color {
            val candidate = tint.copy(alpha = strength).compositeOver(base)
            return if (contrast(foreground, candidate) >= 4.5f) candidate else base
        }
        val elevation = when {
            layer == SpatialLayer.Canvas || material == SpatialMaterial.Paper -> 0
            raised -> art.navigationElevation
            material == SpatialMaterial.Porcelain && layer == SpatialLayer.Content -> 1
            else -> 0
        }
        val border = when (material) {
            SpatialMaterial.Paper -> null
            SpatialMaterial.Graphite -> NousDarkPalette.border
            SpatialMaterial.Mineral -> null
            else -> palette.border
        }
        return SpatialFinish(base, foreground, safeTint(Color.White, strengths.first),
            safeTint(Color.Black, strengths.second), border, elevation)
    }
}

/** Experimental optical settings independent of legacy presets. Scrim is
 * composited ABOVE the sampled glass, BELOW content; it is not a GPU sample.
 * Bound contrast for opaque sRGB backdrops by testing black and white, which
 * bound every channel after source-over. This model does not certify actual
 * device pixels, disabled controls, custom foregrounds, or HDR rendering. */
@Immutable
internal data class SpatialOpticalFinish(
    val material: NousMaterial,
    val style: NousGlassStyle,
    val scrim: Color
)

internal object SpatialOpticalPolicy {
    fun resolve(material: SpatialMaterial, quality: NousOpticalQuality,
        palette: NousPalette): SpatialOpticalFinish? {
        if (quality == NousOpticalQuality.Opaque) return null
        val (kind, diffusion, refraction) = when (material) {
            SpatialMaterial.Frost -> Triple(NousMaterial.Regular, NousGeneratedTokens.spatialMaterialFrostDiffusion, NousGeneratedTokens.spatialMaterialFrostRefraction)
            SpatialMaterial.Optical -> Triple(NousMaterial.Thin, NousGeneratedTokens.spatialMaterialOpticalDiffusion, NousGeneratedTokens.spatialMaterialOpticalRefraction)
            else -> return null
        }
        val minimum = if (material == SpatialMaterial.Frost) NousGeneratedTokens.spatialMaterialFrostMinimumScrim else NousGeneratedTokens.spatialMaterialOpticalMinimumScrim
        val veil = safeScrim(palette.ink, palette.surface, minimum) ?: return null
        return SpatialOpticalFinish(kind,
            NousGlassStyle(if (quality == NousOpticalQuality.Balanced) diffusion * NousGeneratedTokens.spatialMaterialBalancedDiffusionScale else diffusion,
                if (quality == NousOpticalQuality.Balanced) refraction * NousGeneratedTokens.spatialMaterialBalancedRefractionScale else refraction), veil)
    }

    /** Null means even the solid base cannot meet the conservative target. */
    fun safeScrim(foreground: Color, base: Color, minimum: Float): Color? {
        require(minimum in 0f..1f)
        if (SpatialFinishPolicy.contrast(foreground, base) < 4.6f) return null
        fun acceptable(alpha: Float): Boolean {
            val veil = base.copy(alpha = alpha)
            val black = veil.compositeOver(Color.Black)
            val white = veil.compositeOver(Color.White)
            // Opposite luminance sides can conceal an intermediate low-contrast
            // background even when both endpoints meet the ratio separately.
            val l = foreground.luminance()
            if (l in black.luminance()..white.luminance()) return false
            return SpatialFinishPolicy.contrast(foreground, black) >= 4.6f &&
                SpatialFinishPolicy.contrast(foreground, white) >= 4.6f
        }
        if (acceptable(minimum)) return base.copy(alpha = minimum)
        var low = minimum
        var high = 1f
        repeat(14) {
            val mid = (low + high) / 2f
            if (acceptable(mid)) high = mid else low = mid
        }
        return base.copy(alpha = high)
    }
}
