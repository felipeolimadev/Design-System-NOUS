package com.nous.designsystem.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified

private val LocalOpaqueTabSelection = staticCompositionLocalOf { false }

/** Experimental opt-in, scoped to this composition. Does not change selection opacity. */
@Composable
fun ProvideOpaqueTabSelectionOptimization(
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalOpaqueTabSelection provides enabled, content = content)
}

internal fun canSkipTabSelectionOptics(enabled: Boolean, surface: Color): Boolean =
    enabled && surface.isSpecified && surface.alpha == 1f

@Composable
internal fun skipTabSelectionOptics(surface: Color): Boolean =
    canSkipTabSelectionOptics(LocalOpaqueTabSelection.current, surface)
