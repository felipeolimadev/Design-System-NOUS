package com.felipeserver.nous.designsystem.materials

import org.junit.Assert.*
import org.junit.Test

class NousBackdropRangeTest {
    private val valid = BooleanArray(144) { true }
    private val black = BackdropSample(0f,0f,0f)
    private val white = BackdropSample(1f,1f,1f)

    @Test fun extremesBusyAndHostilePixelAreConservative() {
        assertEquals(0f, nousLuminance(black), .000001f)
        assertEquals(1f, nousLuminance(white), .000001f)
        assertEquals(.21404114f, nousLinearSrgb(.5f), .000001f)
        val plain = requireNotNull(summarizeBackdrop(List(144) { white },valid,12,12,1,0))
        assertFalse(plain.valid)
        val hostile = requireNotNull(summarizeBackdrop(List(144) { if(it==73) black else white },
            valid,12,12,1,0,envelope=0f..1f))
        assertEquals(0f,hostile.minY,0f)
        assertEquals(1f,hostile.maxY,.000001f)
        assertEquals(1f,nousWorstContrast(.5f,hostile.minY,hostile.maxY),0f)
        val checker = requireNotNull(summarizeBackdrop(List(144) { if((it/12+it%12)%2==0) black else white },
            valid,12,12,1,0,envelope=0f..1f))
        assertEquals(1f, checker.busy, 0f)
    }
    @Test fun transparencyMissingAndInvalidDataCannotClaimBounded() {
        val translucent = List(144) { white.copy(alpha=.5f) }
        assertNull(summarizeBackdrop(translucent,valid,12,12,1,0))
        val range = requireNotNull(summarizeBackdrop(translucent,valid,12,12,1,0,base=black,envelope=0f..1f))
        assertTrue(range.valid)
        assertNull(summarizeBackdrop(List(144){black},BooleanArray(144),12,12,1,0))
        assertNull(summarizeBackdrop(List(144){black.copy(r=Float.NaN)},valid,12,12,1,0))
        assertFalse(requireNotNull(summarizeBackdrop(List(144){black},valid,12,12,1,0,envelope=.2f..1f)).valid)
    }
    @Test fun voluntaryChangeNeedsTwoDistinctSpacedReadingsInSameGeneration() {
        val range = BackdropRange(.9f,1f,0f,2,100,true)
        val first = selectInk(range,null,100,2,.1f,0f,1f)
        assertEquals(0,first.ink)
        assertEquals(1,first.wins)
        val repeat = selectInk(range.copy(sampledAtMs=120),first,120,2,.1f,0f,1f)
        assertEquals(0,repeat.ink)
        assertEquals(1,repeat.wins)
        val second = selectInk(range.copy(sampledAtMs=300),repeat,300,2,.1f,0f,1f)
        assertEquals(1,second.ink)
        val fresh = selectInk(range.copy(generation=3,sampledAtMs=300),first,300,3,.1f,0f,1f)
        assertEquals(0,fresh.ink)
        assertEquals(1,fresh.wins)
    }
    @Test fun invalidGenerationAndUnknownEnvelopeUseSolidImmediately() {
        val range = BackdropRange(.9f,1f,0f,2,100,true)
        val preferred = selectInk(range,null,100,2,0f,1f,1f)
        assertFalse(preferred.solid)
        assertTrue(selectInk(range,preferred,301,2,0f,1f,1f).solid)
        assertTrue(selectInk(range,preferred,100,3,0f,1f,1f).solid)
        assertTrue(selectInk(range.copy(minY=0f),preferred,100,2,0f,1f,1f).solid)
        assertTrue(selectInk(null,preferred,100,2,0f,1f,1f).solid)
    }
}
