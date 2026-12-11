package com.felipeserver.nous.designsystem.components

import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousSemantic
import org.junit.Assert.assertTrue
import org.junit.Test

class NousFocusIndicatorTest {
    @Test fun dualEdgeAlwaysProvidesHighContrastOnOpaqueGrayscaleBackdrops() {
        for (channel in 0..255) {
            val component = channel / 255f
            val backdrop = Color(component, component, component)
            val best = maxOf(
                NousSemantic.contrast(NousFocusIndicator.outer, backdrop),
                NousSemantic.contrast(NousFocusIndicator.inner, backdrop)
            )
            assertTrue("channel=$channel contrast=$best", best >= 4.5f)
        }
    }

    @Test fun dualEdgeCoversBothNousThemesAndAccentSurfaces() {
        val surfaces = listOf(
            NousLightPalette.canvas, NousLightPalette.surface, NousLightPalette.muted,
            NousLightPalette.olive, NousLightPalette.oliveSoft, NousLightPalette.clay,
            NousDarkPalette.canvas, NousDarkPalette.surface, NousDarkPalette.muted,
            NousDarkPalette.olive, NousDarkPalette.oliveSoft, NousDarkPalette.clay
        )
        surfaces.forEach { backdrop ->
            val best = maxOf(
                NousSemantic.contrast(NousFocusIndicator.outer, backdrop),
                NousSemantic.contrast(NousFocusIndicator.inner, backdrop)
            )
            assertTrue("backdrop=$backdrop contrast=$best", best >= 4.5f)
        }
    }
}
