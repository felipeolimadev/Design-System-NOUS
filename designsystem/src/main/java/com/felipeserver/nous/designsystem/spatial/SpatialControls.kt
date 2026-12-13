package com.felipeserver.nous.designsystem.spatial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.motion.*
import kotlin.math.*

object SpatialDialMath {
    fun snap(value: Float, range: ClosedFloatingPointRange<Float>, step: Float): Float {
        require(value.isFinite() && range.start.isFinite() && range.endInclusive.isFinite() &&
            range.endInclusive > range.start && step.isFinite() && step > 0)
        val lo = range.start.toDouble()
        val hi = range.endInclusive.toDouble()
        val v = value.toDouble().coerceIn(lo, hi)
        val n = floor((v - lo) / step.toDouble())
        val lower = (lo + n * step).coerceIn(lo, hi)
        val upper = (lo + (n + 1) * step).coerceIn(lo, hi)
        // The final endpoint is an actual detent, even for an incomplete step.
        return (if (v - lower < upper - v) lower else upper).toFloat()
    }

    fun adjacent(value: Float, range: ClosedFloatingPointRange<Float>, step: Float, forward: Boolean): Float {
        val v = snap(value, range, step).toDouble()
        val lo = range.start.toDouble()
        val hi = range.endInclusive.toDouble()
        val position = (v - lo) / step.toDouble()
        val index = if (forward) floor(position + 1e-6) + 1 else ceil(position - 1e-6) - 1
        return (lo + index * step).coerceIn(lo, hi).toFloat()
    }

    fun angleValue(x: Float, y: Float, range: ClosedFloatingPointRange<Float>): Float {
        require(x.isFinite() && y.isFinite() && range.start.isFinite() && range.endInclusive.isFinite() && range.endInclusive > range.start)
        val angle = ((atan2(y, x) * 180f / PI.toFloat()) + 360f) % 360f
        val relative = (angle - 135f + 360f) % 360f
        val fraction = if (relative > 270f) { if (relative > 315f) 0f else 1f } else relative / 270f
        return range.start + (range.endInclusive - range.start) * fraction
    }
}
/** Drag on the dial, or use accessible slider/step buttons. Caller owns value. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpatialPrecisionDial(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>,
    step: Float, label: String, lessLabel: String, moreLabel: String, modifier: Modifier = Modifier,
    display: (Float) -> String = { it.toString() }) {
    require(value.isFinite() && value in range)
    val snapped = SpatialDialMath.snap(value, range, step)
    val palette = NousColors.current
    val ink = palette.ink
    val olive = palette.olive
    val rim = palette.border
    val face = palette.surface
    val indexColor = if (SpatialFinishPolicy.contrast(palette.canvas, olive) >= 3f) palette.canvas else ink
    val ring = palette.muted
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onValueChange)
    val haptic = rememberNousHaptics()
    val changeWithFeedback: (Float) -> Unit = { next ->
        val v = SpatialDialMath.snap(next, range, step)
        if (v != current) { change(v); haptic(NousHaptic.Selection) }
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box(Modifier.size(148.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().semantics {
                contentDescription = label
                stateDescription = display(value)
                progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                setProgress { if (it.isFinite()) { changeWithFeedback(it); true } else false }
            }.pointerInput(range, step) {
                detectDragGestures { pointer, _ ->
                    pointer.consume()
                    val x = pointer.position.x - size.width / 2f
                    val y = pointer.position.y - size.height / 2f
                    // A central dead zone prevents unstable angles at the pivot.
                    if (hypot(x, y) >= minOf(size.width, size.height) * .14f) {
                        changeWithFeedback(SpatialDialMath.angleValue(x, y, range))
                    }
                }
            }) {
                val radius = size.minDimension / 2f
                // Stationary outer ring, recessed rim and directional finish.
                // All gradients stay inside the instrument; no animated blur.
                drawCircle(Brush.verticalGradient(listOf(ring, rim)), radius * .97f)
                drawCircle(rim, radius * .96f, style = Stroke(1.dp.toPx()))
                drawCircle(face, radius * .80f)
                drawCircle(Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = .12f).compositeOver(olive),
                        olive, Color.Black.copy(alpha = .18f).compositeOver(olive)),
                    center = center - Offset(radius * .28f, radius * .32f), radius = radius * 1.35f),
                    radius * .75f)
                drawCircle(Color.Black.copy(alpha = .18f), radius * .75f, style = Stroke(1.dp.toPx()))
                drawArc(ink, 135f, 270f * ((snapped - range.start) / (range.endInclusive - range.start)), false,
                    topLeft = Offset(radius * .04f, radius * .04f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.92f, radius * 1.92f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                drawArc(ink, 135f, 270f, false, topLeft = Offset(radius * .12f, radius * .12f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f), style = Stroke(width = 1.dp.toPx()))
                for (i in 0..24) {
                    val a = (135.0 + i * 270.0 / 24) * PI / 180.0
                    val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
                    drawLine(ink, center + dir * radius * .82f, center + dir * radius * .94f, if (i % 6 == 0) 2.dp.toPx() else 1.dp.toPx())
                }
                val angle = (135.0 + 270.0 * (snapped - range.start) / (range.endInclusive - range.start)) * PI / 180
                val d = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(indexColor, center + d * radius * .52f, center + d * radius * .70f, 4.dp.toPx(), StrokeCap.Round)
            }
            Surface(shape = SpatialGeometry.capsule, color = NousColors.Surface, contentColor = ink,
                border = androidx.compose.foundation.BorderStroke(1.dp, rim), shadowElevation = 2.dp) {
                Text(display(value), Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NousButton({ changeWithFeedback(SpatialDialMath.adjacent(value, range, step, false)) },
                modifier = Modifier.widthIn(min = NousSpacing.touchTarget), enabled = value > range.start,
                style = NousButtonStyle.Secondary) { Text(lessLabel) }
            NousButton({ changeWithFeedback(SpatialDialMath.adjacent(value, range, step, true)) },
                modifier = Modifier.widthIn(min = NousSpacing.touchTarget), enabled = value < range.endInclusive,
                style = NousButtonStyle.Secondary) { Text(moreLabel) }
        }
    }
}
@Composable
fun SpatialComposer(value: String, onValueChange: (String) -> Unit, placeholder: String,
    submitLabel: String, onSubmit: () -> Unit, modifier: Modifier = Modifier,
    actions: List<NousAction> = emptyList(), onAction: (String) -> Unit = {}, moreLabel: String) {
    SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Transient, modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value, onValueChange, Modifier.fillMaxWidth(), placeholder = { Text(placeholder) },
                minLines = 1, maxLines = 5, shape = SpatialGeometry.content, colors = TextFieldDefaults.colors(
                    focusedContainerColor = NousColors.Canvas, unfocusedContainerColor = NousColors.Canvas))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (actions.isNotEmpty()) Box(Modifier.weight(1f)) { NousActionToolbar(actions, onAction, moreLabel, maxVisible = 3) }
                else Spacer(Modifier.weight(1f))
                NousButton(onSubmit, enabled = value.isNotBlank()) { Text(submitLabel) }
            }
        }
    }
}
/**
 * Opt-in compact single-line command/address composer for floating navigation.
 * Keeps auxiliary commands in a labeled overflow, not a permanent second row.
 * The original multiline SpatialComposer remains available for long-form input.
 * Enlarged text and narrow widths use the existing stacked layout.
 */
@Composable
fun SpatialCompactComposer(value: String, onValueChange: (String) -> Unit, placeholder: String,
    submitLabel: String, onSubmit: () -> Unit, modifier: Modifier = Modifier,
    actions: List<NousAction> = emptyList(), onAction: (String) -> Unit = {}, moreLabel: String) {
    val focus = LocalFocusManager.current
    val submit: () -> Unit = {
        if (value.isNotBlank()) {
            focus.clearFocus()
            onSubmit()
        }
    }
    var overflow by remember { mutableStateOf(false) }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 280.dp || LocalDensity.current.fontScale > 1.3f) {
            SpatialComposer(value, onValueChange, placeholder, submitLabel, submit,
                actions = actions, onAction = onAction, moreLabel = moreLabel)
        } else {
            SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Navigation, Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (actions.isNotEmpty()) Box {
                        NousIconButton(NousSymbols.More, moreLabel, { overflow = true })
                        NousDropdownMenu(overflow, { overflow = false }) {
                            actions.forEach { action ->
                                DropdownMenuItem(
                                    text = { Text(action.label) },
                                    leadingIcon = { Icon(action.icon, null) },
                                    enabled = action.enabled,
                                    onClick = { overflow = false; onAction(action.id) }
                                )
                            }
                        }
                    }
                    TextField(value, onValueChange, Modifier.weight(1f),
                        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true, shape = SpatialGeometry.capsule,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submit() }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent))
                    NousButton(submit, enabled = value.isNotBlank()) { Text(submitLabel) }
                }
            }
        }
    }
}
@Composable
fun SpatialPrecisionSlider(value: Float, onValueChange: (Float) -> Unit, label: String,
    modifier: Modifier = Modifier, range: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0,
    display: (Float) -> String = { it.toString() }) =
    SpatialPrecisionSlider(value, onValueChange, label, enabled = LocalNousSpecimenState.current != "Disabled",
        modifier = modifier, range = range, steps = steps, display = display)

@Composable
fun SpatialPrecisionSlider(value: Float, onValueChange: (Float) -> Unit, label: String, enabled: Boolean,
    modifier: Modifier = Modifier, range: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0,
    display: (Float) -> String = { it.toString() }) =
    SpatialPrecisionSlider(value, onValueChange, label, enabled, readingVisible = true,
        modifier = modifier, range = range, steps = steps, display = display)

/** Hide the repeated reading when another instrument already displays the same value. */
@Composable
fun SpatialPrecisionSlider(value: Float, onValueChange: (Float) -> Unit, label: String, enabled: Boolean,
    readingVisible: Boolean, modifier: Modifier = Modifier, range: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0,
    display: (Float) -> String = { it.toString() }) {
    val reading = display(value)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val visual = Modifier.semantics { hideFromAccessibility() }
            Text(label, Modifier.weight(1f).then(visual), style = MaterialTheme.typography.labelLarge)
            if (readingVisible) Text(reading, visual,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NousFonts.Technical))
        }
        NousInstrumentSlider(value, onValueChange, range=range, steps=steps, graduations=true,
            enabled = enabled, modifier = Modifier.semantics { contentDescription = label; stateDescription = reading })
    }
}
