package com.nous.designsystem.ui.foundation

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class NousFeedbackColorsTest {
    @Test fun emptyScopePreservesDefaults() {
        val colors = NousFeedbackColors()
        assertNull(colors.rowIcon)
        assertNull(colors.focusRing)
        assertNull(colors.destructive)
        assertNull(colors.fieldError)
        assertEquals(Color.Red, resolveFeedbackColor(null, null, colors.destructive, Color.Red))
    }

    @Test fun precedenceKeepsExplicitAndLegacyOverrides() {
        assertEquals(Color.Green, resolveFeedbackColor(Color.Green, Color.Blue, Color.Cyan, Color.Red))
        assertEquals(Color.Blue, resolveFeedbackColor(null, Color.Blue, Color.Cyan, Color.Red))
        assertEquals(Color.Cyan, resolveFeedbackColor(null, null, Color.Cyan, Color.Red))
    }

    @Test fun feedbackColorsAreIndependentOfActionFillAndRejectInvisibleTokens() {
        val original = NousFeedbackColors(rowIcon = Color.Green, focusRing = Color.Blue)
        val updated = original.copy(fieldError = Color.Red)
        assertEquals(Color.Green, updated.rowIcon)
        assertEquals(Color.Blue, updated.focusRing)
        assertNull(original.fieldError)
        for (bad in listOf(Color.Unspecified, Color.Transparent)) {
            try { NousFeedbackColors(focusRing = bad); fail("Invisible focus token accepted") }
            catch (_: IllegalArgumentException) {}
        }
    }
}
