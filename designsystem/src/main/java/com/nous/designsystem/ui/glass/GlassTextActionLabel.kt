// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** Preserve original ink precedence independently of the platform container. */
internal fun textActionInk(primary: Boolean, enabled: Boolean, ink: Color, faint: Color): Color =
    when {
        primary && enabled -> Color.White
        enabled -> ink
        else -> faint
    }

@Composable
internal fun GlassTextActionLabel(label: String, style: TextStyle, primary: Boolean,
    enabled: Boolean, ink: Color, faint: Color) {
    Text(label, style = style, maxLines = 1, color = textActionInk(primary, enabled, ink, faint))
}
