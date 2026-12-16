package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class ToggleDragResolutionTest {
    @Test fun tapStillTogglesControlledValue() {
        assertFalse(resolveToggleRelease(true, false, 1f))
        assertTrue(resolveToggleRelease(false, false, 0f))
    }

    @Test fun finalPointerPositionWinsInBothDirections() {
        assertFalse(resolveToggleRelease(true, true, .1f))
        assertTrue(resolveToggleRelease(false, true, .9f))
    }

    @Test fun partialDragPreservesSideOfMidpoint() {
        assertTrue(resolveToggleRelease(true, true, .6f))
        assertFalse(resolveToggleRelease(false, true, .4f))
        assertTrue(resolveToggleRelease(false, true, .5f))
    }

    @Test fun replayCapturedMoveAndReleaseSamples() {
        // Actual .39 trace: 20dp travel = 55px at 440dpi.
        val moving = advanceToggleFraction(1f, -6.5742188f, 55f, true)
        assertTrue(resolveToggleRelease(true, true, moving))
        val released = advanceToggleFraction(moving, -74.42578f, 55f, true)
        assertEquals(0f, released, 0f)
        assertFalse(resolveToggleRelease(true, true, released))
        val restored = advanceToggleFraction(
            advanceToggleFraction(0f, 6.5742188f, 55f, true), 74.42578f, 55f, true)
        assertTrue(resolveToggleRelease(false, true, restored))
    }

    @Test fun releaseOnlyDisplacementAndRtl() {
        assertFalse(resolveToggleRelease(true, true, advanceToggleFraction(1f, -81f, 55f, true)))
        assertTrue(resolveToggleRelease(false, true, advanceToggleFraction(0f, -81f, 55f, false)))
        assertFalse(resolveToggleRelease(true, true, advanceToggleFraction(1f, 81f, 55f, false)))
    }

    @Test fun zeroDeltaAndInvalidExtentPreserveFraction() {
        assertEquals(.4f, advanceToggleFraction(.4f, 0f, 55f, true), 0f)
        assertEquals(.4f, advanceToggleFraction(.4f, 5f, 0f, true), 0f)
        assertEquals(.4f, advanceToggleFraction(.4f, Float.NaN, 55f, true), 0f)
    }
}
