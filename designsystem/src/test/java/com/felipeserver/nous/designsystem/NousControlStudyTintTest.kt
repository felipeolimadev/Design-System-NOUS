package com.felipeserver.nous.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.felipeserver.nous.designsystem.components.nousStudyTint
import com.felipeserver.nous.designsystem.components.nousInstrumentTone
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import com.felipeserver.nous.designsystem.spatial.resolveNousDialCrownFinish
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

    @Test fun compressedAndRestingBrushesKeepInkContrastAcrossContact() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            val base = palette.surface
            val ink = palette.ink
            val restTop = nousStudyTint(base, ink, Color.White, .06f)
            val pressTop = nousStudyTint(base, ink, Color.Black, .08f)
            val restBottom = nousStudyTint(base, ink, Color.Black, .05f)
            val pressBottom = nousStudyTint(base, ink, Color.White, .045f)
            for (step in 0..100) {
                val at = step / 100f
                for (tone in listOf(lerp(restTop, pressTop, at), lerp(restBottom, pressBottom, at))) {
                    assertTrue(SpatialFinishPolicy.contrast(ink, tone) >= 4.5f)
                }
            }
        }
    }

    @Test fun instrumentReliefPreservesSignalAcrossContact() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            val index = if (SpatialFinishPolicy.contrast(palette.canvas, palette.olive) >= 3f)
                palette.canvas else palette.ink
            for ((base, signal) in listOf(palette.surface to palette.olive, palette.olive to index,
                palette.muted to palette.ink)) {
                val light = nousInstrumentTone(base, signal, Color.White, .19f)
                val shade = nousInstrumentTone(base, signal, Color.Black, .20f)
                val floor = minOf(3f, SpatialFinishPolicy.contrast(base, signal))
                for (step in 0..100) {
                    val at = step / 100f
                    for (tone in listOf(lerp(base, light, at), lerp(base, shade, at))) {
                        assertTrue(SpatialFinishPolicy.contrast(signal, tone) + .0001f >= floor)
                    }
                }
            }
        }
    }

    @Test fun quietCrownKeepsTextAndIndexReadableAcrossRelief() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            val finish = resolveNousDialCrownFinish(palette)
            assertTrue(SpatialFinishPolicy.contrast(finish.tick, palette.canvas) >= 3f)
            assertTrue(SpatialFinishPolicy.contrast(finish.tick, palette.surface) >= 3f)
            for (i in 0..100) {
                val t = i / 100f
                for (tone in listOf(lerp(palette.surface, finish.light, t),
                    lerp(palette.surface, finish.shade, t))) {
                    assertTrue(SpatialFinishPolicy.contrast(palette.ink, tone) >= 4.5f)
                    assertTrue(SpatialFinishPolicy.contrast(finish.index, tone) >= 3f)
                }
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
