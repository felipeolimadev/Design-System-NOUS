package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.junit.Test

class NousTransientFeedbackTest {
    @Test fun onlyConfirmedSuccessAutoDismisses() {
        for (state in NousTransientFeedbackState.entries)
            assertEquals(state == NousTransientFeedbackState.Success, feedbackAutoDismiss(state))
    }
    @Test fun externalOwnsDismissAndQueueMorphsWithoutSuccess() {
        for (state in NousTransientFeedbackState.entries)
            assertFalse(feedbackAutoDismiss(state, NousFeedbackDismissalMode.External))
        assertTrue(feedbackIsConfirmation(NousTransientFeedbackState.Queued, NousFeedbackDismissalMode.External))
        assertFalse(feedbackIsConfirmation(NousTransientFeedbackState.Queued, NousFeedbackDismissalMode.Automatic))
        assertFalse(feedbackIsConfirmation(NousTransientFeedbackState.Error, NousFeedbackDismissalMode.External))
    }
    @Test fun waveWaitsForSizeAndRadius() {
        assertFalse(feedbackMorphReady(IntSize.Zero, IntSize.Zero, 50.dp, 50.dp))
        assertFalse(feedbackMorphReady(IntSize(100,80), IntSize(100,40), 50.dp, 50.dp))
        assertFalse(feedbackMorphReady(IntSize(100,40), IntSize(100,40), 24.dp, 50.dp))
        assertTrue(feedbackMorphReady(IntSize(100,40), IntSize(100,40), 50.dp, 50.dp))
    }
    @Test fun oneCallbackGatePerOperation() {
        val gate = FeedbackDismissalGate()
        assertTrue(gate.consume())
        assertFalse(gate.consume())
        assertTrue(FeedbackDismissalGate().consume())
    }
}
