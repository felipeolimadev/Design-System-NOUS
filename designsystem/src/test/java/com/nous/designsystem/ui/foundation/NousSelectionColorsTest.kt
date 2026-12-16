package com.nous.designsystem.ui.foundation

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class NousSelectionColorsTest {
    @Test fun missingRolesKeepIndividualLegacyColors() {
        val roles = NousSelectionColors()
        assertEquals(Color.Green, selectionAccent(roles.toggle, Color.Green))
        assertEquals(Color.Blue, selectionAccent(roles.choice, Color.Blue))
        assertEquals(Color.Green, selectionAccent(roles.choice, Color.Green))
        assertEquals(Color.Blue, selectionAccent(roles.adjustment, Color.Blue))
    }

    @Test fun rolesAreIndependentAndImmutable() {
        val original = NousSelectionColors(toggle = Color.Green, choice = Color.Blue)
        val changed = original.copy(adjustment = Color.Red)
        assertEquals(Color.Green, selectionAccent(changed.toggle, Color.Black))
        assertEquals(Color.Blue, changed.choice)
        assertNull(original.adjustment)
        assertEquals(Color.Red, changed.adjustment)
    }

    @Test fun invisibleFillsAreRejected() {
        for (bad in listOf(Color.Unspecified, Color.Transparent)) {
            try { NousSelectionColors(toggle = bad); fail("Invisible selection fill") }
            catch (_: IllegalArgumentException) {}
        }
    }
}
