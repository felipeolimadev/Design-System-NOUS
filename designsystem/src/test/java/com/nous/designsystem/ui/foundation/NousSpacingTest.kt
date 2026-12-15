package com.nous.designsystem.ui.foundation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousSpacingTest {
    @Test fun defaultMatchesLegacyRowAndFieldSpacing() {
        val spacing = NousSpacing()
        assertEquals(18.dp, spacing.rowHorizontal)
        assertEquals(9.dp, spacing.rowVertical)
        assertEquals(14.dp, spacing.rowIconGap)
        assertEquals(8.dp, spacing.rowValueGap)
        assertEquals(16.dp, spacing.fieldHorizontal)
        assertEquals(14.dp, spacing.fieldVertical)
        assertNull(spacing.rowMinHeight)
        assertNull(spacing.fieldMinHeight)
    }
    @Test fun explicitDensityDoesNotMutateAnotherScope() {
        val original = NousSpacing()
        val compact = original.copy(rowHorizontal = 12.dp, rowVertical = 6.dp, rowMinHeight = 48.dp)
        val spacious = original.copy(rowHorizontal = 22.dp, rowVertical = 14.dp, rowMinHeight = 60.dp)
        assertEquals(18.dp, original.rowHorizontal)
        assertEquals(12.dp, compact.rowHorizontal)
        assertEquals(60.dp, spacious.rowMinHeight)
    }
    @Test fun invalidSpacingAndUndersizedExplicitTargetsAreRejected() {
        for (bad in listOf((-1).dp, Dp.Unspecified, Float.POSITIVE_INFINITY.dp)) {
            try { NousSpacing(rowHorizontal = bad); fail("Invalid spacing accepted") }
            catch (_: IllegalArgumentException) {}
        }
        try { NousSpacing(fieldMinHeight = 47.dp); fail("Undersized field target accepted") }
        catch (_: IllegalArgumentException) {}
        try { NousSpacing(rowMinHeight = 47.dp); fail("Undersized row target accepted") }
        catch (_: IllegalArgumentException) {}
    }
}
