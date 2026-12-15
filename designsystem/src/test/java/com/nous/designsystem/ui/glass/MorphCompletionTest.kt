package com.nous.designsystem.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Test

class MorphCompletionTest {
    @Test fun normalCompletionAndDisposalNotifyOnlyOnce() {
        val completion = MorphCompletion()
        var calls = 0
        completion.complete { calls++ }
        completion.complete { calls++ }
        assertEquals(1, calls)
    }

    @Test fun disposalWithoutNormalCompletionStillNotifies() {
        var calls = 0
        MorphCompletion().complete { calls++ }
        assertEquals(1, calls)
    }

    @Test fun reentrantRemovalDoesNotNotifyTwice() {
        val completion = MorphCompletion()
        var calls = 0
        completion.complete {
            calls++
            completion.complete { calls++ }
        }
        assertEquals(1, calls)
    }

    @Test fun independentEntriesCompleteIndependently() {
        var calls = 0
        repeat(2) { MorphCompletion().complete { calls++ } }
        assertEquals(2, calls)
    }
}
