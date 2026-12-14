package com.nous.designsystem.ui.glass

import org.junit.Assert.*
import org.junit.Test

class GlassPerformanceTest {
    @Test fun pressureRequiresSustainedLateFramesAndRecovers() {
        val budget = GlassFrameBudget()
        repeat(3) { assertFalse(budget.report(20_000_000, 8_333_333)) }
        assertTrue(budget.report(20_000_000, 8_333_333))
        repeat(11) { assertTrue(budget.report(6_000_000, 8_333_333)) }
        assertFalse(budget.report(6_000_000, 8_333_333))
        budget.reset()
        assertFalse(budget.pressured)
    }
    @Test fun profilesRespectMotionAndPressure() {
        assertEquals(GlassRenderTier.Full, resolveGlassTier(GlassPerformanceProfile.Quality, true, true))
        assertEquals(GlassRenderTier.Full, resolveGlassTier(GlassPerformanceProfile.Adaptive, false, false))
        assertEquals(GlassRenderTier.Moving, resolveGlassTier(GlassPerformanceProfile.Adaptive, true, false))
        assertEquals(GlassRenderTier.Economy, resolveGlassTier(GlassPerformanceProfile.Adaptive, false, true))
        assertEquals(GlassRenderTier.Economy, resolveGlassTier(GlassPerformanceProfile.Performance, false, false))
    }
    @Test fun preservesMaterialAndContour() {
        val base = GlassStyle.Crystal.copy(contour = GlassContour.Ambient)
        assertEquals(base, base.forRenderTier(GlassRenderTier.Full))
        val moving = base.forRenderTier(GlassRenderTier.Moving)
        assertFalse(moving.chromaticAberration)
        assertFalse(moving.depthEffect)
        assertEquals(base.blur, moving.blur)
        assertEquals(base.tint, moving.tint)
        assertEquals(base.contour, moving.contour)
        assertTrue(moving.refractionAmount > 0f)
        assertTrue(base.forRenderTier(GlassRenderTier.Economy).refractionAmount < moving.refractionAmount)
        assertEquals(0f, GlassStyle.Lite.forRenderTier(GlassRenderTier.Economy).refractionAmount, 0f)
    }
}
