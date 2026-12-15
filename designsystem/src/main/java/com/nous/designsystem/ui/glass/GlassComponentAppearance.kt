package com.nous.designsystem.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle

/** Optional product presentation for contextual components. Null preserves the existing Artefact
 * default for that role. Provide above GlassStage, including its portal, not inside a single screen.
 * No changes to interaction, optical rendering, or consumer data. */
@Immutable
data class GlassComponentAppearance(
    val body: TextStyle? = null,
    val bodyStrong: TextStyle? = null,
    val headline: TextStyle? = null,
    val title: TextStyle? = null,
    val label: TextStyle? = null,
    val eyebrow: TextStyle? = null,
    val fieldShape: Shape? = null,
    val actionShape: Shape? = null,
    val scrim: Color? = null,
    val rowLabelMaxLines: Int? = null,
) {
    init { require(rowLabelMaxLines == null || rowLabelMaxLines > 0) }
}

val LocalGlassComponentAppearance = staticCompositionLocalOf { GlassComponentAppearance() }
