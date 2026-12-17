package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class DeadlinePressureTest {
    private fun frame(id: Long, total: Long = 10, deadline: Long = 10) =
        DeadlinePressure.Frame(id, total, deadline)

    @Test fun countsExactDeadlineAndRecoversAfterTwelveGoodFrames() {
        val policy = DeadlinePressure()
        for (id in 1L..4L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(5, 5)).pressured)
        for (id in 6L..16L) assertTrue(policy.offer(frame(id, 5)).pressured)
        assertFalse(policy.offer(frame(17, 5)).pressured)
    }

    @Test fun duplicateDeliveryDoesNotCountTwice() {
        val policy = DeadlinePressure()
        repeat(20) { assertFalse(policy.offer(frame(1)).pressured) }
        for (id in 2L..4L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(5)).pressured)
    }

    @Test fun conflictingDeadlineIsUnknownAndBreaksStreak() {
        val policy = DeadlinePressure()
        policy.offer(frame(1))
        policy.offer(frame(2))
        policy.offer(frame(2, deadline = 20))
        assertNull(policy.offer(frame(3)).late)
        for (id in 4L..6L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(7)).pressured)
    }

    @Test fun missingDeadlineNeverBecomesNominalRefreshEvidence() {
        val policy = DeadlinePressure()
        for (id in 1L..20L) assertFalse(policy.offer(frame(id, deadline = -1)).pressured)
        assertNull(policy.offer(frame(21)).late)
    }

    @Test fun droppedAndOutOfOrderBreakStreak() {
        val policy = DeadlinePressure()
        for (id in 1L..4L) policy.offer(frame(id))
        assertNull(policy.offer(frame(5), dropped = 1).late)
        for (id in 6L..9L) assertFalse(policy.offer(frame(id)).pressured)
        assertNull(policy.offer(frame(8)).late)
        assertFalse(policy.offer(frame(10)).pressured)
        policy.reset()
        assertFalse(policy.pressured)
    }

    @Test fun oldIdentitiesCannotReenterAfterDroppedCallback() {
        val policy = DeadlinePressure()
        for (id in 1L..4L) policy.offer(frame(id))
        assertNull(policy.offer(frame(5), dropped = 1).late)
        for (id in 1L..5L) {
            val decision = policy.offer(frame(id))
            assertNull(decision.late)
            assertFalse(decision.pressured)
        }
        for (id in 6L..9L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(10)).pressured)
    }

    @Test fun outOfOrderReplayCannotCreatePressure() {
        val policy = DeadlinePressure()
        for (id in 1L..4L) policy.offer(frame(id))
        assertNull(policy.offer(frame(2)).late)
        for (id in 1L..4L) assertNull(policy.offer(frame(id)).late)
        for (id in 5L..8L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(9)).pressured)
    }

    @Test fun staleGoodFramesCannotRecoverPressureButResetAllowsNewSequence() {
        val policy = DeadlinePressure()
        for (id in 1L..5L) policy.offer(frame(id))
        assertTrue(policy.pressured)
        assertNull(policy.offer(frame(20, 5), dropped = 1).late)
        for (id in 6L..20L) {
            val decision = policy.offer(frame(id, 5))
            assertNull(decision.late)
            assertTrue(decision.pressured)
        }
        for (id in 21L..32L) assertTrue(policy.offer(frame(id, 5)).pressured)
        assertFalse(policy.offer(frame(33, 5)).pressured)
        policy.reset()
        for (id in 1L..4L) assertFalse(policy.offer(frame(id)).pressured)
        assertTrue(policy.offer(frame(5)).pressured)
    }

}
