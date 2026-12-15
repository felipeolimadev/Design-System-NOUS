package com.kyant.backdrop

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightElement

/**
 * Explicit opaque surface, with the same native shape clipping and independent
 * specular highlight as drawBackdrop, but no backdrop capture or effect scope.
 * The base is required to be opaque; decoration is drawn on top of it.
 */
fun Modifier.drawOpaqueSurface(
    shape: () -> Shape,
    base: Color,
    highlight: (() -> Highlight?)? = null,
    decoration: DrawScope.() -> Unit = {},
): Modifier {
    require(base.alpha == 1f)
    val provider = ShapeProvider(shape)
    return this.then(if (highlight != null) HighlightElement(provider, highlight) else Modifier)
        .graphicsLayer {
            this.shape = provider.shape
            clip = true
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawBehind {
            drawRect(base)
            decoration()
        }
}
