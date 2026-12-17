package com.nous.designsystem.ui.foundation

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.*
import org.junit.Test

class NousDesignTokensTest {
    @Test fun primitiveGeometryAndTouchTargetAreSharedAcrossEveryProfile() {
        val baseline = NousPrimitiveTokens.Default
        assertEquals(4.dp, baseline.spacing.unit)
        assertEquals(4.dp, baseline.radius.xs)
        assertEquals(8.dp, baseline.radius.sm)
        assertEquals(12.dp, baseline.radius.md)
        assertEquals(16.dp, baseline.radius.lg)
        assertEquals(24.dp, baseline.radius.xl)
        assertEquals(16.dp, baseline.icon.small)
        assertEquals(20.dp, baseline.icon.medium)
        assertEquals(24.dp, baseline.icon.large)
        assertEquals(32.dp, baseline.icon.display)
        assertEquals(NousElevationScale(), baseline.elevation)
        assertEquals(48.dp, baseline.minimumTouchTarget)

        NousProductProfiles.all.forEach { profile ->
            val light = profile.light?.let { resolveNousTokens(profile, isDark = false) }
            val dark = profile.dark?.let { resolveNousTokens(profile, isDark = true) }
            listOfNotNull(light, dark).forEach { resolved ->
                assertEquals(baseline, resolved.primitives)
                assertTrue(resolved.primitives.minimumTouchTarget >= 48.dp)
            }
        }
    }

    @Test fun componentTokensAreDerivedFromSemanticRoles() {
        NousProductProfiles.all.forEach { profile ->
            val resolved = resolveNousTokens(profile, isDark = profile.appearance.supportsDark)
            val colors = resolved.semantic.colors
            val components = resolved.components
            assertEquals(colors.colorScheme.primary, components.button.primaryContainer)
            assertEquals(colors.colorScheme.onPrimary, components.button.primaryContent)
            assertEquals(colors.focusRing, components.field.focusedOutline)
            assertEquals(colors.surfaceRaised, components.card.surface)
            assertEquals(colors.selection, components.selection.active)
            assertEquals(colors.selectionContainer, components.navigation.selectedIndicator)
            assertEquals(colors.colorScheme.onSurface, components.ink.primary)
            assertEquals(colors.colorScheme.onSurfaceVariant, components.ink.secondary)
            assertEquals(colors.colorScheme.primary, components.ink.action)
            assertEquals(colors.colorScheme.error, components.feedback.error)
        }
    }

    @Test fun resolverPreservesEachProfileDarkPaletteUnlessAUserAccentIsExplicit() {
        listOf(NousProductProfiles.Orbit, NousProductProfiles.Lens, NousProductProfiles.Folio, NousProductProfiles.Updates).forEach { profile ->
            val expected = profile.tokensFor(isDark = true).colors.colorScheme.primary
            val resolved = resolveNousTokens(profile, isDark = true)
            assertEquals(expected, resolved.semantic.colors.colorScheme.primary)
        }
    }

    @Test fun hubAccentOverrideUpdatesOnlySemanticAccentRoles() {
        val original = NousProductProfiles.Hub.dark!!.colors
        val resolved = resolveNousTokens(
            NousProductProfiles.Hub,
            isDark = true,
            overrides = NousThemeOverrides(accentId = "lavender"),
        )
        val lavender = NousProductProfiles.Hub.accents.options.first { it.id == "lavender" }
        assertEquals(lavender.color, resolved.semantic.colors.colorScheme.primary)
        assertEquals(lavender.onColor, resolved.semantic.colors.colorScheme.onPrimary)
        assertEquals(lavender.color, resolved.semantic.colors.colorScheme.secondary)
        assertEquals(lavender.color, resolved.semantic.colors.colorScheme.tertiary)
        assertEquals(lavender.color, resolved.semantic.colors.focusRing)
        assertEquals(lavender.color, resolved.components.button.primaryContainer)
        assertEquals(original.colorScheme.primary, NousProductProfiles.Hub.dark!!.colors.colorScheme.primary)
        assertEquals(Color(0xFF0C0E12), resolved.semantic.colors.canvas)
    }

    @Test fun accentOverrideRejectsUnknownOrNonSelectableOptions() {
        assertTrue(runCatching {
            resolveNousTokens(NousProductProfiles.Hub, true, NousThemeOverrides(accentId = "unknown"))
        }.isFailure)
        assertTrue(runCatching {
            resolveNousTokens(NousProductProfiles.Orbit, true, NousThemeOverrides(accentId = "olive"))
        }.isFailure)
    }

    @Test fun surfaceMaterialPolicyMatchesTheMasterReferenceRoles() {
        val policy = NousSurfaceMaterialPolicy.MasterReference
        assertEquals(NousSurfaceMaterial.Paper, policy.forRole(NousSurfaceRole.Reading))
        assertEquals(NousSurfaceMaterial.Mineral, policy.forRole(NousSurfaceRole.Card))
        assertEquals(NousSurfaceMaterial.Clay, policy.forRole(NousSurfaceRole.Control))
        assertEquals(NousSurfaceMaterial.Glass, policy.forRole(NousSurfaceRole.Navigation))
        assertEquals(NousSurfaceMaterial.Spatial, policy.forRole(NousSurfaceRole.Spatial))
    }

    @Test fun surfaceMaterialPolicyMapsToExistingRendererIntents() {
        assertEquals(NousMaterial.Editorial, NousSurfaceMaterial.Paper.toRendererMaterial())
        assertEquals(NousMaterial.Editorial, NousSurfaceMaterial.Mineral.toRendererMaterial())
        assertEquals(NousMaterial.Frosted, NousSurfaceMaterial.Glass.toRendererMaterial())
        assertEquals(NousMaterial.Editorial, NousSurfaceMaterial.Clay.toRendererMaterial())
        assertEquals(NousMaterial.Refractive, NousSurfaceMaterial.Spatial.toRendererMaterial())
    }

    @Test fun primitiveSpacingAndRadiiEnforceTheFourDpGrid() {
        assertTrue(runCatching { NousPrimitiveTokens(spacing = NousSpacingScale(sm = 10.dp)) }.isFailure)
        assertTrue(runCatching { NousPrimitiveTokens(radius = NousRadiusScale(md = 14.dp)) }.isFailure)
        assertTrue(runCatching { NousPrimitiveTokens(icon = NousIconSizeScale(medium = 18.dp)) }.isFailure)
    }

    @Test fun elevationLevelsAreStrictlyOrderedAndRejectInvalidSequences() {
        assertEquals(listOf(0, 1, 2, 3, 4), listOf(
            NousElevationScale().base, NousElevationScale().subtle, NousElevationScale().card,
            NousElevationScale().floating, NousElevationScale().overlay,
        ))
        assertTrue(runCatching { NousElevationScale(card = 1, floating = 1) }.isFailure)
    }

    @Test fun invalidPrimitiveTouchTargetsAreRejected() {
        assertTrue(runCatching { NousPrimitiveTokens(minimumTouchTarget = 47.dp) }.isFailure)
        assertTrue(runCatching { NousPrimitiveTokens(minimumTouchTarget = Dp.Unspecified) }.isFailure)
    }

    @Test fun defaultTypographyScaleHasSharedRolesAndSpecializedMonoEditorialFaces() {
        val type = NousTypographyTokens.Default
        assertEquals(32.sp, type.display?.fontSize)
        assertEquals(28.sp, type.headline?.fontSize)
        assertEquals(20.sp, type.title?.fontSize)
        assertEquals(16.sp, type.body?.fontSize)
        assertEquals(14.sp, type.actionLabel?.fontSize)
        assertEquals(12.sp, type.caption?.fontSize)
        assertEquals(FontFamily.Monospace, type.mono?.fontFamily)
        assertEquals(FontFamily.Serif, type.editorial?.fontFamily)
    }

    @Test fun typographyRolesMapToMaterialAndRespectSystemFontPreference() {
        val custom = NousTypographyTokens(
            headline = TextStyle(fontFamily = FontFamily.Serif, fontSize = 31.sp),
            body = TextStyle(fontFamily = FontFamily.Serif, fontSize = 15.sp),
        )
        val normal = custom.toMaterialTypography(Typography())
        assertEquals(FontFamily.Serif, normal.headlineLarge.fontFamily)
        assertEquals(31.sp, normal.headlineLarge.fontSize)
        val system = custom.toMaterialTypography(Typography(), useSystemFont = true)
        assertEquals(FontFamily.Default, system.headlineLarge.fontFamily)
        assertEquals(31.sp, system.headlineLarge.fontSize)
    }


    @Test fun materialBodyMediumUsesRegularBodyWhileStrongRoleRemainsDistinct() {
        val regular = TextStyle(fontFamily = FontFamily.Serif, fontSize = 15.sp)
        val strong = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp)
        val mapped = NousTypographyTokens(body = regular, bodyStrong = strong).toMaterialTypography(Typography())
        assertEquals(regular, mapped.bodyLarge)
        assertEquals(regular, mapped.bodyMedium)
        assertEquals(strong.fontFamily, NousTypographyTokens(bodyStrong = strong).bodyStrong?.fontFamily)
    }

    @Test fun systemFontPreferenceReplacesEveryInjectedTypographyRole() {
        val custom = TextStyle(fontFamily = FontFamily.Serif, fontSize = 16.sp)
        val typography = NousTypographyTokens(
            display = custom, headline = custom, title = custom, body = custom, bodyStrong = custom,
            actionLabel = custom, label = custom, caption = custom, eyebrow = custom, mono = custom, editorial = custom,
        ).withSystemFont()
        listOf(typography.display, typography.headline, typography.title, typography.body, typography.bodyStrong,
            typography.actionLabel, typography.label, typography.caption, typography.eyebrow, typography.mono,
            typography.editorial).forEach { assertEquals(FontFamily.Default, it?.fontFamily) }
    }

    @Test fun contentDensityAndMaterialPolicyAreSemanticAndDoNotReplacePrimitiveGeometry() {
        val compactProfile = NousProductProfiles.Hub.copy(
            dark = NousProductProfiles.Hub.dark!!.copy(density = NousContentDensity.Compact),
        )
        val compact = resolveNousTokens(compactProfile, isDark = true)
        assertEquals(NousContentDensity.Compact, compact.semantic.density)
        assertEquals(NousPrimitiveTokens.Default.radius, compact.primitives.radius)
        assertEquals(48.dp, compact.primitives.minimumTouchTarget)
    }
}
