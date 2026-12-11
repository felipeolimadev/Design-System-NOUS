package com.felipeserver.nous.designsystem.foundation

import org.junit.Assert.assertTrue
import org.junit.Test

class NousContrastTest {
    @Test fun sharedEnabledFieldOutlineUsesFunctionalRole() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            val normal = com.felipeserver.nous.designsystem.components.nousUnfocusedFieldBorder(palette, false)
            val forced = com.felipeserver.nous.designsystem.components.nousUnfocusedFieldBorder(palette, true)
            org.junit.Assert.assertEquals(palette.secondary, normal)
            org.junit.Assert.assertEquals(palette.olive, forced)
            for (background in listOf(palette.surface, palette.canvas, palette.muted, palette.oliveSoft)) {
                assertTrue("Enabled field boundary needs 3:1", NousSemantic.contrast(normal, background) >= 3f)
            }
        }
    }

    @Test fun coreTextContrast() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            for (foreground in listOf(palette.ink, palette.secondary, palette.tertiary)) {
                for (background in listOf(palette.canvas, palette.surface)) {
                    assertTrue("Core text requires 4.5:1", NousSemantic.contrast(foreground, background) >= 4.5f)
                }
            }
        }
    }
    @Test fun spatialOpaqueSemanticRoles() {
        for ((name, palette) in listOf("light" to NousLightPalette, "dark" to NousDarkPalette)) {
            val ordinary = listOf(palette.canvas, palette.surface, palette.muted)
            val selectable = ordinary + palette.oliveSoft
            for (bg in ordinary) {
                for (fg in listOf(palette.ink, palette.secondary, palette.tertiary))
                    assertTrue("$name ordinary text", NousSemantic.contrast(fg, bg) >= 4.5f)
            }
            for (bg in selectable) {
                for (fg in listOf(palette.ink, palette.secondary, palette.olive, palette.clay, palette.offline))
                    assertTrue("$name semantic text", NousSemantic.contrast(fg, bg) >= 4.5f)
                assertTrue("$name functional outline", NousSemantic.contrast(palette.secondary, bg) >= 3f)
            }
            val onAccent = if (name == "dark") NousLightPalette.ink else palette.surface
            for (accent in listOf(palette.olive, palette.clay, palette.offline))
                assertTrue("$name on-accent text", NousSemantic.contrast(onAccent, accent) >= 4.5f)
            assertTrue("$name offline status", NousSemantic.contrast(palette.offline, palette.offlineSoft) >= 4.5f)
            assertTrue("$name ink action", NousSemantic.contrast(palette.canvas, palette.ink) >= 4.5f)
        }
    }

    @Test fun semanticStatusContrast() {
        for ((fg, bg) in listOf(
            NousGeneratedTokens.lightWarning to NousGeneratedTokens.lightWarningSoft,
            NousGeneratedTokens.darkWarning to NousGeneratedTokens.darkWarningSoft,
            NousGeneratedTokens.lightError to NousGeneratedTokens.lightErrorSoft,
            NousGeneratedTokens.darkError to NousGeneratedTokens.darkErrorSoft,
            NousGeneratedTokens.lightInfo to NousGeneratedTokens.lightInfoSoft,
            NousGeneratedTokens.darkInfo to NousGeneratedTokens.darkInfoSoft
        )) assertTrue(NousSemantic.contrast(fg, bg) >= 4.5f)
    }
}
