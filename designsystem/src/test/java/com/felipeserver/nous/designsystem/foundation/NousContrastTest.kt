package com.felipeserver.nous.designsystem.foundation

import org.junit.Assert.assertTrue
import org.junit.Test

class NousContrastTest {
    @Test fun coreTextContrast() {
        for (palette in listOf(NousLightPalette, NousDarkPalette)) {
            for (foreground in listOf(palette.ink, palette.secondary, palette.tertiary)) {
                for (background in listOf(palette.canvas, palette.surface)) {
                    assertTrue("Core text requires 4.5:1", NousSemantic.contrast(foreground, background) >= 4.5f)
                }
            }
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
