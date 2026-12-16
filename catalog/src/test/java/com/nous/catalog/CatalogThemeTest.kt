package com.nous.catalog

import com.nous.designsystem.ui.ThemeChoice
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogThemeTest {
    @Test fun explicitLightOverridesDarkSystem() {
        assertFalse(catalogIsDark(ThemeChoice.Light, true))
        assertFalse(catalogIsDark(ThemeChoice.Light, false))
    }
    @Test fun explicitDarkOverridesLightSystem() {
        assertTrue(catalogIsDark(ThemeChoice.Dark, false))
        assertTrue(catalogIsDark(ThemeChoice.Dark, true))
    }
    @Test fun automaticFollowsSystem() {
        assertTrue(catalogIsDark(ThemeChoice.System, true))
        assertFalse(catalogIsDark(ThemeChoice.System, false))
    }
}
