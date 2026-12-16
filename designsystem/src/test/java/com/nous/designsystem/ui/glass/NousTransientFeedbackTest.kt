package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.junit.Test

class NousTransientFeedbackTest {
    @Test fun opticalDefaultsKeepLegacyRoles() {
        val optics = NousFeedbackOptics()
        assertTrue(optics.beamEnabled)
        assertTrue(optics.waveEnabled)
        assertNull(optics.beamPreset)
        assertNull(optics.beamColor)
        assertEquals(NousWavePalette.ProductTint, optics.wavePalette)
        assertFalse(optics.waveReferenceUnits)
    }

    @Test fun externalGatesRespectStateAndAccessibility() {
        for (state in NousTransientFeedbackState.entries) {
            assertEquals(state == NousTransientFeedbackState.Processing, feedbackBeamActive(state, true, true))
            assertEquals(state == NousTransientFeedbackState.Success, feedbackWaveEligible(state, true, false, true))
            assertFalse(feedbackBeamActive(state, true, false))
            assertFalse(feedbackBeamActive(state, false, true))
            assertFalse(feedbackWaveEligible(state, true, false, false))
            assertFalse(feedbackWaveEligible(state, true, true, true))
            assertFalse(feedbackWaveEligible(state, false, false, true))
        }
    }

    @Test fun invalidOpticalCoordinatesRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            NousFeedbackOptics(waveOrigin = androidx.compose.ui.geometry.Offset(-1f, .5f))
        }
        assertThrows(IllegalArgumentException::class.java) {
            NousFeedbackOptics(waveReferenceScale = Float.NaN)
        }
    }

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
