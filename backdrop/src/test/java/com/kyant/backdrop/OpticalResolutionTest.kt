package com.kyant.backdrop

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.*
import org.junit.Test

class OpticalResolutionTest {
    @Test fun targetDimensionsFollowLinearResolution() {
        val source = IntSize(800, 400)
        assertEquals(source, OpticalResolution.Full.captureExtent(source))
        assertEquals(IntSize(600, 300), OpticalResolution.ThreeQuarters.captureExtent(source))
        assertEquals(IntSize(400, 200), OpticalResolution.Half.captureExtent(source))
        assertEquals(IntSize(200, 100), OpticalResolution.Quarter.captureExtent(source))
    }

    @Test fun roundsUpAndDoesNotDropNonEmptyEdges() {
        assertEquals(IntSize(3, 2), OpticalResolution.Quarter.captureExtent(IntSize(9, 5)))
        assertEquals(IntSize(1, 1), OpticalResolution.Quarter.captureExtent(IntSize(1, 1)))
        assertEquals(IntSize(0, 1), OpticalResolution.Half.captureExtent(IntSize(0, 1)))
    }
}
