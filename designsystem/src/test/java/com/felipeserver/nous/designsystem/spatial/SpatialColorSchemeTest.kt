package com.felipeserver.nous.designsystem.spatial

import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.foundation.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpatialColorSchemeTest {
    private fun scheme(dark: Boolean) = spatialColorScheme(
        if (dark) darkColorScheme() else lightColorScheme(), dark)

    @Test fun allRolesAreExplicit() {
        for (dark in listOf(false, true)) {
            val p = if (dark) NousDarkPalette else NousLightPalette
            val opposite = if (dark) NousLightPalette else NousDarkPalette
            val onAccent = if (dark) NousLightPalette.ink else NousLightPalette.surface
            val error = if (dark) NousGeneratedTokens.darkError else NousGeneratedTokens.lightError
            val errorSoft = if (dark) NousGeneratedTokens.darkErrorSoft else NousGeneratedTokens.lightErrorSoft
            val s = scheme(dark)
            assertEquals("primary dark=$dark", p.olive, s.primary)
            assertEquals("onPrimary dark=$dark", onAccent, s.onPrimary)
            assertEquals("primaryContainer dark=$dark", p.oliveSoft, s.primaryContainer)
            assertEquals("onPrimaryContainer dark=$dark", p.ink, s.onPrimaryContainer)
            assertEquals("secondary dark=$dark", p.clay, s.secondary)
            assertEquals("onSecondary dark=$dark", onAccent, s.onSecondary)
            assertEquals("secondaryContainer dark=$dark", p.muted, s.secondaryContainer)
            assertEquals("onSecondaryContainer dark=$dark", p.ink, s.onSecondaryContainer)
            assertEquals("tertiary dark=$dark", p.offline, s.tertiary)
            assertEquals("onTertiary dark=$dark", onAccent, s.onTertiary)
            assertEquals("tertiaryContainer dark=$dark", p.offlineSoft, s.tertiaryContainer)
            assertEquals("onTertiaryContainer dark=$dark", p.ink, s.onTertiaryContainer)
            assertEquals("background dark=$dark", p.canvas, s.background)
            assertEquals("onBackground dark=$dark", p.ink, s.onBackground)
            assertEquals("surface dark=$dark", p.surface, s.surface)
            assertEquals("onSurface dark=$dark", p.ink, s.onSurface)
            assertEquals("surfaceVariant dark=$dark", p.muted, s.surfaceVariant)
            assertEquals("onSurfaceVariant dark=$dark", p.secondary, s.onSurfaceVariant)
            assertEquals("outline dark=$dark", p.secondary, s.outline)
            assertEquals("outlineVariant dark=$dark", p.border, s.outlineVariant)
            assertEquals("surfaceTint dark=$dark", p.olive, s.surfaceTint)
            assertEquals("surfaceBright dark=$dark", p.surface, s.surfaceBright)
            assertEquals("surfaceDim dark=$dark", p.canvas, s.surfaceDim)
            assertEquals("surfaceContainerLowest dark=$dark", p.canvas, s.surfaceContainerLowest)
            assertEquals("surfaceContainerLow dark=$dark", p.surface, s.surfaceContainerLow)
            assertEquals("surfaceContainer dark=$dark", p.surface, s.surfaceContainer)
            assertEquals("surfaceContainerHigh dark=$dark", p.muted, s.surfaceContainerHigh)
            assertEquals("surfaceContainerHighest dark=$dark", p.muted, s.surfaceContainerHighest)
            assertEquals("error dark=$dark", error, s.error)
            assertEquals("onError dark=$dark", errorSoft, s.onError)
            assertEquals("errorContainer dark=$dark", errorSoft, s.errorContainer)
            assertEquals("onErrorContainer dark=$dark", error, s.onErrorContainer)
            assertEquals("inverseSurface dark=$dark", opposite.surface, s.inverseSurface)
            assertEquals("inverseOnSurface dark=$dark", opposite.ink, s.inverseOnSurface)
            assertEquals("inversePrimary dark=$dark", opposite.olive, s.inversePrimary)
            assertEquals("scrim dark=$dark", Color.Black, s.scrim)
            assertEquals("primaryFixed dark=$dark", NousLightPalette.oliveSoft, s.primaryFixed)
            assertEquals("primaryFixedDim dark=$dark", NousDarkPalette.olive, s.primaryFixedDim)
            assertEquals("onPrimaryFixed dark=$dark", NousLightPalette.ink, s.onPrimaryFixed)
            assertEquals("onPrimaryFixedVariant dark=$dark", NousLightPalette.ink, s.onPrimaryFixedVariant)
            assertEquals("secondaryFixed dark=$dark", NousLightPalette.muted, s.secondaryFixed)
            assertEquals("secondaryFixedDim dark=$dark", NousDarkPalette.clay, s.secondaryFixedDim)
            assertEquals("onSecondaryFixed dark=$dark", NousLightPalette.ink, s.onSecondaryFixed)
            assertEquals("onSecondaryFixedVariant dark=$dark", NousLightPalette.ink, s.onSecondaryFixedVariant)
            assertEquals("tertiaryFixed dark=$dark", NousLightPalette.offlineSoft, s.tertiaryFixed)
            assertEquals("tertiaryFixedDim dark=$dark", NousDarkPalette.offline, s.tertiaryFixedDim)
            assertEquals("onTertiaryFixed dark=$dark", NousLightPalette.ink, s.onTertiaryFixed)
            assertEquals("onTertiaryFixedVariant dark=$dark", NousLightPalette.ink, s.onTertiaryFixedVariant)
        }
    }

    @Test fun textAndFunctionalContrast() {
        for (dark in listOf(false, true)) {
            val s = scheme(dark)
            fun ratio(fg: Color, bg: Color, min: Float = 4.5f) {
                assertTrue("dark=$dark fg=$fg bg=$bg min=$min",
                    NousSemantic.contrast(fg,bg) >= min)
            }
            for ((fg,bg) in listOf(
                s.onPrimary to s.primary,
                s.onPrimaryContainer to s.primaryContainer,
                s.onSecondary to s.secondary,
                s.onSecondaryContainer to s.secondaryContainer,
                s.onTertiary to s.tertiary,
                s.onTertiaryContainer to s.tertiaryContainer,
                s.onBackground to s.background,
                s.onSurfaceVariant to s.surfaceVariant,
                s.onError to s.error,
                s.onErrorContainer to s.errorContainer,
                s.inverseOnSurface to s.inverseSurface,
                s.inversePrimary to s.inverseSurface,
                s.onPrimaryFixed to s.primaryFixed,
                s.onPrimaryFixedVariant to s.primaryFixed,
                s.onPrimaryFixed to s.primaryFixedDim,
                s.onPrimaryFixedVariant to s.primaryFixedDim,
                s.onSecondaryFixed to s.secondaryFixed,
                s.onSecondaryFixedVariant to s.secondaryFixed,
                s.onSecondaryFixed to s.secondaryFixedDim,
                s.onSecondaryFixedVariant to s.secondaryFixedDim,
                s.onTertiaryFixed to s.tertiaryFixed,
                s.onTertiaryFixedVariant to s.tertiaryFixed,
                s.onTertiaryFixed to s.tertiaryFixedDim,
                s.onTertiaryFixedVariant to s.tertiaryFixedDim
            )) ratio(fg,bg)
            for (bg in listOf(s.surface, s.surfaceBright, s.surfaceDim,
                s.surfaceContainerLowest, s.surfaceContainerLow, s.surfaceContainer,
                s.surfaceContainerHigh, s.surfaceContainerHighest)) {
                ratio(s.onSurface,bg)
                ratio(s.onSurfaceVariant,bg)
                ratio(s.outline,bg,3f)
                ratio(s.primary,bg,3f)
                ratio(s.error,bg,3f)
            }
        }
    }

    @Test fun fixedRolesAndInputIndependence() {
        val light = scheme(false)
        val dark = scheme(true)
        assertEquals(light.primaryFixed, dark.primaryFixed)
        assertEquals(light.primaryFixedDim, dark.primaryFixedDim)
        assertEquals(light.onPrimaryFixed, dark.onPrimaryFixed)
        assertEquals(light.onPrimaryFixedVariant, dark.onPrimaryFixedVariant)
        assertEquals(light.secondaryFixed, dark.secondaryFixed)
        assertEquals(light.secondaryFixedDim, dark.secondaryFixedDim)
        assertEquals(light.onSecondaryFixed, dark.onSecondaryFixed)
        assertEquals(light.onSecondaryFixedVariant, dark.onSecondaryFixedVariant)
        assertEquals(light.tertiaryFixed, dark.tertiaryFixed)
        assertEquals(light.tertiaryFixedDim, dark.tertiaryFixedDim)
        assertEquals(light.onTertiaryFixed, dark.onTertiaryFixed)
        assertEquals(light.onTertiaryFixedVariant, dark.onTertiaryFixedVariant)
        val custom = lightColorScheme(primary = Color.Magenta, surface = Color.Cyan)
        val resolved = spatialColorScheme(custom,false)
        assertEquals(NousLightPalette.olive,resolved.primary)
        assertEquals(NousLightPalette.surface,resolved.surface)
        assertEquals(Color.Magenta,custom.primary)
        assertEquals(Color.Cyan,custom.surface)
    }
}
