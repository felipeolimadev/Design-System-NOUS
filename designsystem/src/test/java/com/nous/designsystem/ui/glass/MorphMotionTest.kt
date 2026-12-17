package com.nous.designsystem.ui.glass

import androidx.compose.animation.core.spring
import org.junit.Assert.*
import org.junit.Test

class MorphMotionTest {
    @Test fun preciseCharacterUsesCriticallyDampedSpringAndPreservesLegacy() {
        val legacy = spring<Float>(dampingRatio = .45f, stiffness = 150f)
        assertSame(legacy, morphCharacterSpring(NousMorphCharacter.Legacy, legacy, 360f))
        for (stiffness in listOf(360f, 440f, 500f, 700f)) {
            val precise = morphCharacterSpring(NousMorphCharacter.Precise, legacy, stiffness)
            assertEquals(1f, precise.dampingRatio, 0f)
            assertEquals(stiffness, precise.stiffness, 0f)
            assertEquals(.0005f, precise.visibilityThreshold!!, 0f)
        }
    }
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
