package com.nous.designsystem.ui.glass

import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousActivityBeamTest {
    @Test fun wrapsAtLapWithoutJump() {
        assertEquals(.02f, advanceBeamPhase(.98f, .04f, 1f), .00001f)
    }
    @Test fun keepsWallClockLapThroughSlowFrames() {
        assertEquals(.2f, advanceBeamPhase(.2f, 10f, 1f), .00001f)
        assertEquals(.2f, advanceBeamPhase(.2f, -1f, 1f), .00001f)
    }
    @Test fun headAndTailDissipate() {
        assertEquals(0f, beamEnvelope(0f), 0f)
        assertEquals(0f, beamEnvelope(1f), 0f)
        assertTrue(beamEnvelope(.85f) > beamEnvelope(.3f))
    }
    @Test fun upstreamOrbitPreset() {
        val large = NousBeamStyle.ReferenceLarge
        assertEquals(.36f, large.length, 0f)
        assertEquals(20.dp, large.glow)
        assertEquals(2400, large.lapMillis)
        assertEquals(600, large.enterMillis)
        assertEquals(600, large.exitMillis)
        assertEquals(4.dp, NousBeamStyle.ReferenceSmall.glow)
        assertEquals(.5f, NousBeamStyle.ReferenceSmall.length, 0f)
        assertEquals(5, NousBeamReferencePalette.Colorful.size)
    }
    @Test fun invalidStyleRejected() {
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(length = 0f) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(thickness = 0.dp) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(speed = Float.NaN) }
    }
}
