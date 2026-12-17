package com.nous.designsystem.ui.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.glass.GlassComponentAppearance
import com.nous.designsystem.ui.glass.LocalGlassComponentAppearance
import com.nous.designsystem.ui.theme.AppFont
import com.nous.designsystem.ui.theme.CardTone
import com.nous.designsystem.ui.theme.LocalClearColors
import com.nous.designsystem.ui.theme.Tone
import com.nous.designsystem.ui.theme.clear

/** Initial semantic roles. Null preserves the legacy component default.
 * Product configuration does not modify the optical quality policy.
 */
@Immutable
data class NousColors(
    val actionPrimary: Color? = null,
    val surfaceWash: Color? = null,
)

@Immutable
data class NousTypography(
    val actionLabel: TextStyle? = null,
    val body: TextStyle? = null,
)

@Immutable
data class NousShapes(
    val action: Shape? = null,
    val card: Shape? = null,
    val field: Shape? = null,
)

/** Legacy semantic adapter retained for source/binary compatibility.
 * New product integrations should prefer NousProductProfile and its unified provider.
 */
@Immutable
data class NousThemeConfig(
    val colors: NousColors = NousColors(),
    val typography: NousTypography = NousTypography(),
    val shapes: NousShapes = NousShapes(),
)

val LocalNousThemeConfig = staticCompositionLocalOf { NousThemeConfig() }

/**
 * Provide above GlassStage when contextual overlays also need the theme.
 * Explicit component parameters retain precedence. The existing appearance
 * adapter remains authoritative for roles it explicitly provides.
 * This replaces the semantic scope, rather than mutating global preferences.
 */
@Composable
fun ProvideNousTheme(config: NousThemeConfig, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousThemeConfig provides config, content = content)
}

/** Bridge to the existing .14 appearance API, retaining explicit legacy overrides. */
internal fun resolveContextualAppearance(
    legacy: GlassComponentAppearance,
    config: NousThemeConfig,
): GlassComponentAppearance {
    return resolveContextualAppearance(legacy, config, NousEditorialTypography())
}

internal fun resolveContextualAppearance(
    legacy: GlassComponentAppearance,
    config: NousThemeConfig,
    editorial: NousEditorialTypography,
): GlassComponentAppearance {
    if (config.typography.body == null && config.typography.actionLabel == null &&
        config.shapes.action == null && config.shapes.field == null &&
        editorial.headline == null && editorial.title == null &&
        editorial.label == null && editorial.eyebrow == null) return legacy
    return legacy.copy(
        body = legacy.body ?: config.typography.body,
        bodyStrong = legacy.bodyStrong ?: config.typography.actionLabel,
        actionShape = legacy.actionShape ?: config.shapes.action,
        fieldShape = legacy.fieldShape ?: config.shapes.field,
        headline = legacy.headline ?: editorial.headline,
        title = legacy.title ?: editorial.title,
        label = legacy.label ?: editorial.label,
        eyebrow = legacy.eyebrow ?: editorial.eyebrow,
    )
}

@Composable
internal fun contextualAppearance(): GlassComponentAppearance {
    val legacy = LocalGlassComponentAppearance.current
    val config = LocalNousThemeConfig.current
    val editorial = LocalNousEditorialTypography.current
    return remember(legacy, config, editorial) { resolveContextualAppearance(legacy, config, editorial) }
}

/** Bar selection fills are opaque by contract; translucent accent containers belong over a surface. */
internal fun resolveOpaqueBarSelectionFill(selectionContainer: Color, navigationSurface: Color): Color =
    selectionContainer.compositeOver(navigationSurface)


/**
 * Installs one immutable product profile and adapts it to the existing Foundation scopes.
 * Keep this provider above GlassStage so its portal-owned overlays inherit the same tokens.
 * Explicit providers nested inside this scope remain the final local override.
 */
@Composable
fun ProvideNousProductProfile(
    profile: NousProductProfile,
    choice: ThemeChoice = profile.appearance.defaultChoice,
    overrides: NousThemeOverrides = NousThemeOverrides(),
    content: @Composable () -> Unit,
) {
    val resolvedChoice = resolveNousThemeChoice(profile, choice)
    val dark = when (resolvedChoice) {
        ThemeChoice.System -> isSystemInDarkTheme()
        ThemeChoice.Light -> false
        ThemeChoice.Dark -> true
    }
    val baseResolved = remember(profile, dark, overrides) { resolveNousTokens(profile, dark, overrides) }
    val useSystemFont = AppFont.system
    val resolved = remember(baseResolved, useSystemFont) {
        if (useSystemFont) baseResolved.copy(
            semantic = baseResolved.semantic.copy(typography = baseResolved.semantic.typography.withSystemFont()),
        ) else baseResolved
    }
    val semantic = resolved.semantic
    val colors = semantic.colors
    val typography = semantic.typography
    val legacyClear = LocalClearColors.current
    val legacyAppearance = LocalGlassComponentAppearance.current
    val baseShapes = MaterialTheme.shapes
    val baseTypography = MaterialTheme.typography

    val themeConfig = remember(resolved) {
        NousThemeConfig(
            colors = NousColors(
                actionPrimary = colors.colorScheme.primary,
                surfaceWash = colors.glassWash,
            ),
            typography = NousTypography(
                actionLabel = typography.actionLabel ?: typography.bodyStrong,
                body = typography.body,
            ),
        )
    }
    val editorialTypography = remember(resolved) {
        NousEditorialTypography(
            headline = typography.headline,
            title = typography.title ?: typography.editorial,
            label = typography.label,
            eyebrow = typography.eyebrow,
        )
    }
    val spacing = remember(resolved.primitives) {
        val scale = resolved.primitives.spacing
        NousSpacing(
            rowHorizontal = scale.lg,
            rowVertical = scale.sm,
            rowIconGap = scale.md,
            rowValueGap = scale.sm,
            fieldHorizontal = scale.lg,
            fieldVertical = scale.md,
            rowMinHeight = resolved.primitives.minimumTouchTarget,
            fieldMinHeight = resolved.primitives.minimumTouchTarget,
        )
    }
    val feedback = remember(resolved) {
        NousFeedbackColors(
            rowIcon = colors.colorScheme.onSurfaceVariant,
            focusRing = colors.focusRing,
            destructive = colors.colorScheme.error,
            fieldError = colors.colorScheme.error,
        )
    }
    val selection = remember(resolved) {
        NousSelectionColors(
            toggle = colors.selection,
            choice = colors.selection,
            adjustment = colors.selection,
        )
    }
    val slider = remember(resolved) {
        NousSliderAppearance(
            inactiveTrack = colors.colorScheme.outlineVariant,
            thumbFill = colors.colorScheme.surface,
            thumbOutline = colors.selection,
        )
    }
    val bars = remember(resolved) {
        NousBarAppearance(
            selectionFill = resolveOpaqueBarSelectionFill(colors.selectionContainer, colors.navigationSurface),
            shortcutFill = colors.colorScheme.primary,
            shortcutInk = colors.colorScheme.onPrimary,
        )
    }
    val cards = remember(resolved) { NousCardAppearance(edge = colors.colorScheme.outlineVariant) }
    val clearColors = remember(legacyClear, resolved) {
        legacyClear.copy(
            dark = dark,
            wall = listOf(colors.canvas, colors.canvas, colors.canvas),
            blooms = emptyList(),
            hero = colors.colorScheme.onBackground,
            heroGlow = Color.Transparent,
            ink = colors.colorScheme.onSurface,
            inkSoft = colors.colorScheme.onSurfaceVariant,
            inkFaint = colors.textTertiary,
            line = colors.colorScheme.outlineVariant,
            glass = colors.glassWash,
            rim = colors.glassRim,
            frost = colors.glassFrost,
            desk = colors.canvas,
            capsule = colors.navigationSurface,
            // Only the generic Paper card receives the shared semantic card role; domain tones remain consumer-owned.
            tones = legacyClear.tones + (Tone.Paper to CardTone(
                colors.surfaceRaised, colors.surfaceRaised, colors.colorScheme.onSurface, colors.colorScheme.primary,
            )),
        )
    }
    val glassAppearance = remember(legacyAppearance, resolved) {
        legacyAppearance.copy(
            body = legacyAppearance.body ?: typography.body,
            bodyStrong = legacyAppearance.bodyStrong ?: typography.bodyStrong ?: typography.actionLabel,
            headline = legacyAppearance.headline ?: typography.headline,
            title = legacyAppearance.title ?: typography.title ?: typography.editorial,
            label = legacyAppearance.label ?: typography.label,
            eyebrow = legacyAppearance.eyebrow ?: typography.eyebrow,
            scrim = legacyAppearance.scrim ?: colors.scrim,
        )
    }
    val materialTypography = remember(baseTypography, typography) {
        typography.toMaterialTypography(baseTypography)
    }

    MaterialTheme(
        colorScheme = colors.colorScheme,
        typography = materialTypography,
        shapes = baseShapes,
    ) {
        CompositionLocalProvider(
            LocalNousProductProfile provides profile,
            LocalNousResolvedTokens provides resolved,
            LocalNousPrimitiveTokens provides resolved.primitives,
            LocalNousComponentTokens provides resolved.components,
            LocalNousContentDensity provides semantic.density,
            LocalNousSurfaceMaterialPolicy provides semantic.materials,
            LocalNousThemeConfig provides themeConfig,
            LocalNousEditorialTypography provides editorialTypography,
            LocalNousSpacing provides spacing,
            LocalNousFeedbackColors provides feedback,
            LocalNousSelectionColors provides selection,
            LocalNousSliderAppearance provides slider,
            LocalNousBarAppearance provides bars,
            LocalNousCardAppearance provides cards,
            LocalGlassComponentAppearance provides glassAppearance,
            LocalClearColors provides clearColors,
            content = content,
        )
    }
}


/** Resolve a semantic surface role through the active profile, then reuse the existing renderer. */
@Composable
fun Modifier.nousMaterial(
    role: NousSurfaceRole,
    shape: Shape,
    wash: Color = LocalNousThemeConfig.current.colors.surfaceWash ?: clear.glass,
): Modifier {
    val material = LocalNousSurfaceMaterialPolicy.current.forRole(role).toRendererMaterial()
    return nousMaterial(material = material, shape = shape, wash = wash)
}
