// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt

/** Shared track geometry only. Backdrop, shape, interaction and thumb are caller-owned. */
@Composable
internal fun GlassSliderTrack(
    progress: () -> Float,
    track: Color,
    accent: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    trackInteraction: Modifier = Modifier,
) {
    Box(modifier) {
        Box(Modifier.clip(shape).background(track).then(trackInteraction).height(6.dp).fillMaxWidth())
        Box(
            Modifier.clip(shape).background(accent).height(6.dp).layout { m, cons ->
                val p = m.measure(cons)
                layout((cons.maxWidth * progress()).fastRoundToInt(), p.height) { p.place(0, 0) }
            },
        )
    }
}
