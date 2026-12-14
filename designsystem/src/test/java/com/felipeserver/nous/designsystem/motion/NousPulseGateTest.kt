package com.felipeserver.nous.designsystem.motion

import org.junit.Assert.*
import org.junit.Test

class NousPulseGateTest {
    @Test fun acceptedOnlyOnceAndNoThrottleForToggles() {
        var time = 0L
        val gate = NousPulseGate<Boolean> { time }
        gate.propose(false, true, NousHaptic.Selection)
        assertNull(gate.accept(false, true))
        time = 10L
        assertEquals(NousHaptic.Selection, gate.accept(true, true))
        assertNull(gate.accept(true, true))
        gate.propose(true, false, NousHaptic.Selection)
        time = 20L
        assertEquals(NousHaptic.Selection, gate.accept(false, true))
    }
    @Test fun expiryCancelDisabledAndDivergenceDiscard() {
        var time = 0L
        val gate = NousPulseGate<Int> { time }
        gate.propose(0, 1, NousHaptic.Selection)
        time = 251L
        assertNull(gate.accept(1, true))
        gate.propose(0, 1, NousHaptic.Selection)
        gate.cancel()
        assertNull(gate.accept(1, true))
        gate.propose(0, 1, NousHaptic.Selection)
        assertNull(gate.accept(1, false))
        assertNull(gate.accept(1, true))
        gate.propose(0, 1, NousHaptic.Selection)
        assertNull(gate.accept(2, true))
        assertNull(gate.accept(1, true))
    }
    @Test fun onlyStepTicksAreRateLimitedAndConsumed() {
        var time = 0L
        val gate = NousPulseGate<Int> { time }
        gate.propose(0, 1, NousHaptic.Selection, step = true)
        assertEquals(NousHaptic.Selection, gate.accept(1, true))
        time = 30
        gate.propose(1, 2, NousHaptic.Selection, step = true)
        assertNull(gate.accept(2, true))
        time = 60
        assertNull(gate.accept(2, true))
        gate.propose(2, 3, NousHaptic.Selection, step = true)
        assertEquals(NousHaptic.Selection, gate.accept(3, true))
    }
}
