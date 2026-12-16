package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class MorphMotionTest {
    @Test fun defaultsPreserveMotionWhenSystemAllows() {
        assertFalse(shouldReduceMorph(NousMorphMotion.FollowSystem, false))
    }
    @Test fun explicitReductionDoesNotDependOnSystemAnimationScale() {
        assertTrue(shouldReduceMorph(NousMorphMotion.Reduced, false))
    }
    @Test fun systemAnimationRemovalAlwaysWins() {
        NousMorphMotion.entries.forEach { assertTrue(shouldReduceMorph(it, true)) }
    }
}
