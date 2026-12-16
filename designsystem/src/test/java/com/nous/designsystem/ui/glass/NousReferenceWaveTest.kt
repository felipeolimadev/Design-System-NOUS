package com.nous.designsystem.ui.glass

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class NousReferenceWaveTest {
    @Test fun originalCenterTimingAndEndpoints() {
        assertEquals(4180, NousWaveStyle.ReferenceCenter.durationMillis)
        assertEquals(20.4.dp, NousWaveStyle.ReferenceCenter.amplitude)
        assertEquals(90.dp, NousWaveStyle.ReferenceCenter.bandWidth)
        val a = referenceWaveFront(0f,390f,160f,Offset(.5f,.5f),1f)
        val b = referenceWaveFront(.25f/4.18f,390f,160f,Offset(.5f,.5f),1f)
        val z = referenceWaveFront(1f,390f,160f,Offset(.5f,.5f),1f)
        assertEquals(33.6f,a[3],.001f)
        assertEquals(0f,b[3],.001f)
        assertEquals(14.4f,b[10],.001f)
        assertEquals(0f,z[6],.001f)
        assertEquals(0f,z[10],.001f)
        assertEquals(0f,z[11],.001f)
        assertEquals(0f,z[13],.001f)
        assertTrue(z[3] > waveExtent(390f,160f,Offset(.5f,.5f)))
    }
    @Test fun finiteReferenceFrontAcrossFullDuration() {
        for (i in 0..200) {
            val front = referenceWaveFront(i/200f,390f,95f,Offset(.35f,.5f),.6f)
            assertEquals(19,front.size)
            assertTrue(front.all { it.isFinite() })
            assertTrue(front[6] in 0f..1f)
        }
    }
    @Test fun scaleCanFollowCardOrExplicitDp() {
        assertEquals(2f,referenceWaveScale(780f,3f,null),.0001f)
        assertEquals(1.5f,referenceWaveScale(780f,3f,.5f),.0001f)
    }
}
