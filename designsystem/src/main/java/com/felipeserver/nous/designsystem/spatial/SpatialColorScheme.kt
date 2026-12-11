package com.felipeserver.nous.designsystem.spatial

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.foundation.NousDarkPalette
import com.felipeserver.nous.designsystem.foundation.NousLightPalette
import com.felipeserver.nous.designsystem.foundation.NousGeneratedTokens

/** Candidate P0 color contract. Existing tokens only; Fixed roles are theme
 * independent. Scrim is neutral occlusion, not a content surface.
 * The legacy themes do not call this resolver. */
internal fun spatialColorScheme(base: ColorScheme, dark: Boolean): ColorScheme {
    val p = if (dark) NousDarkPalette else NousLightPalette
    val opposite = if (dark) NousLightPalette else NousDarkPalette
    val onAccent = if (dark) NousLightPalette.ink else NousLightPalette.surface
    val error = if (dark) NousGeneratedTokens.darkError else NousGeneratedTokens.lightError
    val errorSoft = if (dark) NousGeneratedTokens.darkErrorSoft else NousGeneratedTokens.lightErrorSoft
    return base.copy(
        primary = p.olive,
        onPrimary = onAccent,
        primaryContainer = p.oliveSoft,
        onPrimaryContainer = p.ink,
        secondary = p.clay,
        onSecondary = onAccent,
        secondaryContainer = p.muted,
        onSecondaryContainer = p.ink,
        tertiary = p.offline,
        onTertiary = onAccent,
        tertiaryContainer = p.offlineSoft,
        onTertiaryContainer = p.ink,
        background = p.canvas,
        onBackground = p.ink,
        surface = p.surface,
        onSurface = p.ink,
        surfaceVariant = p.muted,
        onSurfaceVariant = p.secondary,
        outline = p.secondary,
        outlineVariant = p.border,
        surfaceTint = p.olive,
        surfaceBright = p.surface,
        surfaceDim = p.canvas,
        surfaceContainerLowest = p.canvas,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.muted,
        surfaceContainerHighest = p.muted,
        error = error,
        onError = errorSoft,
        errorContainer = errorSoft,
        onErrorContainer = error,
        inverseSurface = opposite.surface,
        inverseOnSurface = opposite.ink,
        inversePrimary = opposite.olive,
        scrim = Color.Black,
        primaryFixed = NousLightPalette.oliveSoft,
        primaryFixedDim = NousDarkPalette.olive,
        onPrimaryFixed = NousLightPalette.ink,
        onPrimaryFixedVariant = NousLightPalette.ink,
        secondaryFixed = NousLightPalette.muted,
        secondaryFixedDim = NousDarkPalette.clay,
        onSecondaryFixed = NousLightPalette.ink,
        onSecondaryFixedVariant = NousLightPalette.ink,
        tertiaryFixed = NousLightPalette.offlineSoft,
        tertiaryFixedDim = NousDarkPalette.offline,
        onTertiaryFixed = NousLightPalette.ink,
        onTertiaryFixedVariant = NousLightPalette.ink,
    )
}
