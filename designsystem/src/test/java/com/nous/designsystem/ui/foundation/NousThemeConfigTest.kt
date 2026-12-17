package com.nous.designsystem.ui.foundation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.glass.GlassComponentAppearance
import org.junit.Assert.*
import org.junit.Test

class NousThemeConfigTest {
    @Test fun emptyConfigKeepsLegacyAppearance() {
        val existing = GlassComponentAppearance(body = TextStyle(fontSize = 18.sp), rowLabelMaxLines = 2)
        assertEquals(existing, resolveContextualAppearance(existing, NousThemeConfig()))
    }
    @Test fun semanticRolesFillOnlyUnspecifiedLegacyRoles() {
        val legacy = GlassComponentAppearance(body = TextStyle(fontSize = 13.sp), scrim = Color.Black)
        val config = NousThemeConfig(
            typography = NousTypography(actionLabel = TextStyle(fontSize = 17.sp), body = TextStyle(fontSize = 20.sp)),
            shapes = NousShapes(action = RoundedCornerShape(8.dp), field = RoundedCornerShape(12.dp)),
        )
        val resolved = resolveContextualAppearance(legacy, config)
        assertEquals(legacy.body, resolved.body)
        assertEquals(legacy.scrim, resolved.scrim)
        assertEquals(config.typography.actionLabel, resolved.bodyStrong)
        assertEquals(config.shapes.action, resolved.actionShape)
        assertEquals(config.shapes.field, resolved.fieldShape)
        assertNull(resolved.headline)
    }
    @Test fun explicitLegacyShapeWins() {
        val legacy = GlassComponentAppearance(fieldShape = RoundedCornerShape(6.dp))
        val config = NousThemeConfig(shapes = NousShapes(field = RoundedCornerShape(24.dp)))
        assertEquals(legacy.fieldShape, resolveContextualAppearance(legacy, config).fieldShape)
    }

    @Test fun editorialRolesPreserveExplicitLegacyAndFillMissing() {
        val legacy = GlassComponentAppearance(title = TextStyle(fontSize = 24.sp))
        val editorial = NousEditorialTypography(
            title = TextStyle(fontSize = 20.sp),
            headline = TextStyle(fontSize = 30.sp),
            label = TextStyle(fontSize = 14.sp),
        )
        val resolved = resolveContextualAppearance(legacy, NousThemeConfig(), editorial)
        assertEquals(legacy.title, resolved.title)
        assertEquals(editorial.headline, resolved.headline)
        assertEquals(editorial.label, resolved.label)
        assertNull(resolved.body)
        assertNull(resolved.eyebrow)
    }

    @Test fun emptyEditorialAndSemanticScopesKeepOriginalInstance() {
        val legacy = GlassComponentAppearance(scrim = Color.Black)
        assertSame(legacy, resolveContextualAppearance(legacy, NousThemeConfig(), NousEditorialTypography()))
    }
    @Test fun translucentProfileSelectionContainerIsCompositedBeforeEnteringOpaqueBarContract() {
        val profile = NousProductProfiles.Hub
        val resolved = resolveNousTokens(profile, isDark = true, overrides = NousThemeOverrides(accentId = "mint"))
        val selection = resolved.semantic.colors.selectionContainer
        val navigation = resolved.semantic.colors.navigationSurface
        assertTrue(selection.alpha < 1f)
        val barFill = resolveOpaqueBarSelectionFill(selection, navigation)
        assertEquals(1f, barFill.alpha, 0f)
        assertEquals(selection.compositeOver(navigation), barFill)
    }

    @Test fun everyReferenceProfileProducesOpaqueNavigationSelectionFillInSupportedModes() {
        NousProductProfiles.all.forEach { profile ->
            listOf(false, true).forEach { dark ->
                val supported = if (dark) profile.appearance.supportsDark else profile.appearance.supportsLight
                if (supported) {
                    val accentId = profile.accents.default.id.takeIf { profile.accents.userSelectable }
                    val resolved = resolveNousTokens(profile, dark, NousThemeOverrides(accentId = accentId))
                    val barFill = resolveOpaqueBarSelectionFill(
                        resolved.semantic.colors.selectionContainer,
                        resolved.semantic.colors.navigationSurface,
                    )
                    assertEquals("${profile.id} dark=$dark", 1f, barFill.alpha, 0f)
                }
            }
        }
    }

}
