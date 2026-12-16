package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified

/** Opt-in layout and color roles. The default preserves the original bar and dock. */
@Immutable
data class NousBarAppearance(
    val adaptiveTitle: Boolean = false,
    val selectionFill: Color? = null,
    val shortcutFill: Color? = null,
    val shortcutInk: Color? = null,
) {
    init {
        require(listOfNotNull(selectionFill, shortcutFill, shortcutInk).all {
            it.isSpecified && it.alpha == 1f
        })
        require((shortcutFill == null) == (shortcutInk == null))
    }
}

val LocalNousBarAppearance = staticCompositionLocalOf { NousBarAppearance() }

/** Width budget includes the back button, margins, fixed actions and title/search space.
 * The stacked variant keeps actions intact and scrollable instead of shrinking them.
 */
internal fun shouldStackBar(
    appearance: NousBarAppearance,
    widthDp: Float,
    fontScale: Float,
    actionCount: Int,
    hasSearch: Boolean,
): Boolean {
    if (!appearance.adaptiveTitle || actionCount <= 0 || !widthDp.isFinite()) return false
    val titleBudget = 100f * fontScale.coerceAtLeast(1f) + 32f + if (hasSearch) 48f else 0f
    return widthDp < 24f + 56f * (actionCount + 1) + titleBudget
}
