package com.felipeserver.nous.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.spatial.*
import org.junit.Assert.*
import org.junit.Test

class SpatialOpticalPolicyTest {
    @Test fun glassPresetsDifferAndBalancedReducesEffects() {
        for (p in listOf(NousLightPalette, NousDarkPalette)) {
            val frost = requireNotNull(SpatialOpticalPolicy.resolve(SpatialMaterial.Frost, NousOpticalQuality.Full, p))
            val clear = requireNotNull(SpatialOpticalPolicy.resolve(SpatialMaterial.Optical, NousOpticalQuality.Full, p))
            val balanced = requireNotNull(SpatialOpticalPolicy.resolve(SpatialMaterial.Optical, NousOpticalQuality.Balanced, p))
            assertEquals(NousMaterial.Regular, frost.material)
            assertEquals(NousMaterial.Thin, clear.material)
            assertTrue(frost.style.diffusion > clear.style.diffusion)
            assertTrue(clear.style.refraction > frost.style.refraction)
            assertTrue(balanced.style.diffusion < clear.style.diffusion)
            assertTrue(balanced.style.refraction < clear.style.refraction)
            assertNull(SpatialOpticalPolicy.resolve(SpatialMaterial.Optical, NousOpticalQuality.Opaque, p))
            assertNull(SpatialOpticalPolicy.resolve(SpatialMaterial.Paper, NousOpticalQuality.Full, p))
        }
    }

    @Test fun protectiveVeilMaintainsContrastAcrossSrgbBackdrops() {
        for (p in listOf(NousLightPalette, NousDarkPalette))
            for (m in listOf(SpatialMaterial.Frost, SpatialMaterial.Optical)) {
                val f = requireNotNull(SpatialOpticalPolicy.resolve(m, NousOpticalQuality.Full, p))
                for (r in 0..4) for (g in 0..4) for (b in 0..4) {
                    val bg = Color(r / 4f, g / 4f, b / 4f)
                    assertTrue("$m against $bg", SpatialFinishPolicy.contrast(p.ink, f.scrim.compositeOver(bg)) >= 4.5f)
                }
            }
    }

    @Test fun invalidSolidContrastRejectsOptics() {
        assertNull(SpatialOpticalPolicy.safeScrim(Color.Black, Color.Black, .2f))
        assertNull(SpatialOpticalPolicy.safeScrim(Color.White, Color.White, .5f))
    }
}
