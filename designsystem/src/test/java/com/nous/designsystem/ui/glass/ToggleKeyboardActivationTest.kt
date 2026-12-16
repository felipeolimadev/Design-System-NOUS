package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class ToggleKeyboardActivationTest {
    @Test fun repeatedDownsActivateOnlyOnOneRelease() {
        val activation = ToggleKeyboardActivation()
        repeat(8) { activation.down(1L) }
        assertTrue(activation.up(1L))
        assertFalse(activation.up(1L))
    }

    @Test fun orphanReleaseAndDifferentKeyDoNotActivate() {
        val activation = ToggleKeyboardActivation()
        assertFalse(activation.up(1L))
        activation.down(1L)
        activation.down(2L)
        assertFalse(activation.up(2L))
        assertTrue(activation.up(1L))
    }

    @Test fun focusLossCancelsArmedPress() {
        val activation = ToggleKeyboardActivation()
        activation.down(1L)
        activation.cancel()
        assertFalse(activation.up(1L))
        activation.down(2L)
        assertTrue(activation.up(2L))
    }
}
