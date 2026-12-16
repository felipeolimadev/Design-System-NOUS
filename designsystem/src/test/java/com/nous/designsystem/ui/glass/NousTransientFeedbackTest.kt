package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class NousTransientFeedbackTest {
    @Test fun onlyConfirmedSuccessAutoDismisses() {
        for (state in NousTransientFeedbackState.entries)
            assertEquals(state == NousTransientFeedbackState.Success, feedbackAutoDismiss(state))
    }
    @Test fun oneCallbackGatePerOperation() {
        val gate = FeedbackDismissalGate()
        assertTrue(gate.consume())
        assertFalse(gate.consume())
        assertTrue(FeedbackDismissalGate().consume())
    }
}
