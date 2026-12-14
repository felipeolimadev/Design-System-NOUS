package com.felipeserver.nous.designsystem

import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.components.nousStudyTint
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import org.junit.Assert.*
import org.junit.Test

class NousControlStudyTintTest {
    @Test fun directionalFaceChangesBothEndsWithoutSacrificingInkContrast() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            val light = nousStudyTint(palette.surface, palette.ink, Color.White, .05f)
            val shade = nousStudyTint(palette.surface, palette.ink, Color.Black, .04f)
            assertNotEquals(palette.surface, light)
            assertNotEquals(palette.surface, shade)
            for (tone in listOf(light, shade)) {
                assertEquals(1f, tone.alpha, .001f)
                assertTrue(SpatialFinishPolicy.contrast(palette.ink, tone) >= 4.5f)
            }
        }
    }

    @Test fun unsafeReliefRetainsBaseRatherThanCrossingInk() {
        val base = Color.White
        val ink = Color.Black
        assertEquals(base, nousStudyTint(base, ink, Color.Black, .8f))
        // A high-contrast endpoint on the opposite side of mid-gray is not safe.
        val middle = Color(0xFF777777)
        assertEquals(Color.White, nousStudyTint(Color.White, middle, Color.Black, 1f))
    }
}
