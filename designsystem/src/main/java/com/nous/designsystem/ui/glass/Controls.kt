// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import com.nous.designsystem.ui.foundation.LocalNousSliderAppearance
import com.nous.designsystem.ui.foundation.resolveTrack
import com.nous.designsystem.ui.foundation.resolveThumb
import androidx.compose.foundation.border
import com.nous.designsystem.ui.foundation.LocalNousSelectionColors
import com.nous.designsystem.ui.foundation.selectionAccent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.nous.designsystem.ui.theme.Candy
import com.nous.designsystem.ui.theme.clear
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import kotlin.math.abs
import kotlinx.coroutines.flow.collectLatest

/** The thumb both controls share: an opaque white capsule at rest, a refracting lens while held. */
@Composable
private fun Modifier.thumb(drag: DampedDragAnimation, track: com.kyant.backdrop.backdrops.LayerBackdrop, lensHeight: Float, lensAmount: Float, trackScale: Float, restingFill: Color = Color.White): Modifier {
    val backdrop = LocalBackdrop.current
    val style = performanceStyle(GlassSettings.style.copy(chromaticAberration = true))
    return drawBackdrop(
        backdrop = rememberCombinedBackdrop(
            backdrop,
            rememberBackdrop(track) { draw ->
                val p = drag.pressProgress
                scale(lerp(2f / 3f, trackScale, p), lerp(0f, trackScale, p)) { draw() }
            },
        ),
        shape = { Capsule },
        effects = {
            val p = drag.pressProgress
            if (p > 0f) blur(8f.dp.toPx() * (1f - p) * style.blur)
            lens(
                lensHeight.dp.toPx() * p * style.refractionHeight, lensAmount.dp.toPx() * p * style.refractionAmount,
                chromaticAberration = style.chromaticAberration,
            )
        },
        highlight = {
            val p = drag.pressProgress
            if (p <= 0f || style.highlight <= 0f) null
            else Highlight.Ambient.copy(width = Highlight.Ambient.width / 1.5f, blurRadius = Highlight.Ambient.blurRadius / 1.5f, alpha = p * style.highlight.coerceIn(0f, 1f))
        },
        shadow = null,
        innerShadow = {
            val p = drag.pressProgress
            if (p <= 0f) null else InnerShadow(radius = 4f.dp * p, alpha = p)
        },
        // covered by the white surface at rest: don't record or blur what nobody can see
        onDrawBackdrop = { draw -> if (drag.pressProgress > 0f) draw() },
        layerBlock = {
            scaleX = drag.scaleX
            scaleY = drag.scaleY
        },
        onDrawSurface = { drawRect(restingFill.copy(alpha = 1f - drag.pressProgress)) },
    )
}

/** A glass switch: drag or tap, the thumb turns to glass under the finger. */
@Composable
fun GlassToggle(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier, accent: Color = selectionAccent(LocalNousSelectionColors.current.toggle, Candy.Mint)) {
    val c = clear
    val track = if (c.dark) Color(0xFF787880).copy(0.36f) else Color(0xFF787878).copy(0.2f)
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val haptics = LocalHaptics.current
    val dragWidth = with(density) { 20f.dp.toPx() }
    val currentDragWidth by rememberUpdatedState(dragWidth)
    val currentLtr by rememberUpdatedState(isLtr)
    val currentHaptics by rememberUpdatedState(haptics)
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(checked)
    val change by rememberUpdatedState(onChange)
    val keyboardSource = remember { MutableInteractionSource() }
    val keyboardActivation = remember { ToggleKeyboardActivation() }
    var didDrag by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    val drag = remember(scope) {
        DampedDragAnimation(
            scope, fraction, 0f..1f, 0.001f, 1f, 1.5f,
            onDragStarted = {},
            onDragStopped = {
                val next = resolveToggleRelease(current, didDrag, fraction)
                fraction = if (next) 1f else 0f
                didDrag = false
                if (next != current) {
                    currentHaptics?.play(if (next) Feel.ToggleOn else Feel.ToggleOff)
                    change(next)
                }
            },
            onDrag = { _, d ->
                if (!didDrag) didDrag = d.x != 0f
                fraction = advanceToggleFraction(fraction, d.x, currentDragWidth, currentLtr)
            },
        )
    }
    // Switch-specific observer: inspectDragGestures returns the UP sample to
    // onDragEnd without forwarding its delta to onDrag. Apply it before resolving
    // the controlled value. Keep other DampedDragAnimation clients unchanged.
    val toggleGesture = Modifier.pointerInput(drag) {
        inspectDragGestures(
            onDragStart = { down ->
                drag.onDragStarted.invoke(drag, down.position)
                drag.press()
            },
            onDragEnd = { up ->
                val finalDelta = up.positionChange()
                if (finalDelta.x != 0f) drag.onDrag.invoke(drag, size, finalDelta)
                drag.onDragStopped.invoke(drag)
                drag.release()
            },
            onDragCancel = {
                // A consumed/cancelled gesture must not commit a toggle.
                didDrag = false
                fraction = if (current) 1f else 0f
                drag.release()
            },
        ) { _, delta -> drag.onDrag.invoke(drag, size, delta) }
    }
    LaunchedEffect(drag) { snapshotFlow { fraction }.collectLatest { drag.updateValue(it) } }
    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (target != fraction) {
            fraction = target
            drag.animateToValue(target)
        }
    }
    val trackLayer = rememberLayerBackdrop()
    val stretch = rememberLiquidStretchState(stretchFactor = 0.4f, minScale = 0.85f, maxScale = 1.2f)
    LaunchedEffect(drag, stretch) { snapshotFlow { drag.value }.collect { stretch.onPositionSample(it * dragWidth) } }
    Box(
        modifier
            .focusRing(keyboardSource, corner = 14.dp)
            .onFocusChanged { if (!it.isFocused) keyboardActivation.cancel() }
            .onPreviewKeyEvent { event ->
                val activation = event.key == Key.Enter || event.key == Key.Spacebar ||
                    event.key == Key.DirectionCenter || event.key == Key.NumPadEnter
                if (!activation) false
                else {
                    val key = event.key.keyCode
                    when (event.type) {
                        KeyEventType.KeyDown -> keyboardActivation.down(key)
                        KeyEventType.KeyUp -> { if (keyboardActivation.up(key)) change(!current) }
                        else -> Unit
                    }
                    true
                }
            }
            .focusable(interactionSource = keyboardSource)
            .clip(Capsule).then(toggleGesture).semantics {
                role = Role.Switch
                toggleableState = ToggleableState(current)
                onClick { change(!current); true }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        GlassToggleTrack({ drag.value }, track, accent, Capsule, Modifier.layerBackdrop(trackLayer))
        Box(
            Modifier
                .graphicsLayer {
                    val pad = 2f.dp.toPx()
                    translationX = if (isLtr) lerp(pad, pad + dragWidth, drag.value) else lerp(-pad, -(pad + dragWidth), drag.value)
                }
                .liquidStretch(stretch)
                .thumb(drag, trackLayer, 5f, 10f, 0.75f)
                .size(40.dp, 24.dp),
        )
    }
}

/** A glass slider: the candy fill follows the thumb, which turns to glass while held. */
@Composable
fun GlassSlider(
    value: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    accent: Color = selectionAccent(LocalNousSelectionColors.current.adjustment, Candy.Sky),
) {
    val c = clear
    val appearance = LocalNousSliderAppearance.current
    val track = appearance.resolveTrack(if (c.dark) Color(0xFF787880).copy(0.36f) else Color(0xFF787878).copy(0.2f))
    val trackLayer = rememberLayerBackdrop()
    val keyboardSource = remember { MutableInteractionSource() }
    val keyboardLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val supportsAdjustment = validAccessibleSliderRange(range) && value.isFinite()
    val keyboardModifier = if (supportsAdjustment) Modifier
        .focusRing(keyboardSource)
        .onPreviewKeyEvent { event ->
            val increase = when (event.key) {
                Key.DirectionRight -> horizontalSliderIncrease(true, keyboardLtr)
                Key.DirectionLeft -> horizontalSliderIncrease(false, keyboardLtr)
                Key.DirectionUp -> true
                Key.DirectionDown -> false
                else -> null
            }
            if (increase == null) false
            else {
                if (event.type == KeyEventType.KeyDown) {
                    keyboardSliderTarget(value, range, increase)?.let(onChange)
                }
                // At a range boundary keep focus; TAB is not intercepted.
                true
            }
        }
        .focusable(interactionSource = keyboardSource)
    else Modifier
    val semanticModifier = if (supportsAdjustment) Modifier.semantics {
        progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range.start, range.endInclusive), range)
        setProgress { requested ->
            val target = accessibleSliderTarget(value, requested, range)
            if (target == null) false else {
                onChange(target)
                true
            }
        }
    } else Modifier
    BoxWithConstraints(modifier.fillMaxWidth().then(semanticModifier).then(keyboardModifier), contentAlignment = Alignment.CenterStart) {
        val width = constraints.maxWidth.coerceAtLeast(1)
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val scope = rememberCoroutineScope()
        val current = value.coerceIn(range.start, range.endInclusive)
        val change by rememberUpdatedState(onChange)
        var dragging by remember { mutableStateOf(false) }
        val drag = remember(scope, isLtr, width, range.start, range.endInclusive) {
            DampedDragAnimation(
                scope, current, range, 0.001f, 1f, 1.5f,
                onDragStarted = { dragging = true },
                onDragStopped = { dragging = false },
                onDrag = { _, d ->
                    val delta = (range.endInclusive - range.start) * (d.x / width.toFloat())
                    if (delta != 0f) {
                        val next = (if (isLtr) targetValue + delta else targetValue - delta).coerceIn(range.start, range.endInclusive)
                        updateValue(next)
                        change(next)
                    }
                },
            )
        }
        val stretch = rememberLiquidStretchState(stretchFactor = 0.4f, minScale = 0.85f, maxScale = 1.2f)
        LaunchedEffect(drag, stretch, width) { snapshotFlow { drag.progress }.collect { stretch.onPositionSample(it * width) } }
        LaunchedEffect(current, dragging, drag) {
            if (!dragging && abs(drag.targetValue - current) > 0.001f) drag.updateValue(current)
        }
        GlassSliderTrack(
            progress = { drag.progress },
            track = track,
            accent = accent,
            shape = Capsule,
            modifier = Modifier.layerBackdrop(trackLayer),
            trackInteraction = Modifier.pointerInput(width, isLtr, range.start, range.endInclusive) {
                detectTapGestures { p ->
                    val delta = (range.endInclusive - range.start) * (p.x / width.toFloat())
                    val target = (if (isLtr) range.start + delta else range.endInclusive - delta).coerceIn(range)
                    drag.animateToValue(target)
                    change(target)
                }
            },
        )
        Box(
            Modifier
                .graphicsLayer {
                    translationX = (-size.width / 2f + width * drag.progress).fastCoerceIn(-size.width / 4f, width - size.width * 3f / 4f) * if (isLtr) 1f else -1f
                }
                .then(drag.modifier)
                .liquidStretch(stretch)
                .then(appearance.thumbOutline?.let { Modifier.border(1.dp, it, Capsule) } ?: Modifier)
                .thumb(drag, trackLayer, 10f, 14f, 1f, appearance.resolveThumb())
                .size(40.dp, 24.dp),
        )
    }
}
