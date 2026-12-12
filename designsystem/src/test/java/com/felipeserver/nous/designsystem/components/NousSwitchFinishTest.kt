package com.felipeserver.nous.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import org.junit.Assert.*
import org.junit.Test

class NousSwitchFinishTest {
    private val custom = NousLightPalette.copy(
        canvas = Color(0xFF777777), surface = Color(0xFF787878),
        muted = Color(0xFF797979), olive = Color(0xFF767676),
        ink = Color(0xFF757575), secondary = Color(0xFF747474))

    @Test fun switchMarksFollowTheirDetentsAndNeverOverlap() {
        assertEquals(1f, nousSwitchGlyphAlpha(0f, checkedGlyph = false), 0f)
        assertEquals(0f, nousSwitchGlyphAlpha(0f, checkedGlyph = true), 0f)
        assertEquals(1f, nousSwitchGlyphAlpha(1f, checkedGlyph = true), 0f)
        assertEquals(0f, nousSwitchGlyphAlpha(1f, checkedGlyph = false), 0f)
        assertEquals(0f, nousSwitchGlyphAlpha(.5f, checkedGlyph = true), 0f)
        assertEquals(0f, nousSwitchGlyphAlpha(.5f, checkedGlyph = false), 0f)
        for (step in 0..100) {
            val position = step / 100f
            val before = nousSwitchGlyphAlpha(position, checkedGlyph = false)
            val after = nousSwitchGlyphAlpha(position, checkedGlyph = true)
            assertTrue("Overlapping marks at $position", before == 0f || after == 0f)
        }
    }

    @Test fun activeThumbEdgeAndCueRemainDistinctInOpaquePalettes() {
        for (p in listOf(NousLightPalette, NousDarkPalette, custom))
            for (checked in listOf(false, true))
                for (tactile in listOf(false, true)) {
                    val f = resolveNousSwitchFinish(p, checked, true, tactile)
                    val track = if (checked) p.olive else p.muted
                    val top = Color.Black.copy(alpha = if (tactile) .10f else .065f).compositeOver(track)
                    for (bg in listOf(track, top)) {
                        assertTrue("thumb or edge", SpatialFinishPolicy.contrast(f.outline ?: f.thumb, bg) >= 3f)
                    }
                    assertTrue("check", SpatialFinishPolicy.contrast(f.glyph, f.thumb) >= 3f)
                    assertTrue("ring", SpatialFinishPolicy.contrast(f.ring, f.thumb) >= 3f)
                }
    }

    @Test fun offThumbUsesPigmentRatherThanConcentricOutline() {
        for (p in listOf(NousLightPalette, NousDarkPalette, custom))
            for (tactile in listOf(false, true)) {
                val f = resolveNousSwitchFinish(p, false, true, tactile)
                val top = Color.Black.copy(alpha = if (tactile) .10f else .065f).compositeOver(p.muted)
                assertNull("resting OFF disk must not need an extra ring", f.outline)
                for (bg in listOf(top, p.muted))
                    assertTrue(SpatialFinishPolicy.contrast(f.thumb, bg) >= 3.2f)
                assertTrue(SpatialFinishPolicy.contrast(f.ring, f.thumb) >= 3f)
            }
    }

    @Test fun disabledThumbRemainsNeutralWithRecognizableCue() {
        for (p in listOf(NousLightPalette, NousDarkPalette, custom))
            for (checked in listOf(false, true))
                for (tactile in listOf(false, true)) {
                    val f = resolveNousSwitchFinish(p, checked, false, tactile)
                    assertEquals(p.surface, f.thumb)
                    assertNull(f.outline)
                    assertTrue(SpatialFinishPolicy.contrast(f.glyph, f.thumb) >= 3f)
                    assertTrue(SpatialFinishPolicy.contrast(f.ring, f.thumb) >= 3f)
                }
    }
}
