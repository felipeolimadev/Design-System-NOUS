package com.felipeserver.nous.designsystem

import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.spatial.*
import org.junit.Assert.*
import org.junit.Test

class SpatialFinishPolicyTest {
    private val art = SpatialArtPolicy.resolve(SpatialDirection.Spatial, NousProductProfile.Editorial)

    @Test fun solidFinishesMaintainTextContrast() {
        for (palette in listOf(NousLightPalette, NousDarkPalette))
            for (material in SpatialMaterial.entries)
                for (layer in SpatialLayer.entries) {
                    val f = SpatialFinishPolicy.resolve(material, layer, palette, art)
                    for (bg in listOf(f.base, f.top, f.bottom))
                        assertTrue("$material / $layer contrast", SpatialFinishPolicy.contrast(f.foreground, bg) >= 4.5f)
                    assertEquals(1f, f.top.alpha, 0.001f)
                    assertEquals(1f, f.bottom.alpha, 0.001f)
                }
    }

    @Test fun paperIsFlatAndNavigationHasDepth() {
        val paper = SpatialFinishPolicy.resolve(SpatialMaterial.Paper, SpatialLayer.Canvas, NousLightPalette, art)
        assertEquals(paper.base, paper.top)
        assertEquals(paper.base, paper.bottom)
        assertEquals(0, paper.elevation)
        assertNull(paper.border)
        val porcelain = SpatialFinishPolicy.resolve(SpatialMaterial.Porcelain, SpatialLayer.Content, NousLightPalette, art)
        assertNotEquals(porcelain.top, porcelain.bottom)
        val frost = SpatialFinishPolicy.resolve(SpatialMaterial.Frost, SpatialLayer.Navigation, NousLightPalette, art)
        assertEquals(art.navigationElevation, frost.elevation)
    }
}
