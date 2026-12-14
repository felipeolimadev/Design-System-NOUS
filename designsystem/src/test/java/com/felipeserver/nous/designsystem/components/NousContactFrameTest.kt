package com.felipeserver.nous.designsystem.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.*
import org.junit.Test

class NousContactFrameTest {
    @Test fun normalizesAndClampsOriginWithoutInferringVelocity() {
        val frame = nousContactFrame(Offset(25f, 75f), IntSize(100, 100), true, false)
        assertEquals(.25f, frame.x01, 0f)
        assertEquals(.75f, frame.y01, 0f)
        assertTrue(frame.press)
        assertEquals(0f, frame.speedDpS, 0f)
        val clamped = nousContactFrame(Offset(-1f, 200f), IntSize(100, 100), true, false)
        assertEquals(0f, clamped.x01, 0f)
        assertEquals(1f, clamped.y01, 0f)
    }
    @Test fun keyboardAndInvalidBoundsUseCenterAndCancelClearsIntent() {
        for (p in listOf(null, Offset(Float.NaN, 10f))) {
            val frame = nousContactFrame(p, IntSize(100, 100), true, false)
            assertEquals(.5f, frame.x01, 0f)
            assertEquals(.5f, frame.y01, 0f)
        }
        val cancelled = nousContactFrame(null, IntSize.Zero, true, true, cancelled = true)
        assertFalse(cancelled.press)
        assertFalse(cancelled.drag)
        assertTrue(cancelled.cancelled)
    }
}
