package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class SliderAccessibilityTest {
    @Test fun requestedProgressClampsToRange() {
        assertEquals(10f, accessibleSliderTarget(5f, 20f, 0f..10f))
        assertEquals(0f, accessibleSliderTarget(5f, -3f, 0f..10f))
        assertEquals(6f, accessibleSliderTarget(5f, 6f, 0f..10f))
    }

    @Test fun unchangedProgressDoesNotDispatchAction() {
        assertNull(accessibleSliderTarget(5f, 5f, 0f..10f))
        assertNull(accessibleSliderTarget(10f, 11f, 0f..10f))
    }

    @Test fun malformedRangeAndNonfiniteRequestsAreRejected() {
        assertFalse(validAccessibleSliderRange(2f..2f))
        assertFalse(validAccessibleSliderRange(3f..1f))
        assertFalse(validAccessibleSliderRange(0f..Float.POSITIVE_INFINITY))
        assertNull(accessibleSliderTarget(0f, Float.NaN, 0f..1f))
        assertNull(accessibleSliderTarget(Float.NaN, .5f, 0f..1f))
        assertNull(accessibleSliderTarget(0f, .5f, 2f..2f))
    }
}
