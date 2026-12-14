package com.felipeserver.nous.designsystem.materials

import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.spatial.*
import org.junit.Assert.*
import org.junit.Test

class NousRenderPlanTest {
    private val art = SpatialArtPolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial)
    private val caps = Capabilities(optical = true, procedural = true, sameHost = true,
        accelerated = true, lowMemory = false)
    private val bounded = BackdropRange(0f, 1f, 0f, 1L, 100L, true)
    private val base = SurfaceIntent(SpatialMaterial.Porcelain, SpatialLayer.Content,
        NousOpticalQuality.Full, 1000, 1500, 2f, NousLightPalette, art, RenderProfile.Spatial)

    @Test fun proceduralBoundaryUsesLongAndNeverBecomesGlass() {
        for (material in listOf(SpatialMaterial.Paper, SpatialMaterial.Porcelain,
            SpatialMaterial.Graphite, SpatialMaterial.Mineral)) {
            val request = base.copy(material = material)
            assertEquals(Path.Procedural, resolvePlan(request, caps, null).path)
            assertEquals("procedural-area", resolvePlan(request.copy(widthPx = 1, heightPx = 1_500_001), caps, null).reason)
            assertEquals(Path.Solid, resolvePlan(request.copy(widthPx = Int.MAX_VALUE, heightPx = Int.MAX_VALUE), caps, null).path)
            assertEquals(Path.Solid, resolvePlan(request.copy(widthPx = 0), caps, null).path)
            assertEquals(Path.Procedural, resolvePlan(request.copy(widthPx = 1, heightPx = 1), caps, null).path)
            for (density in listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY))
                assertEquals("invalid-extent", resolvePlan(request.copy(density = density), caps, null).reason)
        }
    }

    @Test fun incapableNeverGetsAnEffectAndNoDoublePath() {
        for (material in SpatialMaterial.entries) for (layer in SpatialLayer.entries)
            for (quality in NousOpticalQuality.entries) for (palette in listOf(NousLightPalette, NousDarkPalette)) {
                val request = base.copy(material = material, layer = layer, quality = quality, palette = palette)
                val previous = resolvePlan(request, caps, bounded)
                val unavailable = caps.copy(optical = false, procedural = false, accelerated = false)
                assertEquals(Path.Solid, resolvePlan(request, unavailable, bounded, previous).path)
                assertEquals(Path.Solid, resolvePlan(request.copy(reduceTransparency = true), caps, bounded, previous).path)
                if (material == SpatialMaterial.Frost || material == SpatialMaterial.Optical) {
                    assertNotEquals(Path.Procedural, previous.path)
                    assertEquals(Path.Solid, resolvePlan(request, caps.copy(sameHost = false), bounded, previous).path)
                    assertEquals(Path.Solid, resolvePlan(request, caps, null, previous).path)
                    assertEquals(Path.Solid, resolvePlan(request.copy(highContrast = true), caps, bounded, previous).path)
                } else assertNotEquals(Path.Glass, previous.path)
            }
    }

    @Test fun referenceAndSpatialKeepExistingQualityAndConservativeProtection() {
        for (material in listOf(SpatialMaterial.Frost, SpatialMaterial.Optical))
            for (palette in listOf(NousLightPalette, NousDarkPalette))
                for (quality in listOf(NousOpticalQuality.Full, NousOpticalQuality.Balanced)) {
                    val request = base.copy(material = material, layer = SpatialLayer.Navigation, quality = quality, palette = palette)
                    val existing = requireNotNull(SpatialOpticalPolicy.resolve(material, quality, palette))
                    val plan = resolvePlan(request, caps, bounded)
                    assertEquals(Path.Glass, plan.path)
                    assertEquals(existing.scrim.alpha, plan.protection, 0f)
                    assertEquals(palette.ink, plan.ink)
                    val reference = resolvePlan(request.copy(profile = RenderProfile.Reference), caps, bounded)
                    assertEquals(if (material == SpatialMaterial.Frost) maxOf(.8f, existing.scrim.alpha) else existing.scrim.alpha, reference.protection, 0f)
                    val low = resolvePlan(request, caps.copy(lowMemory = true), bounded)
                    assertEquals(if (quality == NousOpticalQuality.Full) Path.Solid else Path.Glass, low.path)
                }
    }

    @Test fun badBackgroundAndUnsafeEstimatedColorImmediatelyInvalidatePreviousGlass() {
        val request = base.copy(material = SpatialMaterial.Frost, layer = SpatialLayer.Contextual)
        val old = resolvePlan(request, caps, bounded)
        assertEquals(Path.Glass, old.path)
        for (bg in listOf(bounded.copy(bounded = false), bounded.copy(minY = Float.NaN),
            bounded.copy(maxY = -.1f), bounded.copy(minY = .9f, maxY = .1f),
            bounded.copy(busy = Float.POSITIVE_INFINITY), bounded.copy(generation = -1L)))
            assertEquals("unknown-backdrop", resolvePlan(request, caps, bg, old).reason)
        assertEquals("contrast", resolvePlan(request.copy(estimatedBackdrop = old.ink), caps, bounded, old).reason)
        assertEquals(Path.Solid, resolvePlan(request.copy(estimatedBackdrop = Color.White), caps, null, old).path)
    }
}
