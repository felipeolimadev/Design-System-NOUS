package com.nous.designsystem.ui.glass

import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousActivityBeamTest {
    @Test fun wrapsAtLapWithoutJump() {
        assertEquals(.02f, advanceBeamPhase(.98f, .04f, 1f), .00001f)
    }
    @Test fun ignoresLongFrameGap() {
        assertEquals(.3f, advanceBeamPhase(.2f, 10f, 1f), .00001f)
        assertEquals(.2f, advanceBeamPhase(.2f, -1f, 1f), .00001f)
    }
    @Test fun headAndTailDissipate() {
        assertEquals(0f, beamEnvelope(0f), 0f)
        assertEquals(0f, beamEnvelope(1f), 0f)
        assertTrue(beamEnvelope(.85f) > beamEnvelope(.3f))
    }
    @Test fun invalidStyleRejected() {
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(length = 0f) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(thickness = 0.dp) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(speed = Float.NaN) }
    }
}
