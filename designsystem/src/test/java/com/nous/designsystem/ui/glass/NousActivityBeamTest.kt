package com.nous.designsystem.ui.glass

import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousActivityBeamTest {
    @Test fun pressureDowngradesOnceThroughRecoveryAndExit() {
        var policy = BeamRenderPolicy().resolve(true, false, false)
        assertFalse(policy.canvasOnly)
        assertFalse(policy.lowBudget)
        policy = policy.resolve(true, true, false)
        assertTrue(policy.canvasOnly)
        assertTrue(policy.lowBudget)
        repeat(3) {
            policy = policy.resolve(true, false, false)
            assertTrue(policy.canvasOnly)
            assertTrue(policy.lowBudget)
            policy = policy.resolve(true, true, false)
        }
        policy = policy.resolve(false, false, false)
        assertTrue(policy.canvasOnly)
        assertTrue(policy.lowBudget)
        policy = policy.resolve(true, false, false)
        assertFalse(policy.canvasOnly)
        assertFalse(policy.lowBudget)
    }

    @Test fun activityStartingUnderPressureKeepsFallbackUntilNextOperation() {
        val pressured = BeamRenderPolicy().resolve(true, true, false)
        assertTrue(pressured.resolve(true, false, false).canvasOnly)
        assertTrue(pressured.resolve(false, false, false).lowBudget)
    }

    @Test fun forcedCanvasDoesNotRemoveHaloAndDoesNotOscillate() {
        val forced = BeamRenderPolicy().resolve(true, false, true)
        assertTrue(forced.canvasOnly)
        assertFalse(forced.lowBudget)
        val released = forced.resolve(true, false, false)
        assertTrue(released.canvasOnly)
        assertFalse(released.lowBudget)
        assertFalse(released.resolve(false, false, false)
            .resolve(true, false, false).canvasOnly)
    }

    @Test fun wrapsAtLapWithoutJump() {
        assertEquals(.02f, advanceBeamPhase(.98f, .04f, 1f), .00001f)
    }
    @Test fun keepsWallClockLapThroughSlowFrames() {
        assertEquals(.2f, advanceBeamPhase(.2f, 10f, 1f), .00001f)
        assertEquals(.2f, advanceBeamPhase(.2f, -1f, 1f), .00001f)
    }
    @Test fun headAndTailDissipate() {
        assertEquals(0f, beamEnvelope(0f), 0f)
        assertEquals(0f, beamEnvelope(1f), 0f)
        assertTrue(beamEnvelope(.85f) > beamEnvelope(.3f))
    }
    @Test fun upstreamOrbitPreset() {
        val large = NousBeamStyle.ReferenceLarge
        assertEquals(.36f, large.length, 0f)
        assertEquals(20.dp, large.glow)
        assertEquals(2400, large.lapMillis)
        assertEquals(600, large.enterMillis)
        assertEquals(600, large.exitMillis)
        assertEquals(4.dp, NousBeamStyle.ReferenceSmall.glow)
        assertEquals(.5f, NousBeamStyle.ReferenceSmall.length, 0f)
        assertEquals(5, NousBeamReferencePalette.Colorful.size)
    }
    @Test fun precomputedOrbitUsesOriginalClockwisePerimeter() {
        val hx = 132f
        val hy = 58f
        val r = 22f
        val length = 4f*(hx-r)+4f*(hy-r)+2f*kotlin.math.PI.toFloat()*r
        fun point(s: Float, x: Float, y: Float) {
            val (px,py) = beamBoundaryPoint(s,hx,hy,r)
            assertEquals(x,px,.001f)
            assertEquals(y,py,.001f)
        }
        point(0f,hx,0f)
        point(length*.25f,0f,hy)
        point(length*.5f,-hx,0f)
        point(length*.75f,0f,-hy)
        point(length,hx,0f)
        point(-length*.25f,0f,-hy)
    }
    @Test fun elegantKeepsDefinedCoreAndLimitsHalo() {
        val elegant = NousBeamStyle.Elegant
        val reference = NousBeamStyle.ReferenceLarge
        assertTrue(elegant.thickness > reference.thickness)
        assertTrue(elegant.glow < reference.glow)
        assertTrue(elegant.glowIntensity < reference.glowIntensity)
        assertEquals(reference.lapMillis, elegant.lapMillis)
    }
    @Test fun invalidStyleRejected() {
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(length = 0f) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(thickness = 0.dp) }
        assertThrows(IllegalArgumentException::class.java) { NousBeamStyle(speed = Float.NaN) }
    }
}
