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
import androidx.compose.ui.unit.dp

/** Shared visual only; sizing, semantics and interaction are supplied by the platform wrapper. */
@Composable
internal fun GlassRadioVisual(
    selected: Boolean,
    modifier: Modifier,
    accent: Color,
    ink: Color,
    motion: AnimationSpec<Float>,
) {
    val on by animateFloatAsState(if (selected) 1f else 0f, motion, label = "radio")
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.size(24.dp).border(2.dp, ink.copy(alpha = 0.4f * (1f - on.coerceIn(0f, 1f))), CircleShape))
        Box(
            Modifier.size(24.dp).graphicsLayer { scaleX = on.coerceAtLeast(0f); scaleY = on.coerceAtLeast(0f) }.clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center,
        ) { Box(Modifier.size(9.dp).clip(CircleShape).background(Color.White)) }
    }
}
