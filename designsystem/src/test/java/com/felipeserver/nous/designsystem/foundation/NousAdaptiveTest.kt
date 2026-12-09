package com.felipeserver.nous.designsystem.foundation

import org.junit.Assert.assertEquals
import org.junit.Test

class NousAdaptiveTest {
    @Test fun widthBoundaries() {
        assertEquals(NousWidthClass.Compact, nousWidthClass(599))
        assertEquals(NousWidthClass.Medium, nousWidthClass(600))
        assertEquals(NousWidthClass.Medium, nousWidthClass(839))
        assertEquals(NousWidthClass.Expanded, nousWidthClass(840))
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeWidth() { nousWidthClass(-1) }
}
