package com.felipeserver.nous.designsystem.spatial

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousPalette

/** Candidate solid finishes. No new renderer or public Haze dependency.
 * Light always comes from the upper edge; the gradient stays behind content.
 * All values are experimental until measured and transferred to generated tokens. */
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
            SpatialMaterial.Paper -> 0f to 0f
            SpatialMaterial.Porcelain -> (if (dark) .035f else .18f) to .025f
            SpatialMaterial.Graphite -> .06f to .10f
            SpatialMaterial.Mineral -> .075f to .045f
            // Opaque substitutes for optical materials. No simulated transparency.
            SpatialMaterial.Frost -> .04f to .025f
            SpatialMaterial.Optical -> .025f to .035f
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
