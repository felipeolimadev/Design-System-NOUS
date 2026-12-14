package com.felipeserver.nous.designsystem.spatial

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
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
/** R124 neutral crown. Keep text and index distinguishable without a painted arc.
 * The accent is preferred only when it meets the functional contrast floor. */
internal data class NousDialCrownFinish(
    val index: Color, val tick: Color, val light: Color, val shade: Color,
)

internal fun resolveNousDialCrownFinish(palette: NousPalette): NousDialCrownFinish {
    val base = palette.surface
    val index = listOf(palette.olive, palette.ink, Color.Black, Color.White)
        .first { SpatialFinishPolicy.contrast(it, base) >= 3f }
    // The ticks sit outside the well, over the surrounding paper.
    val tickCandidates = listOf(palette.secondary, palette.ink, Color.Black, Color.White)
    val tick = tickCandidates.firstOrNull {
        minOf(SpatialFinishPolicy.contrast(it, palette.canvas),
            SpatialFinishPolicy.contrast(it, palette.surface)) >= 3f
    } ?: tickCandidates.maxBy {
        minOf(SpatialFinishPolicy.contrast(it, palette.canvas),
            SpatialFinishPolicy.contrast(it, palette.surface))
    }
    fun tone(tint: Color, strength: Float): Color {
        val proposed = nousStudyTint(base, palette.ink, tint, strength)
        return if (SpatialFinishPolicy.contrast(index, proposed) >= 3f &&
            (proposed.luminance() > index.luminance()) == (base.luminance() > index.luminance()))
            proposed else base
    }
    return NousDialCrownFinish(index, tick, tone(Color.White, .12f), tone(Color.Black, .14f))
}

/** Drag on the dial, or use accessible slider/step buttons. Caller owns value. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpatialPrecisionDial(value: Float, onValueChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float>,
    step: Float, label: String, lessLabel: String, moreLabel: String, modifier: Modifier = Modifier,
    display: (Float) -> String = { it.toString() }) {
    require(value.isFinite() && value in range)
    val palette = NousColors.current
    val ink = palette.ink
    val olive = palette.olive
    val rim = palette.border
    val face = palette.surface
    val indexColor = if (SpatialFinishPolicy.contrast(palette.canvas, olive) >= 3f) palette.canvas else ink
    val ring = palette.muted
    val relief = LocalNousInstrumentReliefStudy.current
    val quietCrown = LocalNousDialCrownStudy.current
    var engaged by remember { mutableStateOf(false) }
    val contact = nousInstrumentContact((relief || quietCrown) && engaged, relief || quietCrown)
    val quietFinish = remember(palette) { resolveNousDialCrownFinish(palette) }
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onValueChange)
    val haptic = rememberNousHaptics()
    val confirmed = LocalNousAcceptedHapticStudy.current
    val gate = if (confirmed) rememberNousPulseGate(value, true, haptic) else null
    val changeWithFeedback: (Float) -> Unit = { next ->
        val v = SpatialDialMath.snap(next, range, step)
        if (v != current) {
            if (gate != null) gate.propose(current, v, NousHaptic.Selection, step = true)
            change(v)
            if (gate == null) haptic(NousHaptic.Selection)
        }
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.semantics { hideFromAccessibility() }, style = MaterialTheme.typography.labelMedium)
        Box(Modifier.size(148.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().semantics {
                contentDescription = label
                stateDescription = display(value)
                progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                setProgress { if (it.isFinite()) { changeWithFeedback(it); true } else false }
            }.pointerInput(range, step, gate) {
                detectDragGestures(
                    onDragStart = { engaged = true },
                    onDragEnd = { engaged = false },
                    onDragCancel = { engaged = false; gate?.cancel() },
                ) { pointer, _ ->
                    pointer.consume()
                    val x = pointer.position.x - size.width / 2f
                    val y = pointer.position.y - size.height / 2f
                    // The center and the four corners are outside the instrument.
                    val span = minOf(size.width, size.height)
                    if (hypot(x, y) in span * .14f..span * .5f) {
                        changeWithFeedback(SpatialDialMath.angleValue(x, y, range))
                    }
                }
            }.drawWithCache {
                val radius = size.minDimension / 2f
                val pivot = Offset(size.width / 2, size.height / 2)
                val ringBrush = Brush.verticalGradient(listOf(ring, rim))
                val faceBrush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = .12f).compositeOver(olive),
                        olive, Color.Black.copy(alpha = .18f).compositeOver(olive)),
                    center = pivot - Offset(radius * .28f, radius * .32f),
                    radius = radius * 1.35f,
                )
                // Light is fixed in screen coordinates; only the needle follows the value.
                val cavityBrush = Brush.verticalGradient(
                    0f to nousInstrumentTone(ring, ink, Color.Black, .20f),
                    .48f to ring,
                    1f to nousInstrumentTone(ring, ink, Color.White, .10f))
                val crownLight = nousInstrumentTone(olive, indexColor, Color.White, .19f)
                val crownShade = nousInstrumentTone(olive, indexColor, Color.Black, .18f)
                val crown = Brush.radialGradient(0f to crownLight, .5f to olive, 1f to crownShade,
                    center = pivot - Offset(radius * .32f, radius * .38f), radius = radius * 1.42f)
                val crownContact = Brush.radialGradient(0f to olive, .5f to olive, 1f to crownShade,
                    center = pivot - Offset(radius * .32f, radius * .38f), radius = radius * 1.42f)
                // R124: a single opaque crown with a narrow recessed seam.
                // No progress arc, outer outline or rotating illumination.
                val quietWell = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = .24f).compositeOver(ring),
                    .50f to ring,
                    1f to Color.White.copy(alpha = .12f).compositeOver(ring))
                val quietBody = Brush.radialGradient(
                    0f to quietFinish.light, .48f to face, 1f to quietFinish.shade,
                    center = pivot - Offset(radius * .30f, radius * .36f), radius = radius * 1.52f)
                val quietContact = Brush.radialGradient(
                    0f to face, .48f to face, 1f to quietFinish.shade,
                    center = pivot - Offset(radius * .30f, radius * .36f), radius = radius * 1.52f)
                val quietTicks = (0..8).map { i ->
                    val angle = (135.0 + i * 270.0 / 8) * PI / 180.0
                    Offset(cos(angle).toFloat(), sin(angle).toFloat())
                }
                val fineStroke = Stroke(1.dp.toPx())
                val progressStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                val indexStroke = 4.dp.toPx()
                val ticks = (0..24).map { index ->
                    val angle = (135.0 + index * 270.0 / 24) * PI / 180.0
                    Offset(cos(angle).toFloat(), sin(angle).toFloat())
                }
                onDrawBehind {
                    val fraction = (SpatialDialMath.snap(current, range, step) - range.start) /
                        (range.endInclusive - range.start)
                    val angle = (135.0 + 270.0 * fraction) * PI / 180
                    val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                    if (quietCrown) {
                        drawCircle(quietWell, radius * .90f)
                        drawCircle(quietBody, radius * .855f)
                        val at = contact.value.coerceIn(0f, 1f)
                        if (at > 0f) drawCircle(quietContact, radius * .855f, alpha = at)
                        quietTicks.forEachIndexed { i, tickDirection ->
                            val major = i % 2 == 0
                            drawLine(quietFinish.tick,
                                pivot + tickDirection * radius * (if (major) .926f else .954f),
                                pivot + tickDirection * radius * .985f,
                                if (major) 1.5.dp.toPx() else 1.dp.toPx(), StrokeCap.Round)
                        }
                        // Short radial index, the sole changing visual signal.
                        drawLine(quietFinish.index, pivot + direction * radius * .68f,
                            pivot + direction * radius * .815f, 3.dp.toPx(), StrokeCap.Round)
                        return@onDrawBehind
                    }
                    drawCircle(if (relief) cavityBrush else ringBrush, radius * .97f)
                    drawCircle(rim, radius * .96f, style = fineStroke)
                    drawCircle(face, radius * .80f)
                    if (relief) {
                        drawCircle(crown, radius * .75f)
                        val at = contact.value.coerceIn(0f, 1f)
                        if (at > 0f) drawCircle(crownContact, radius * .75f, alpha = at)
                    } else drawCircle(faceBrush, radius * .75f)
                    drawCircle(Color.Black.copy(alpha = .18f), radius * .75f, style = fineStroke)
                    drawArc(ink, 135f, 270f * fraction, false,
                        topLeft = Offset(radius * .04f, radius * .04f),
                        size = androidx.compose.ui.geometry.Size(radius * 1.92f, radius * 1.92f),
                        style = progressStroke)
                    drawArc(ink, 135f, 270f, false, topLeft = Offset(radius * .12f, radius * .12f),
                        size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f),
                        style = fineStroke)
                    ticks.forEachIndexed { index, direction ->
                        drawLine(ink, pivot + direction * radius * .82f, pivot + direction * radius * .94f,
                            if (index % 6 == 0) progressStroke.width else fineStroke.width)
                    }
                    drawLine(indexColor, pivot + direction * radius * .52f, pivot + direction * radius * .70f,
                        indexStroke, StrokeCap.Round)
                }
            })
            if (quietCrown) {
                Text(display(value), Modifier.widthIn(max = 96.dp)
                    .semantics { hideFromAccessibility() },
                    color = ink, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
            } else Surface(shape = SpatialGeometry.capsule, color = NousColors.Surface, contentColor = ink,
                border = androidx.compose.foundation.BorderStroke(1.dp, rim), shadowElevation = 2.dp) {
                Text(display(value), Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    .semantics { hideFromAccessibility() },
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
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
