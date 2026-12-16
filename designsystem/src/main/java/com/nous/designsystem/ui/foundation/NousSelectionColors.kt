package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified

/**
 * Selection fills are independent of actions, feedback ink and optical policy.
 * Unspecified roles retain each component's historical default. Products must
 * choose colors with sufficient contrast against the existing white thumb/mark.
 */
@Immutable
data class NousSelectionColors(
    val toggle: Color? = null,
    val choice: Color? = null,
    val adjustment: Color? = null,
) {
    init {
        require(listOfNotNull(toggle, choice, adjustment)
            .all { it.isSpecified && it.alpha > 0f })
    }
}

val LocalNousSelectionColors = staticCompositionLocalOf { NousSelectionColors() }

@Composable
fun ProvideNousSelectionColors(colors: NousSelectionColors, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousSelectionColors provides colors, content = content)
}

internal fun selectionAccent(semantic: Color?, fallback: Color): Color = semantic ?: fallback
