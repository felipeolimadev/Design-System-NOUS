package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import com.nous.designsystem.ui.glass.GlassComponentAppearance
import com.nous.designsystem.ui.glass.LocalGlassComponentAppearance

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

/** Opt-in semantic foundation; each scope is independent and immutable.
 * This first increment covers action, card and text field roles only.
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
