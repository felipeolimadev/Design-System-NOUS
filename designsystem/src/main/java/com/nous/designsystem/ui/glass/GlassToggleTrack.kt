// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/** Shared visual track; optical recording, thumb and interactions remain caller-owned. */
@Composable
internal fun GlassToggleTrack(
    progress: () -> Float,
    track: Color,
    accent: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    Box(modifier.clip(shape).drawBehind { drawRect(lerp(track, accent, progress())) }.size(64.dp, 28.dp))
}
