package com.nous.designsystem.ui.foundation

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class NousBarAppearanceTest {
    @Test fun legacyDoesNotStack() {
        assertFalse(shouldStackBar(NousBarAppearance(), 320f, 2f, 4, true))
    }
    @Test fun adaptiveReservesTitleSpace() {
        val appearance = NousBarAppearance(adaptiveTitle = true)
        assertTrue(shouldStackBar(appearance, 390f, 1f, 4, true))
        assertFalse(shouldStackBar(appearance, 768f, 1f, 4, true))
        assertTrue(shouldStackBar(appearance, 500f, 2f, 4, true))
        assertFalse(shouldStackBar(appearance, 390f, 1f, 0, false))
    }
    @Test fun shortcutRequiresCompleteOpaquePair() {
        try { NousBarAppearance(shortcutFill = Color.White); fail("Missing ink") }
        catch (_: IllegalArgumentException) {}
        try { NousBarAppearance(shortcutFill = Color.Transparent, shortcutInk = Color.Black); fail("Invisible fill") }
        catch (_: IllegalArgumentException) {}
        assertEquals(Color.Black, NousBarAppearance(shortcutFill = Color.White, shortcutInk = Color.Black).shortcutInk)
    }
}
