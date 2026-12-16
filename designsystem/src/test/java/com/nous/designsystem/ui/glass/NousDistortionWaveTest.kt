package com.nous.designsystem.ui.glass

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousDistortionWaveTest {
    @Test fun eventConsumedOnceUntilNewId() {
        val gate = WaveEventGate()
        assertFalse(gate.consume(null))
        assertTrue(gate.consume(1L))
        assertFalse(gate.consume(1L))
        assertFalse(gate.consume(null))
        assertFalse(gate.consume(1L))
        assertTrue(gate.consume(2L))
    }
    @Test fun adaptivePressureStartsCanvasWithoutConsumingExtraEvents() {
        val gate = WaveEventGate()
        assertTrue(gate.consume(1L))
        assertTrue(waveCanvasOnly(false, GlassQualityLevel.Moving, false, false))
        assertTrue(waveCanvasOnly(false, GlassQualityLevel.Economy, false, false))
        assertFalse(gate.consume(1L))
    }

    @Test fun backendDowngradesOnceAndRecoveryDoesNotUpgrade() {
        var canvas = waveCanvasOnly(false, GlassQualityLevel.Full, false, false)
        assertFalse(canvas)
        for (level in listOf(GlassQualityLevel.Moving, GlassQualityLevel.Full,
            GlassQualityLevel.Economy, GlassQualityLevel.Full)) {
            canvas = waveCanvasOnly(canvas, level, false, false)
            assertTrue(canvas)
        }
        // A different event may start with full quality again.
        assertFalse(waveCanvasOnly(false, GlassQualityLevel.Full, false, false))
    }

    @Test fun forcedFallbackAndShaderFailureRemainCanvas() {
        assertTrue(waveCanvasOnly(false, GlassQualityLevel.Full, true, false))
        assertTrue(waveCanvasOnly(false, GlassQualityLevel.Full, false, true))
        assertTrue(waveCanvasOnly(true, GlassQualityLevel.Full, false, false))
    }

    @Test fun originAndExtent() {
        assertTrue(waveOriginValid(Offset(0f,1f)))
        assertFalse(waveOriginValid(Offset(Float.NaN,.5f)))
        assertFalse(waveOriginValid(Offset(-.1f,.5f)))
        assertEquals(50f,waveExtent(60f,80f,Offset(.5f,.5f)),.001f)
        assertEquals(100f,waveExtent(60f,80f,Offset.Zero),.001f)
    }
    @Test fun elegantConfirmationUsesShorterNarrowerLessIntenseWave() {
        val reference = NousWaveStyle.ReferenceCenter
        val elegant = NousWaveStyle.Elegant
        assertEquals(4180, reference.durationMillis)
        assertEquals(1150, elegant.durationMillis)
        assertTrue(elegant.amplitude < reference.amplitude)
        assertTrue(elegant.bandWidth < reference.bandWidth)
        assertTrue(elegant.illumination < reference.illumination)
        assertTrue(elegant.decay > reference.decay)
    }
    @Test fun rejectsUnsafeParameters() {
        assertThrows(IllegalArgumentException::class.java) { NousWaveStyle(amplitude=Float.NaN.dp) }
        assertThrows(IllegalArgumentException::class.java) { NousWaveStyle(durationMillis=0) }
        assertThrows(IllegalArgumentException::class.java) { NousWaveStyle(illumination=1f) }
    }
}
