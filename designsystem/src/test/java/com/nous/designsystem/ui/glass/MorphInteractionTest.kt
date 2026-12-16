package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class MorphInteractionTest {
    @Test fun measuredSettledEndpointIsActionable() {
        assertTrue(morphMenuReady(false, true, 1f, false))
    }
    @Test fun openingAndOvershootAreNotActionable() {
        assertFalse(morphMenuReady(false, true, .99f, true))
        assertFalse(morphMenuReady(false, true, 1.1f, true))
        assertFalse(morphMenuReady(false, true, .99f, false))
    }
    @Test fun unmeasuredOrClosingMenuIsNotActionable() {
        assertFalse(morphMenuReady(false, false, 1f, false))
        assertFalse(morphMenuReady(true, true, 1f, false))
    }
}
