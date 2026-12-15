package com.nous.designsystem.ui.glass

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class GlassTabsOptimizationTest {
    @Test fun onlyExplicitOpaqueSelectionIsEligible() {
        assertFalse(canSkipTabSelectionOptics(false, Color.White))
        assertTrue(canSkipTabSelectionOptics(true, Color.White))
        assertFalse(canSkipTabSelectionOptics(true, Color.White.copy(alpha = .92f)))
        assertFalse(canSkipTabSelectionOptics(true, Color.Transparent))
        assertFalse(canSkipTabSelectionOptics(true, Color.Unspecified))
    }
}
