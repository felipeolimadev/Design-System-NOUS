package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class ThermalPressureTest {
    @Test fun severeOrHigherImmediatelyPressures() {
        for (status in 3..6) {
            val policy = ThermalPressure()
            assertTrue(policy.update(status, 0))
            assertEquals(status, policy.status)
        }
    }

    @Test fun moderateAloneDoesNotPressureAndCannotRecoverSevere() {
        val policy = ThermalPressure()
        assertFalse(policy.update(2, 0))
        assertTrue(policy.update(3, 1))
        assertTrue(policy.update(2, 10_000))
        assertTrue(policy.recover(20_000))
        assertNull(policy.remainingRecoveryMs(20_000))
    }

    @Test fun coolingRequiresFiveContinuousSeconds() {
        val policy = ThermalPressure()
        policy.update(4, 0)
        assertTrue(policy.update(1, 100))
        assertEquals(1L, policy.remainingRecoveryMs(5_099))
        assertTrue(policy.recover(5_099))
        assertFalse(policy.recover(5_100))
    }

    @Test fun interruptedCoolingAndUnknownStatusDoNotClearPressure() {
        val policy = ThermalPressure()
        policy.update(3, 0)
        policy.update(0, 100)
        policy.update(-1, 4_000)
        assertNull(policy.status)
        assertTrue(policy.recover(10_000))
        assertTrue(policy.update(0, 10_000))
        assertTrue(policy.update(3, 14_000))
        assertTrue(policy.update(1, 14_001))
        assertFalse(policy.recover(19_001))
    }
}
