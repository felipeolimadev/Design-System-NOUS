package com.felipeserver.nous.designsystem.materials

import org.junit.Assert.*
import org.junit.Test

class NousOpticalPolicyTest {
    @Test fun opaqueQualityAndAccessibilityWin() {
        NousOpticalProfile.entries.forEach {
            assertEquals(NousMaterial.Solid, NousMaterialPolicy.resolve(it, NousOpticalQuality.Opaque, false).material)
            assertEquals(NousMaterial.Solid, NousMaterialPolicy.resolve(it, NousOpticalQuality.Full, true).material)
        }
    }
    @Test fun balancedReducesRefraction() {
        val full = NousMaterialPolicy.resolve(NousOpticalProfile.Clear, NousOpticalQuality.Full, false)
        val balanced = NousMaterialPolicy.resolve(NousOpticalProfile.Clear, NousOpticalQuality.Balanced, false)
        assertTrue(balanced.style.refraction < full.style.refraction)
    }
}
