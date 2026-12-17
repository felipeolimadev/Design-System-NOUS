package com.nous.designsystem.ui.foundation

import com.nous.designsystem.ui.ThemeChoice
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import org.junit.Assert.*
import org.junit.Test

class NousProductProfileTest {
    @Test fun canonicalRegistryContainsTheFiveApprovedProductIdentities() {
        assertEquals(
            listOf(NousProductId.Hub, NousProductId.Orbit, NousProductId.Lens, NousProductId.Folio, NousProductId.Updates),
            NousProductProfiles.all.map { it.id },
        )
        assertEquals("Editorial funcional", NousProductProfiles.Hub.direction)
        assertEquals("Spatial contextual", NousProductProfiles.Orbit.direction)
        assertEquals("Tátil instrumental", NousProductProfiles.Lens.direction)
        assertEquals("Editorial imersivo", NousProductProfiles.Folio.direction)
        assertEquals("Utilitário e preciso", NousProductProfiles.Updates.direction)
    }

    @Test fun canonicalProfilesUseSharedVariantDefaultsRatherThanProductSpecificComponents() {
        val defaults = NousComponentVariantDefaults()
        NousProductProfiles.all.forEach { assertEquals(defaults, it.variants) }
        assertEquals(NousButtonVariant.Filled, defaults.button)
        assertEquals(NousChipVariant.Assist, defaults.chip)
        assertEquals(NousTextFieldVariant.Standard, defaults.textField)
        assertEquals(NousCardVariant.Elevated, defaults.card)
        assertEquals(NousNavigationVariant.Dock, defaults.navigation)
        assertEquals(NousOverlayVariant.Sheet, defaults.overlay)
    }

    @Test fun hubIsDarkOnlyAndOtherProfilesSupportBothAppearances() {
        assertFalse(NousProductProfiles.Hub.appearance.supportsLight)
        assertTrue(NousProductProfiles.Hub.appearance.supportsDark)
        listOf(NousProductProfiles.Orbit, NousProductProfiles.Lens, NousProductProfiles.Folio, NousProductProfiles.Updates)
            .forEach {
                assertTrue(it.id.toString(), it.appearance.supportsLight)
                assertTrue(it.id.toString(), it.appearance.supportsDark)
            }
    }

    @Test fun hubRejectsLightTokenResolutionInsteadOfSilentlyUsingDarkValues() {
        assertTrue(runCatching { resolveNousTokens(NousProductProfiles.Hub, isDark = false) }.isFailure)
    }

    @Test fun unsupportedAppearanceRequestsResolveToTheSupportedMode() {
        assertEquals(ThemeChoice.Dark, resolveNousThemeChoice(NousProductProfiles.Hub, ThemeChoice.System))
        assertEquals(ThemeChoice.Dark, resolveNousThemeChoice(NousProductProfiles.Hub, ThemeChoice.Light))
        assertEquals(ThemeChoice.System, resolveNousThemeChoice(NousProductProfiles.Orbit, ThemeChoice.System))
        assertEquals(ThemeChoice.Light, resolveNousThemeChoice(NousProductProfiles.Orbit, ThemeChoice.Light))
        assertEquals(ThemeChoice.Dark, resolveNousThemeChoice(NousProductProfiles.Orbit, ThemeChoice.Dark))
    }

    @Test fun profileKeepsProductFontsInjectableWithoutBundlingConsumerAssets() {
        val typography = NousTypographyTokens(headline = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Serif))
        val adapted = NousProductProfiles.Folio.withTypography(typography)
        assertEquals(FontFamily.Serif, adapted.light?.typography?.headline?.fontFamily)
        assertEquals(28.sp, adapted.light?.typography?.headline?.fontSize)
        assertEquals(FontFamily.Serif, adapted.dark?.typography?.headline?.fontFamily)
        assertEquals(28.sp, adapted.dark?.typography?.headline?.fontSize)
        assertNotSame(NousProductProfiles.Folio, adapted)
        assertEquals(NousProductProfiles.Folio.light?.colors, adapted.light?.colors)
    }

    @Test fun accentOptionsAreImmutableAndHubOnlyExposesTheApprovedFourOptions() {
        assertTrue(NousProductProfiles.Hub.accents.userSelectable)
        assertEquals(listOf("mint", "lavender", "blue", "peach"), NousProductProfiles.Hub.accents.options.map { it.id })
        assertFalse(NousProductProfiles.Orbit.accents.userSelectable)
        assertEquals(1, NousProductProfiles.Orbit.accents.options.size)
    }

    @Test fun accentOptionsCannotBeMutatedAfterProfileConstruction() {
        @Suppress("UNCHECKED_CAST")
        val mutableView = NousProductProfiles.Hub.accents.options as MutableList<NousAccentOption>
        assertTrue(runCatching { mutableView.add(NousProductProfiles.Hub.accents.default) }.isFailure)
    }

    @Test fun semanticForegroundRolesRejectTranslucentColors() {
        val source = NousProductProfiles.Orbit.light!!.colors
        assertTrue(runCatching {
            source.copy(textTertiary = source.textTertiary.copy(alpha = .5f))
        }.isFailure)
    }


    @Test fun everyMaterialOnRoleMustRemainOpaque() {
        val source = NousProductProfiles.Orbit.light!!.colors
        assertTrue(runCatching {
            source.copy(colorScheme = source.colorScheme.copy(onSecondary = source.colorScheme.onSecondary.copy(alpha = .5f)))
        }.isFailure)
        assertTrue(runCatching {
            source.copy(colorScheme = source.colorScheme.copy(onErrorContainer = source.colorScheme.onErrorContainer.copy(alpha = .5f)))
        }.isFailure)
        assertTrue(runCatching {
            source.copy(colorScheme = source.colorScheme.copy(inverseOnSurface = source.colorScheme.inverseOnSurface.copy(alpha = .5f)))
        }.isFailure)
    }

    @Test fun profileRequiresTokensForEverySupportedAppearance() {
        val invalid = runCatching {
            NousProductProfile(
                id = NousProductId.Hub,
                name = "Invalid",
                direction = "Invalid fixture",
                appearance = NousAppearancePolicy(supportsLight = true, supportsDark = true),
                light = null,
                dark = NousProductProfiles.Hub.dark,
                accents = NousProductProfiles.Hub.accents,
            )
        }
        assertTrue(invalid.isFailure)
    }
}
