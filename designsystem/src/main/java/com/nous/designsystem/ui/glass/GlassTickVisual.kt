// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Shared drawing primitive; platform theme and motion policy remain caller-owned. */
@Composable
internal fun GlassTickVisual(
    selected: Boolean,
    modifier: Modifier,
    accent: Color,
    ink: Color,
    mark: ImageVector,
    motion: AnimationSpec<Float>,
) {
    val on by animateFloatAsState(if (selected) 1f else 0f, motion, label = "tick")
    Box(modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.55f)).border(2.dp, ink.copy(alpha = 0.35f), CircleShape))
        Box(
            Modifier.size(22.dp).graphicsLayer { scaleX = on.coerceAtLeast(0f); scaleY = on.coerceAtLeast(0f) }.clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(mark, null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}
