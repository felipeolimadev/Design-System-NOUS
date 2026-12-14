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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.flow.collect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion

private val ContactEasing = CubicBezierEasing(0.20f, 0f, 0f, 1f)
internal val LocalNousUnifiedContactStudy = staticCompositionLocalOf { false }

internal data class ContactFrame(val press: Boolean = false, val drag: Boolean = false,
    val x01: Float = .5f, val y01: Float = .5f, val speedDpS: Float = 0f,
    val cancelled: Boolean = false)

internal fun nousContactFrame(position: Offset?, size: IntSize, press: Boolean, drag: Boolean,
    cancelled: Boolean = false): ContactFrame {
    val valid = position != null && position.x.isFinite() && position.y.isFinite() &&
        size.width > 0 && size.height > 0
    return ContactFrame(press && !cancelled, drag && !cancelled,
        if (valid) (position!!.x / size.width).coerceIn(0f, 1f) else .5f,
        if (valid) (position!!.y / size.height).coerceIn(0f, 1f) else .5f,
        cancelled = cancelled)
}

/** Observe the existing gesture owner; never install another pointer detector.
 * Drag velocity is unknown from InteractionSource and stays zero until a native
 * gesture owner supplies it. No inferred velocity from animation progress. */
@Composable
internal fun rememberNousContactFrame(source: MutableInteractionSource, enabled: Boolean,
    size: IntSize): State<ContactFrame> {
    val frame = remember(source, enabled, size) { mutableStateOf(ContactFrame()) }
    LaunchedEffect(source, enabled, size) {
        if (!enabled) return@LaunchedEffect
        var press: PressInteraction.Press? = null
        var drag: DragInteraction.Start? = null
        source.interactions.collect { interaction ->
            var cancelled = false
            when (interaction) {
                is PressInteraction.Press -> press = interaction
                is PressInteraction.Release -> if (press == interaction.press) press = null
                is PressInteraction.Cancel -> if (press == interaction.press) { press = null; cancelled = true }
                is DragInteraction.Start -> drag = interaction
                is DragInteraction.Stop -> if (drag == interaction.start) drag = null
                is DragInteraction.Cancel -> if (drag == interaction.start) { drag = null; cancelled = true }
            }
            frame.value = nousContactFrame(press?.pressPosition, size, press != null, drag != null, cancelled)
        }
    }
    return frame
}

@Composable
internal fun nousContactAnimation(active: Boolean, enabled: Boolean): State<Float> =
    animateFloatAsState(
        targetValue = if (active && enabled) 1f else 0f,
        animationSpec = when {
            !enabled || LocalReduceMotion.current -> snap()
            active -> tween(durationMillis = 90, easing = ContactEasing)
            else -> spring(dampingRatio = 1f, stiffness = 900f)
        }, label = "NOUS shared contact")

@Composable
internal fun nousContactProgress(source: MutableInteractionSource, enabled: Boolean = true): State<Float> {
    val pressed by source.collectIsPressedAsState()
    return nousContactAnimation(pressed, enabled)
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
