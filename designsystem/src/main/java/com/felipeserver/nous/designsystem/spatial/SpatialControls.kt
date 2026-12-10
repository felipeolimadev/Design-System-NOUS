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
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.motion.*
import kotlin.math.*

object SpatialDialMath {
    fun snap(value: Float, range: ClosedFloatingPointRange<Float>, step: Float): Float {
        require(range.start.isFinite() && range.endInclusive.isFinite() && range.endInclusive > range.start && step.isFinite() && step > 0)
        return (range.start + round((value - range.start) / step) * step).coerceIn(range.start, range.endInclusive)
    }
    fun angleValue(x: Float, y: Float, range: ClosedFloatingPointRange<Float>): Float {
        val angle = ((atan2(y, x) * 180f / PI.toFloat()) + 360f) % 360f
        val relative = (angle - 135f + 360f) % 360f
        val fraction = if (relative > 270f) { if (relative > 315f) 0f else 1f } else relative / 270f
        return range.start + (range.endInclusive - range.start) * fraction
    }
}
/** Drag on the dial, or use accessible slider/step buttons. Caller owns value. */
@Composable
fun SpatialPrecisionDial(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>,
    step: Float, label: String, lessLabel: String, moreLabel: String, modifier: Modifier = Modifier,
    display: (Float) -> String = { it.toString() }) {
    require(value.isFinite() && value in range)
    val snapped = SpatialDialMath.snap(value, range, step)
    val ink = NousColors.Ink; val olive = NousColors.Olive; val muted = NousColors.Border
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
                setProgress { changeWithFeedback(it); true }
            }.pointerInput(range, step) {
                detectDragGestures { pointer, _ ->
                    pointer.consume()
                    changeWithFeedback(SpatialDialMath.angleValue(pointer.position.x - size.width / 2f,
                        pointer.position.y - size.height / 2f, range))
                }
            }) {
                val radius = size.minDimension / 2f
                drawCircle(muted, radius * .94f)
                drawCircle(olive, radius * .76f)
                drawArc(ink, 135f, 270f, false, topLeft = Offset(radius * .12f, radius * .12f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f), style = Stroke(width = 1.dp.toPx()))
                for (i in 0..24) {
                    val a = (135.0 + i * 270.0 / 24) * PI / 180.0
                    val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
                    drawLine(ink, center + dir * radius * .82f, center + dir * radius * .94f, if (i % 6 == 0) 2.dp.toPx() else 1.dp.toPx())
                }
                val angle = (135.0 + 270.0 * (snapped - range.start) / (range.endInclusive - range.start)) * PI / 180
                val d = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(ink, center + d * radius * .52f, center + d * radius * .71f, 3.dp.toPx(), StrokeCap.Round)
            }
            Surface(shape = SpatialGeometry.capsule, color = NousColors.Surface) {
                Text(display(value), Modifier.padding(10.dp), style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton({ changeWithFeedback(value - step) }, enabled = value > range.start, modifier = Modifier.heightIn(min = 48.dp)) { Text(lessLabel) }
            OutlinedButton({ changeWithFeedback(value + step) }, enabled = value < range.endInclusive, modifier = Modifier.heightIn(min = 48.dp)) { Text(moreLabel) }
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
                        NousIconButton(NousIcons.More, moreLabel, { overflow = true })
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
    display: (Float) -> String = { it.toString() }) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text(display(value), style = MaterialTheme.typography.labelMedium.copy(fontFamily = NousFonts.Technical))
        }
        Slider(value, onValueChange, valueRange = range, steps = steps, modifier = Modifier.semantics { contentDescription = label })
    }
}
