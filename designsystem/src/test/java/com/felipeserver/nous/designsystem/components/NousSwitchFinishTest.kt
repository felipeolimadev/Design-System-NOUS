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

    @Test fun contrastHoldsAsTheDiskCrossesBothDetents() {
        for (palette in listOf(NousLightPalette, NousDarkPalette, custom)) {
            for (tactile in listOf(false, true)) {
                val paint = NousSwitchMotionPaint(palette, enabled = true, tactile = tactile)
                for (step in 0..100) {
                    val position = step / 100f
                    val track = paint.track(position)
                    val face = paint.face(position)
                    val edge = paint.edge(position, face)
                    for (background in listOf(track, paint.shade.compositeOver(track))) {
                        val fillRatio = SpatialFinishPolicy.contrast(face, background)
                        val edgeRatio = if (edge == null) 0f
                            else SpatialFinishPolicy.contrast(edge.compositeOver(background), background)
                        assertTrue("Disk at $position needs a distinct edge", maxOf(fillRatio, edgeRatio) >= 3f)
                    }
                    for (checked in listOf(false, true)) {
                        assertTrue("Mark at $position needs a readable pigment",
                            SpatialFinishPolicy.contrast(paint.mark(position, checked), face) >= 3f)
                    }
                }
            }
        }
    }

    @Test fun reliefPreservesReadableMarksAndDiskAcrossTheTravel() {
        var changed = 0
        for (palette in listOf(NousLightPalette, NousDarkPalette, custom))
            for (tactile in listOf(false, true)) {
                val paint = NousSwitchMotionPaint(palette, enabled = true, tactile = tactile)
                for (step in 0..100) {
                    val at = step / 100f
                    val disk = paint.face(at)
                    val edge = paint.edge(at, disk)
                    val tones = paint.relief(at)
                    for (tone in listOf(disk, tones.diskLight, tones.diskShade)) {
                        assertEquals(1f, tone.alpha, .001f)
                        for (checked in listOf(false, true)) {
                            assertTrue(SpatialFinishPolicy.contrast(paint.mark(at, checked), tone) >= 3f)
                        }
                        for (bg in listOf(tones.track, tones.trackTop, tones.trackBottom)) {
                            val edgeRatio = edge?.let {
                                SpatialFinishPolicy.contrast(it.compositeOver(bg), bg)
                            } ?: 0f
                            assertTrue("relief at $at", maxOf(SpatialFinishPolicy.contrast(tone, bg), edgeRatio) >= 3f)
                        }
                    }
                    if (tones.diskLight != disk || tones.diskShade != disk ||
                        tones.trackTop != paint.shade.compositeOver(tones.track)) changed++
                }
            }
        assertTrue("Relief must change at least one eligible position", changed > 0)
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
