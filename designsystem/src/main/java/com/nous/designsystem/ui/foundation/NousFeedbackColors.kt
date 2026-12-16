package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified

/**
 * Feedback and small foreground accents, independent of action fills and glass wash.
 * Null preserves the existing component default. Products choose contrast-aware values
 * for each theme; this scope does not infer contrast against arbitrary live content.
 */
@Immutable
data class NousFeedbackColors(
    val rowIcon: Color? = null,
    val focusRing: Color? = null,
    val destructive: Color? = null,
    val fieldError: Color? = null,
) {
    init {
        require(listOfNotNull(rowIcon, focusRing, destructive, fieldError)
            .all { it.isSpecified && it.alpha > 0f })
    }
}

val LocalNousFeedbackColors = staticCompositionLocalOf { NousFeedbackColors() }

/** Replaces this scope only. Provide above GlassStage for portal-owned content. */
@Composable
fun ProvideNousFeedbackColors(colors: NousFeedbackColors, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousFeedbackColors provides colors, content = content)
}

internal fun resolveFeedbackColor(explicit: Color?, legacyOverride: Color?, semantic: Color?, fallback: Color): Color =
    explicit ?: legacyOverride ?: semantic ?: fallback
