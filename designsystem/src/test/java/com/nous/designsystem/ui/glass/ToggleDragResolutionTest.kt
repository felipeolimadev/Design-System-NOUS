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
}
