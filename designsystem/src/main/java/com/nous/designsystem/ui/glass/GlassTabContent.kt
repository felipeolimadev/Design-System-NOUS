// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt

/** Visual children of an optical tab cell. Selection, layout and optics stay caller-owned. */
@Composable
internal fun GlassTabContent(label: String, icon: ImageVector?, reveal: Float,
    textStyle: TextStyle, ink: Color, iconInk: Color, labelLines: Int) {
    if (icon != null) Icon(icon, null, tint = iconInk, modifier = Modifier.size(if (label.isEmpty()) 24.dp else (24f - 2f * reveal).dp))
    if (icon != null && label.isNotEmpty()) Spacer(Modifier.height((3f * reveal).dp))
    if (label.isNotEmpty()) Text(label, modifier = Modifier.tabLabelReveal(reveal), style = textStyle.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = labelLines, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
}

/** Keep both optical copies of a tab in composition; fade and collapse the same label
 * continuously rather than replacing the tab subtree when the dock compacts. */
internal fun Modifier.tabLabelReveal(reveal: Float): Modifier =
    this.clipToBounds().layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minHeight = 0))
        val h = (placeable.height * reveal).fastRoundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(placeable.width, h) { placeable.placeRelative(0, 0) }
    }.alpha(reveal)
