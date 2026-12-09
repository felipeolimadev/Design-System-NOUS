package com.felipeserver.nous.designsystem.materials

import org.junit.Assert.*
import org.junit.Test

class GlassPolicyTest {
    @Test fun reducedTransparencyIsAlwaysOpaque() {
        NousMaterial.entries.forEach { assertEquals(NousGlassMode.Solid, resolveGlassMode(it, true, true)) }
    }
    @Test fun missingHostOrUnsupportedDeviceIsOpaque() {
        NousMaterial.entries.forEach { assertEquals(NousGlassMode.Solid, resolveGlassMode(it, false, false)) }
    }
    @Test fun opticalMaterialsRequireSupport() {
        assertEquals(NousGlassMode.Optical, resolveGlassMode(NousMaterial.Regular, false, true))
        assertEquals(NousGlassMode.Optical, resolveGlassMode(NousMaterial.Thin, false, true))
        assertEquals(NousGlassMode.Solid, resolveGlassMode(NousMaterial.Dense, false, true))
    }
    @Test(expected = IllegalArgumentException::class) fun invalidRefractionRejected() { NousGlassStyle(refraction = 2f) }
}
