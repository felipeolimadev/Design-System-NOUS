package com.felipeserver.nous.designsystem

import com.felipeserver.nous.designsystem.spatial.*
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import org.junit.Assert.*
import org.junit.Test

class SpatialArtPolicyTest {
    @Test fun directionsDifferForEveryProduct() {
        NousProductProfile.entries.forEach { product ->
            val profiles = SpatialDirection.entries.map { SpatialArtPolicy.resolve(it, product) }
            assertEquals(3, profiles.toSet().size)
            assertTrue(profiles.all { it.displayLine > it.displaySize && it.panelRadius > it.contentRadius })
        }
    }

    @Test fun tactileUsesFunctionalTypographyAndSpatialHasLargerPanels() {
        val product = NousProductProfile.Editorial
        val editorial = SpatialArtPolicy.resolve(SpatialDirection.Editorial, product)
        val spatial = SpatialArtPolicy.resolve(SpatialDirection.Spatial, product)
        val tactile = SpatialArtPolicy.resolve(SpatialDirection.Tactile, product)
        assertTrue(tactile.technicalHeadlines)
        assertFalse(editorial.technicalHeadlines)
        assertTrue(spatial.panelRadius > editorial.panelRadius)
        assertTrue(spatial.navigationElevation > editorial.navigationElevation)
    }
}
