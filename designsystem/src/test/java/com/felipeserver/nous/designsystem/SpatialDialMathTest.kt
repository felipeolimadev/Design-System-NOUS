package com.felipeserver.nous.designsystem

import com.felipeserver.nous.designsystem.spatial.SpatialDialMath
import org.junit.Assert.assertEquals
import org.junit.Test

class SpatialDialMathTest {
    @Test fun snapClampsAndQuantizes() {
        assertEquals(100f, SpatialDialMath.snap(103f, 50f..400f, 10f), .001f)
        assertEquals(50f, SpatialDialMath.snap(-10f, 50f..400f, 10f), .001f)
        assertEquals(400f, SpatialDialMath.snap(900f, 50f..400f, 10f), .001f)
    }
    @Test fun incompleteLastDetentIsReachableInBothDirections() {
        val r = 0f..95f
        assertEquals(95f, SpatialDialMath.snap(95f, r, 10f), .001f)
        assertEquals(95f, SpatialDialMath.adjacent(90f, r, 10f, true), .001f)
        assertEquals(90f, SpatialDialMath.adjacent(95f, r, 10f, false), .001f)
        assertEquals(0f, SpatialDialMath.adjacent(0f, r, 10f, false), .001f)
        assertEquals(.35f, SpatialDialMath.snap(.35f, 0f.. .35f, .1f), .001f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteValue() {
        SpatialDialMath.snap(Float.NaN, 0f..100f, 10f)
    }

    @Test fun angleEndpointsAndMidpoint() {
        assertEquals(0f, SpatialDialMath.angleValue(-1f, 1f, 0f..100f), .001f)
        assertEquals(50f, SpatialDialMath.angleValue(0f, -1f, 0f..100f), .001f)
        assertEquals(100f, SpatialDialMath.angleValue(1f, 1f, 0f..100f), .001f)
    }
}
