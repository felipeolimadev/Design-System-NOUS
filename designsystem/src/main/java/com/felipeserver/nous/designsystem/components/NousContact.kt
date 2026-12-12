package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion

private val ContactEasing = CubicBezierEasing(0.20f, 0f, 0f, 1f)

@Composable
internal fun nousContactProgress(source: MutableInteractionSource, enabled: Boolean = true): State<Float> {
    val pressed by source.collectIsPressedAsState()
    val active = enabled && pressed
    return animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = when {
            !enabled || LocalReduceMotion.current -> snap()
            active -> tween(durationMillis = 90, easing = ContactEasing)
            else -> spring(dampingRatio = 1f, stiffness = 900f)
        },
        label = "NOUS contact",
    )
}

/** The interaction belongs to the outer target. This paints only the visible face. */
internal fun Modifier.nousContactFace(shape: Shape, ink: Color, progress: State<Float>): Modifier =
    drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        onDrawBehind {
            val alpha = progress.value.coerceIn(0f, 1f) * 0.06f
            if (alpha > 0f) drawOutline(outline, ink, alpha = alpha)
        }
    }
