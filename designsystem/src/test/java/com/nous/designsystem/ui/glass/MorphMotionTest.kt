package com.nous.designsystem.ui.glass

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.getVelocityFromNanos
import androidx.compose.animation.core.spring
import kotlin.math.abs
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
    @Test fun preciseTrajectoryStaysBoundedAndDoesNotOscillateAcrossReversals() {
        val legacy = spring<Float>(dampingRatio = .45f, stiffness = 150f)
        for (stiffness in listOf(360f, 440f, 500f, 700f)) {
            val precise = morphCharacterSpring(NousMorphCharacter.Precise, legacy, stiffness)
            val opening = TargetBasedAnimation(precise, Float.VectorConverter, 0f, 1f)
            val openValues = samples(opening)
            assertBounded(openValues)
            assertEquals("Opening must settle without a spring reversal at " + stiffness, 0,
                turningPoints(openValues))

            for (interruptMillis in listOf(48L, 96L, 144L, 192L, 240L)) {
                val interruptNanos = interruptMillis * 1_000_000L
                val value = opening.getValueFromNanos(interruptNanos)
                val velocity = opening.getVelocityFromNanos(interruptNanos)
                val closing = TargetBasedAnimation(
                    precise, Float.VectorConverter, value, 0f, velocity
                )
                val closeValues = samples(closing)
                assertBounded(closeValues)
                assertTrue(
                    "A reversed spring may continue toward its previous target once, but must not oscillate: stiffness=" + stiffness + ", interrupt=" + interruptMillis + "ms",
                    turningPoints(closeValues) <= 1
                )
                assertEquals(0f, closeValues.last(), .001f)

                val reverseAt = minOf(80_000_000L, closing.durationNanos / 2)
                val closeValue = closing.getValueFromNanos(reverseAt)
                val closeVelocity = closing.getVelocityFromNanos(reverseAt)
                val reopening = TargetBasedAnimation(
                    precise, Float.VectorConverter, closeValue, 1f, closeVelocity
                )
                val reopenValues = samples(reopening)
                assertBounded(reopenValues)
                assertTrue(
                    "Repeated reversal must not create oscillation: stiffness=" + stiffness + ", interrupt=" + interruptMillis + "ms",
                    turningPoints(reopenValues) <= 1
                )
                assertEquals(1f, reopenValues.last(), .001f)
            }
        }
    }

    private fun samples(animation: TargetBasedAnimation<Float, AnimationVector1D>): List<Float> {
        val step = 8_000_000L
        val result = mutableListOf<Float>()
        var playTime = 0L
        while (playTime < animation.durationNanos) {
            result += animation.getValueFromNanos(playTime)
            playTime += step
        }
        result += animation.getValueFromNanos(animation.durationNanos)
        return result
    }

    private fun assertBounded(values: List<Float>) {
        assertTrue("Morph trajectory escaped its normalized geometry range: " + values,
            values.all { it >= -.001f && it <= 1.001f })
    }

    private fun turningPoints(values: List<Float>): Int {
        val deltas = values.zipWithNext { a, b -> b - a }.filter { abs(it) > .0001f }
        return deltas.zipWithNext().count { (a, b) -> a * b < 0f }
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
