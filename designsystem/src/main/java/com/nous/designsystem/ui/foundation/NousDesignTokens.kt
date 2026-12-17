package com.nous.designsystem.ui.foundation

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared primitive scales. Profiles cannot replace geometry or the minimum interaction target. */
@Immutable
data class NousSpacingScale(
    val unit: Dp = 4.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
)

@Immutable
data class NousRadiusScale(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val full: Dp = 999.dp,
)

@Immutable
data class NousElevationScale(
    /** Ordinal depth levels from Master Reference; renderers map them to platform-specific shadow/lighting. */
    val base: Int = 0,
    val subtle: Int = 1,
    val card: Int = 2,
    val floating: Int = 3,
    val overlay: Int = 4,
) {
    init { require(listOf(base, subtle, card, floating, overlay) == listOf(0, 1, 2, 3, 4)) }
}

@Immutable
data class NousIconSizeScale(
    val small: Dp = 16.dp,
    val medium: Dp = 20.dp,
    val large: Dp = 24.dp,
    val display: Dp = 32.dp,
)

@Immutable
data class NousPrimitiveTokens(
    val spacing: NousSpacingScale = NousSpacingScale(),
    val radius: NousRadiusScale = NousRadiusScale(),
    val icon: NousIconSizeScale = NousIconSizeScale(),
    val elevation: NousElevationScale = NousElevationScale(),
    val minimumTouchTarget: Dp = 48.dp,
) {
    init {
        require(minimumTouchTarget.value.isFinite() && minimumTouchTarget >= 48.dp)
        require(spacing.unit == 4.dp) { "The shared NOUS spacing unit is fixed at 4dp." }
        val spacingValues = listOf(spacing.xs, spacing.sm, spacing.md, spacing.lg, spacing.xl, spacing.xxl)
        val radiusValues = listOf(radius.xs, radius.sm, radius.md, radius.lg, radius.xl)
        val iconValues = listOf(icon.small, icon.medium, icon.large, icon.display)
        val allDp = spacingValues + radiusValues + listOf(radius.full) + iconValues + listOf(spacing.unit)
        require(allDp.all { it.value.isFinite() && it.value >= 0f })
        require(spacingValues.all { it.value % spacing.unit.value == 0f })
        require(radiusValues.all { it.value % spacing.unit.value == 0f })
        require(iconValues.all { it.value % spacing.unit.value == 0f })
        require(spacingValues.zipWithNext().all { (a, b) -> a < b })
        require(radiusValues.zipWithNext().all { (a, b) -> a < b })
        require(radius.full > radius.xl) { "The full radius must remain a pill radius above the shared scale." }
        require(iconValues.zipWithNext().all { (a, b) -> a < b })
    }

    companion object { val Default = NousPrimitiveTokens() }
}

@Immutable
data class NousButtonTokens(
    val primaryContainer: Color,
    val primaryContent: Color,
    val tonalContainer: Color,
    val tonalContent: Color,
    val outline: Color,
    val focusRing: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
)

@Immutable
data class NousFieldTokens(
    val container: Color,
    val content: Color,
    val placeholder: Color,
    val outline: Color,
    val focusedOutline: Color,
    val error: Color,
)

@Immutable
data class NousCardTokens(
    val surface: Color,
    val content: Color,
    val secondaryContent: Color,
    val outline: Color,
)

@Immutable
data class NousSelectionTokens(
    val active: Color,
    val container: Color,
    val content: Color,
    val inactive: Color,
)

@Immutable
data class NousNavigationTokens(
    val surface: Color,
    val selectedIndicator: Color,
    val selectedContent: Color,
    val unselectedContent: Color,
    val outline: Color,
)

@Immutable
data class NousInkTokens(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val inverse: Color,
    val action: Color,
    val onAction: Color,
    val disabled: Color,
)

@Immutable
data class NousFeedbackTokens(
    val success: Color?,
    val successContainer: Color?,
    val warning: Color?,
    val warningContainer: Color?,
    val error: Color,
    val errorContainer: Color,
    val info: Color?,
    val infoContainer: Color?,
)

/** Component-layer colors are derived from semantic roles; profiles never supply component hex values. */
@Immutable
data class NousComponentTokens(
    val button: NousButtonTokens,
    val field: NousFieldTokens,
    val card: NousCardTokens,
    val selection: NousSelectionTokens,
    val navigation: NousNavigationTokens,
    val ink: NousInkTokens,
    val feedback: NousFeedbackTokens,
) {
    companion object {
        fun from(colors: NousSemanticColors): NousComponentTokens {
            val scheme = colors.colorScheme
            return NousComponentTokens(
                button = NousButtonTokens(
                    primaryContainer = scheme.primary,
                    primaryContent = scheme.onPrimary,
                    tonalContainer = scheme.secondaryContainer,
                    tonalContent = scheme.onSecondaryContainer,
                    outline = scheme.outline,
                    focusRing = colors.focusRing,
                    disabledContainer = scheme.onSurface.copy(alpha = .12f),
                    disabledContent = scheme.onSurface.copy(alpha = .38f),
                ),
                field = NousFieldTokens(
                    container = scheme.surface,
                    content = scheme.onSurface,
                    placeholder = scheme.onSurfaceVariant,
                    outline = scheme.outline,
                    focusedOutline = colors.focusRing,
                    error = scheme.error,
                ),
                card = NousCardTokens(
                    surface = colors.surfaceRaised,
                    content = scheme.onSurface,
                    secondaryContent = scheme.onSurfaceVariant,
                    outline = scheme.outlineVariant,
                ),
                selection = NousSelectionTokens(
                    active = colors.selection,
                    container = colors.selectionContainer,
                    content = scheme.onPrimaryContainer,
                    inactive = scheme.onSurfaceVariant,
                ),
                navigation = NousNavigationTokens(
                    surface = colors.navigationSurface,
                    selectedIndicator = colors.selectionContainer,
                    selectedContent = scheme.onPrimaryContainer,
                    unselectedContent = scheme.onSurfaceVariant,
                    outline = scheme.outlineVariant,
                ),
                ink = NousInkTokens(
                    primary = scheme.onSurface,
                    secondary = scheme.onSurfaceVariant,
                    tertiary = colors.textTertiary,
                    inverse = scheme.inverseOnSurface,
                    action = scheme.primary,
                    onAction = scheme.onPrimary,
                    disabled = scheme.onSurface.copy(alpha = .38f),
                ),
                feedback = NousFeedbackTokens(
                    success = colors.success,
                    successContainer = colors.successContainer,
                    warning = colors.warning,
                    warningContainer = colors.warningContainer,
                    error = scheme.error,
                    errorContainer = scheme.errorContainer,
                    info = colors.info,
                    infoContainer = colors.infoContainer,
                ),
            )
        }
    }
}

@Immutable
data class NousResolvedTokens(
    val profile: NousProductProfile,
    val isDark: Boolean,
    val primitives: NousPrimitiveTokens,
    val semantic: NousSemanticTokens,
    val components: NousComponentTokens,
)

/** Pure resolver: no Context, persistence, global settings, or composition side effects. */
fun resolveNousTokens(
    profile: NousProductProfile,
    isDark: Boolean,
    overrides: NousThemeOverrides = NousThemeOverrides(),
): NousResolvedTokens {
    val base = profile.tokensFor(isDark)
    val semantic = if (overrides.accentId == null) {
        base
    } else {
        val selectedAccent = profile.accents.resolve(overrides.accentId)
        val scheme = base.colors.colorScheme.copy(
            primary = selectedAccent.color,
            onPrimary = selectedAccent.onColor,
            primaryContainer = selectedAccent.container ?: base.colors.colorScheme.primaryContainer,
            onPrimaryContainer = selectedAccent.onContainer ?: base.colors.colorScheme.onPrimaryContainer,
            secondary = selectedAccent.color,
            onSecondary = selectedAccent.onColor,
            secondaryContainer = selectedAccent.container ?: base.colors.colorScheme.secondaryContainer,
            onSecondaryContainer = selectedAccent.onContainer ?: base.colors.colorScheme.onSecondaryContainer,
            tertiary = selectedAccent.color,
            onTertiary = selectedAccent.onColor,
            tertiaryContainer = selectedAccent.container ?: base.colors.colorScheme.tertiaryContainer,
            onTertiaryContainer = selectedAccent.onContainer ?: base.colors.colorScheme.onTertiaryContainer,
            surfaceTint = selectedAccent.color,
        )
        base.copy(colors = base.colors.copy(
            colorScheme = scheme,
            selection = selectedAccent.color,
            selectionContainer = selectedAccent.container ?: base.colors.selectionContainer,
            focusRing = selectedAccent.color,
        ))
    }
    val colors = semantic.colors
    return NousResolvedTokens(
        profile = profile,
        isDark = isDark,
        primitives = NousPrimitiveTokens.Default,
        semantic = semantic,
        components = NousComponentTokens.from(colors),
    )
}

fun NousTypographyTokens.withSystemFont(): NousTypographyTokens = copy(
    display = display?.copy(fontFamily = FontFamily.Default),
    headline = headline?.copy(fontFamily = FontFamily.Default),
    title = title?.copy(fontFamily = FontFamily.Default),
    body = body?.copy(fontFamily = FontFamily.Default),
    bodyStrong = bodyStrong?.copy(fontFamily = FontFamily.Default),
    actionLabel = actionLabel?.copy(fontFamily = FontFamily.Default),
    label = label?.copy(fontFamily = FontFamily.Default),
    caption = caption?.copy(fontFamily = FontFamily.Default),
    eyebrow = eyebrow?.copy(fontFamily = FontFamily.Default),
    mono = mono?.copy(fontFamily = FontFamily.Default),
    editorial = editorial?.copy(fontFamily = FontFamily.Default),
)

fun NousTypographyTokens.toMaterialTypography(base: Typography, useSystemFont: Boolean = false): Typography {
    fun TextStyle?.resolved(fallback: TextStyle): TextStyle = (this ?: fallback).let {
        if (useSystemFont) it.copy(fontFamily = FontFamily.Default) else it
    }
    return base.copy(
        displayLarge = display.resolved(base.displayLarge),
        displayMedium = display.resolved(base.displayMedium),
        displaySmall = display.resolved(base.displaySmall),
        headlineLarge = headline.resolved(base.headlineLarge),
        headlineMedium = headline.resolved(base.headlineMedium),
        headlineSmall = headline.resolved(base.headlineSmall),
        titleLarge = title.resolved(base.titleLarge),
        titleMedium = title.resolved(base.titleMedium),
        titleSmall = title.resolved(base.titleSmall),
        bodyLarge = body.resolved(base.bodyLarge),
        // Material bodyMedium remains regular body copy. The stronger role is opt-in for
        // emphasized rows/actions through LocalGlassComponentAppearance.bodyStrong.
        bodyMedium = body.resolved(base.bodyMedium),
        bodySmall = caption.resolved(base.bodySmall),
        labelLarge = actionLabel.resolved(base.labelLarge),
        labelMedium = label.resolved(base.labelMedium),
        labelSmall = eyebrow.resolved(base.labelSmall),
    )
}

val LocalNousResolvedTokens = androidx.compose.runtime.staticCompositionLocalOf<NousResolvedTokens?> { null }
val LocalNousPrimitiveTokens = staticCompositionLocalOf { NousPrimitiveTokens.Default }
val LocalNousComponentTokens = staticCompositionLocalOf<NousComponentTokens?> { null }
val LocalNousContentDensity = staticCompositionLocalOf { NousContentDensity.Regular }
val LocalNousSurfaceMaterialPolicy = staticCompositionLocalOf { NousSurfaceMaterialPolicy.MasterReference }
