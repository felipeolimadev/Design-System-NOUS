package com.kyant.backdrop

import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class GlassDiagnosticsTest {
    @After fun reset() { GlassDiagnostics.stop() }

    @Test fun countsFactoryCallsAndUniformBatchesSeparately() {
        GlassDiagnostics.start()
        assertEquals("native", measureNativeEffect { "native" })
        measureNativeEffect { Unit }
        measureEffectUniforms { Unit }
        GlassDiagnostics.pixels(GlassDiagnostics.Event.BackdropCapturePixels, 200, 100)
        val report = GlassDiagnostics.stop()
        assertEquals(2L, report.getValue("NativeEffectCreate"))
        assertEquals(1L, report.getValue("EffectUniformBatch"))
        assertEquals(20_000L, report.getValue("BackdropCapturePixels"))
        assertEquals(0L, report.getValue("EffectLayerAssignment"))
        assertTrue(report.getValue("NativeEffectCreateCpuNs") >= 0)
    }

    @Test fun disabledRecorderDoesNotCountAndNextSessionStartsClean() {
        GlassDiagnostics.start()
        measureNativeEffect { Unit }
        assertEquals(1L, GlassDiagnostics.stop().getValue("NativeEffectCreate"))
        measureNativeEffect { Unit }
        assertEquals(0L, GlassDiagnostics.beginTiming())
        assertEquals(1L, GlassDiagnostics.stop().getValue("NativeEffectCreate"))
        GlassDiagnostics.start()
        assertEquals(0L, GlassDiagnostics.stop().getValue("NativeEffectCreate"))
    }

    @Test fun failedFactoryPropagatesAndIsNotCountedAsCreation() {
        GlassDiagnostics.start()
        try {
            measureNativeEffect<Unit> { error("factory failure") }
            fail("Expected failure")
        } catch (e: IllegalStateException) {
            assertEquals("factory failure", e.message)
        }
        assertEquals(0L, GlassDiagnostics.stop().getValue("NativeEffectCreate"))
    }

    @Test fun compositeSourceRolesAreSeparateAndOptIn() {
        GlassDiagnostics.stop()
        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Primary)
        GlassDiagnostics.start()
        repeat(3) { GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Primary) }
        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Secondary)
        repeat(2) { GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Selection) }
        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.StaticSecondary)
        val report = GlassDiagnostics.stop()
        assertEquals(3L, report.getValue("PrimarySourceDraw"))
        assertEquals(1L, report.getValue("SecondarySourceDraw"))
        assertEquals(2L, report.getValue("SelectionSourceDraw"))
        assertEquals(1L, report.getValue("StaticSecondaryDraw"))
        assertEquals(0L, report.getValue("BackdropCapture"))
        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Secondary)
        assertEquals(1L, GlassDiagnostics.stop().getValue("SecondarySourceDraw"))
    }
}
