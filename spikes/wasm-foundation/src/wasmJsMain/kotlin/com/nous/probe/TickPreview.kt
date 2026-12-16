package com.nous.probe

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeViewport
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.GlassTickVisual
import com.nous.designsystem.ui.glass.GlassRadioVisual
import com.nous.designsystem.ui.glass.GlassSliderTrack
import com.nous.designsystem.ui.glass.GlassToggleTrack
import com.nous.designsystem.ui.glass.accessibleSliderTarget
import com.nous.designsystem.ui.glass.keyboardSliderTarget
import com.nous.designsystem.ui.glass.advanceToggleFraction
import com.nous.designsystem.ui.glass.resolveToggleRelease
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val feedback = feedbackRoute()
    val navigation = navigationRoute()
    ComposeViewport { when {
        feedback -> FeedbackPreview()
        navigation -> NavigationPreview()
        actionsRoute() -> ActionsPreview()
        else -> TickPreview()
    } }
}

/** Fixture only: platform-specific ink and motion are explicit, not a fake Android theme. */
@Composable
private fun TickPreview() {
    val dark = isSystemInDarkTheme()
    val canvas = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val accent = if (dark) Color(0xFF9BC8A5) else Color(0xFF416548)
    var selected by remember { mutableStateOf(false) }
    var tickFocused by remember { mutableStateOf(false) }
    var choice by remember { mutableIntStateOf(0) }
    var adjustment by remember { mutableFloatStateOf(.5f) }
    var adjustmentFocused by remember { mutableStateOf(false) }
    val currentAdjustment by rememberUpdatedState(adjustment)
    var enabled by remember { mutableStateOf(false) }
    var switchFocused by remember { mutableStateOf(false) }
    val currentEnabled by rememberUpdatedState(enabled)
    var switchDragFraction by remember { mutableStateOf<Float?>(null) }
    val animatedSwitchProgress by animateFloatAsState(
        switchDragFraction ?: if (enabled) 1f else 0f,
        if (switchDragFraction != null) snap() else spring(.58f, 420f, .0005f),
        label = "web switch"
    )
    val switchProgress = switchDragFraction ?: animatedSwitchProgress
    ProvideNousSelectionColors(NousSelectionColors(choice = accent)) {
        Box(Modifier.fillMaxSize().background(canvas)) {
            Column(Modifier.offset(32.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText("NOUS / WASM PROBE", style = TextStyle(color = ink, fontSize = 12.sp))
                BasicText("Selection", style = TextStyle(color = ink, fontSize = 28.sp))
            }
            Row(Modifier.offset(y = 112.dp).padding(horizontal = 32.dp).widthIn(max = 320.dp).fillMaxWidth().height(64.dp)
                .border(2.dp, if (tickFocused) accent else Color.Transparent, RoundedCornerShape(12.dp))
                .onFocusChanged { tickFocused = it.isFocused }
                .toggleable(value = selected, role = Role.Checkbox, onValueChange = { selected = it })
                .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassTickVisual(selected, Modifier,
                    selectionAccent(LocalNousSelectionColors.current.choice, accent),
                    ink, Icons.Rounded.Check, spring(.58f, 420f, .0005f))
                BasicText(if (selected) "Selected" else "Select item", style = TextStyle(color = ink, fontSize = 16.sp))
            }
            Column(Modifier.offset(y = 192.dp).padding(horizontal = 32.dp)
                .widthIn(max = 320.dp).fillMaxWidth().selectableGroup()) {
                for (index in 0..1) {
                    var focused by remember(index) { mutableStateOf(false) }
                    Row(Modifier.fillMaxWidth().height(64.dp)
                        .border(2.dp, if (focused) accent else Color.Transparent, RoundedCornerShape(12.dp))
                        .onFocusChanged { focused = it.isFocused }
                        .selectable(selected = choice == index, role = Role.RadioButton, onClick = { choice = index })
                        .padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassRadioVisual(choice == index, Modifier.size(36.dp),
                            selectionAccent(LocalNousSelectionColors.current.choice, accent),
                            ink, spring(.58f, 420f, .0005f))
                        BasicText(if (index == 0) "Editorial" else "Spatial",
                            style = TextStyle(color = ink, fontSize = 16.sp))
                    }
                }
            }
            BasicText("Adjustment · " + (adjustment * 100).roundToInt() + "%",
                Modifier.offset(y = 336.dp).padding(horizontal = 32.dp), style = TextStyle(color = ink, fontSize = 16.sp))
            Box(Modifier.offset(y = 364.dp).padding(horizontal = 32.dp).widthIn(max = 320.dp)
                .fillMaxWidth().height(48.dp)
                .border(2.dp, if (adjustmentFocused) accent else Color.Transparent, RoundedCornerShape(12.dp))
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(adjustment, 0f..1f)
                    setProgress { requested ->
                        val target = accessibleSliderTarget(adjustment, requested, 0f..1f)
                        if (target == null) false else { adjustment = target; true }
                    }
                }
                .onFocusChanged { adjustmentFocused = it.isFocused }
                .onPreviewKeyEvent { event ->
                    val increase = when (event.key) {
                        Key.DirectionRight, Key.DirectionUp -> true
                        Key.DirectionLeft, Key.DirectionDown -> false
                        else -> null
                    }
                    if (increase == null) false else {
                        if (event.type == KeyEventType.KeyDown) {
                            keyboardSliderTarget(adjustment, 0f..1f, increase)?.let { adjustment = it }
                        }
                        true
                    }
                }
                .focusable()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val width = size.width.coerceAtLeast(1).toFloat()
                        val thumbWidth = 40.dp.toPx().coerceAtMost(width)
                        val travel = (width - thumbWidth).coerceAtLeast(0f)
                        val initial = currentAdjustment
                        val thumbLeft = travel * initial
                        val grabbedThumb = down.position.x in thumbLeft..(thumbLeft + thumbWidth)
                        // Preserve the original contact point when grabbing the thumb.
                        // Track taps keep the existing absolute adjustment behavior.
                        fun adjust(x: Float) {
                            adjustment = if (grabbedThumb) {
                                if (travel > 0f) (initial + (x - down.position.x) / travel).coerceIn(0f, 1f)
                                else initial
                            } else (x / width).coerceIn(0f, 1f)
                        }
                        if (!grabbedThumb) adjust(down.position.x)
                        down.consume()
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (pointer.isConsumed) break
                            adjust(pointer.position.x)
                            pointer.consume()
                            if (!pointer.pressed) break
                        }
                    }
                }, contentAlignment = Alignment.Center) {
                GlassSliderTrack({ adjustment },
                    if (dark) Color(0xFF787880).copy(alpha = .36f) else Color(0xFF787878).copy(alpha = .2f),
                    accent, RoundedCornerShape(50))
                // Web-only opaque thumb, explicitly not the Android optical thumb.
                // Keep the shared track visible for diagnostic comparison.
                BoxWithConstraints(Modifier.fillMaxWidth().height(24.dp)) {
                    val travel = (maxWidth - 40.dp).coerceAtLeast(0.dp)
                    val thumbShape = RoundedCornerShape(50)
                    Box(Modifier.offset(x = travel * adjustment).size(40.dp,24.dp)
                        .shadow(2.dp, thumbShape)
                        .background(Color.White, thumbShape)
                        .border(1.dp, ink.copy(alpha = .16f), thumbShape))
                }
            }
            BasicText("Shared track · drag / arrows · opaque web thumb",
                Modifier.offset(y = 436.dp).padding(horizontal = 32.dp), style = TextStyle(color = ink, fontSize = 12.sp))
            Row(Modifier.offset(y = 474.dp).padding(horizontal = 32.dp)
                .widthIn(max = 320.dp).fillMaxWidth().height(64.dp)
                .border(2.dp, if (switchFocused) accent else Color.Transparent, RoundedCornerShape(12.dp))
                .onFocusChanged { switchFocused = it.isFocused }
                .toggleable(value = enabled, role = Role.Switch, onValueChange = { enabled = it })
                .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText("Switch · " + (if (enabled) "On" else "Off"), style = TextStyle(color = ink, fontSize = 16.sp))
                Spacer(Modifier.weight(1f))
                val shape = RoundedCornerShape(50)
                Box(Modifier.size(64.dp, 28.dp).pointerInput(Unit) {
                    // Own gestures on the track only. The parent remains the
                    // semantic switch and handles label taps and keyboard.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val initial = currentEnabled
                        var fraction = if (initial) 1f else 0f
                        val travel = 20.dp.toPx()
                        val threshold = 3.dp.toPx()
                        var lastX = down.position.x
                        var didDrag = false
                        down.consume()
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (pointer.isConsumed) break
                                val totalX = pointer.position.x - down.position.x
                                val totalY = pointer.position.y - down.position.y
                                if (!didDrag && abs(totalY) > threshold && abs(totalY) > abs(totalX)) {
                                    // A vertical movement is not switch activation.
                                    pointer.consume()
                                    break
                                }
                                if (didDrag || abs(totalX) >= threshold) {
                                    val dx = if (didDrag) pointer.position.x - lastX else totalX
                                    didDrag = true
                                    fraction = advanceToggleFraction(fraction, dx, travel, true)
                                    switchDragFraction = fraction
                                }
                                lastX = pointer.position.x
                                pointer.consume()
                                if (!pointer.pressed) {
                                    enabled = resolveToggleRelease(initial, didDrag, fraction)
                                    break
                                }
                            }
                        } finally {
                            // Consumed/cancelled gestures never commit a value.
                            switchDragFraction = null
                        }
                    }
                }, contentAlignment = Alignment.CenterStart) {
                    GlassToggleTrack({ switchProgress.coerceIn(0f, 1f) },
                        if (dark) Color(0xFF787880).copy(alpha = .36f) else Color(0xFF787878).copy(alpha = .2f),
                        accent, shape)
                    // Web-only opaque thumb, not the Android refractive gesture.
                    Box(Modifier.offset(x = 2.dp + 20.dp * switchProgress.coerceIn(0f, 1f))
                        .size(40.dp, 24.dp).shadow(2.dp, shape)
                        .background(Color.White, shape)
                        .border(1.dp, ink.copy(alpha = .16f), shape))
                }
            }
            BasicText("Shared switch track · tap / drag / Space · opaque thumb",
                Modifier.offset(y = 550.dp).padding(horizontal = 32.dp), style = TextStyle(color = ink, fontSize = 12.sp))
        }
    }
}
