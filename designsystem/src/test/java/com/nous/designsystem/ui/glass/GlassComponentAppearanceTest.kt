package com.nous.designsystem.ui.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.junit.Assert.*
import org.junit.Test

class GlassComponentAppearanceTest {
    @Test fun defaultLeavesAllLegacyRolesUnspecified() {
        val a = GlassComponentAppearance()
        assertNull(a.body); assertNull(a.bodyStrong); assertNull(a.headline); assertNull(a.title)
        assertNull(a.label); assertNull(a.eyebrow); assertNull(a.fieldShape); assertNull(a.actionShape)
        assertNull(a.scrim); assertNull(a.rowLabelMaxLines)
    }
    @Test fun partialOverridePreservesOtherDefaults() {
        val a = GlassComponentAppearance(body = TextStyle(fontSize = 16.sp), scrim = Color.Black, rowLabelMaxLines = 2)
        assertEquals(16.sp, a.body?.fontSize)
        assertEquals(Color.Black, a.scrim)
        assertEquals(2, a.rowLabelMaxLines)
        assertNull(a.fieldShape); assertNull(a.headline)
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidMaxLinesRejected() { GlassComponentAppearance(rowLabelMaxLines = 0) }
}
