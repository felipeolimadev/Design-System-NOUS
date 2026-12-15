package com.nous.designsystem.ui.foundation

import org.junit.Assert.*
import org.junit.Test

class NousMaterialTest {
    @Test fun opaqueConstraintOverridesEveryRole() {
        NousMaterial.entries.forEach {
            assertEquals(NousMaterial.Editorial, resolveNousMaterial(it, true, true))
        }
    }
    @Test fun unsupportedOpticsFallBackToEditorialWithoutAffectingStaticRoles() {
        assertEquals(NousMaterial.Editorial, resolveNousMaterial(NousMaterial.Frosted, false, false))
        assertEquals(NousMaterial.Editorial, resolveNousMaterial(NousMaterial.Refractive, false, false))
        assertEquals(NousMaterial.StaticTranslucent, resolveNousMaterial(NousMaterial.StaticTranslucent, false, false))
    }
    @Test fun supportedExplicitMaterialIsPreserved() {
        NousMaterial.entries.forEach {
            assertEquals(it, resolveNousMaterial(it, false, true))
        }
    }
}
