// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted public reusable primitives. See NOTICE.
package com.nous.designsystem.ui.editor
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.foundation.LocalNousSelectionColors
import com.nous.designsystem.ui.foundation.LocalNousSliderAppearance
import com.nous.designsystem.ui.foundation.resolveTrack
import com.nous.designsystem.ui.foundation.selectionAccent
import com.nous.designsystem.ui.theme.*
import kotlin.math.*

@Composable
fun FeltSlider(value: Float, range: ClosedFloatingPointRange<Float>, ink: Color, modifier: Modifier, key: Any, onChange: (Float) -> Unit) {
    val feel = rememberFeel()
    val accent = selectionAccent(LocalNousSelectionColors.current.adjustment, Candy.Sky)
    val track = LocalNousSliderAppearance.current.resolveTrack(ink.copy(alpha = 0.22f))
    val notch = remember(key) { intArrayOf(Int.MIN_VALUE) }
    Slider(
        value = value,
        onValueChange = { v ->
            val at = Math.round((v - range.start) / (range.endInclusive - range.start).coerceAtLeast(0.0001f) * 40f)
            if (at != notch[0]) {
                if (notch[0] != Int.MIN_VALUE) {
                    val throughZero = range.start < 0f && ((value < 0f) != (v < 0f) || v == 0f)
                    feel(if (throughZero) Feel.Tap else Feel.Tick)
                }
                notch[0] = at
            }
            onChange(v)
        },
        valueRange = range,
        modifier = modifier,
        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = track),
    )
}

/**
 * The straighten dial: a ruler of degrees that slides under a fixed blue needle. A tick is felt at
 * every degree and a firmer one at level; a double tap levels it again.
 */
@Composable
fun StraightenDial(angle: Float, ink: Color, modifier: Modifier, onChange: (Float) -> Unit) {
    val feel = rememberFeel()
    val density = LocalDensity.current.density
    val perDegree = 9f * density
    val adjustment = LocalNousSelectionColors.current.adjustment
    val needle = selectionAccent(adjustment, Candy.Sky)
    val current by rememberUpdatedState(angle)
    Box(
        modifier
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    if (current != 0f) feel(Feel.Tap)
                    onChange(0f)
                })
            }
            .pointerInput(Unit) {
                var raw = 0f
                detectHorizontalDragGestures(
                    onDragStart = { raw = current },
                    onHorizontalDrag = { change, dx ->
                        change.consume()
                        raw = (raw - dx / perDegree).coerceIn(-45f, 45f)
                        val next = if (abs(raw) < 0.6f) 0f else (raw * 10f).roundToInt() / 10f
                        val before = current
                        if (next != before) {
                            if (floor(next) != floor(before)) feel(if (next == 0f || before == 0f) Feel.Tap else Feel.Tick)
                            onChange(next)
                        }
                    },
                )
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val mid = size.height / 2f
            for (deg in -45..45) {
                val x = cx + (deg - angle) * perDegree
                if (x < 0f || x > size.width) continue
                val fade = (1f - abs(x - cx) / cx).coerceIn(0f, 1f)
                val major = deg % 5 == 0
                val h = (if (deg == 0) 22f else if (major) 15f else 8f) * density
                drawLine(
                    (if (deg == 0) adjustment ?: Candy.Lemon else ink).copy(alpha = (if (major) 0.85f else 0.45f) * fade),
                    Offset(x, mid - h / 2f), Offset(x, mid + h / 2f), (if (major) 1.6f else 1.1f) * density, StrokeCap.Round,
                )
            }
            drawLine(needle, Offset(cx, mid - 15f * density), Offset(cx, mid + 15f * density), 3f * density, StrokeCap.Round)
            drawCircle(needle, 3f * density, Offset(cx, mid - 18f * density))
        }
    }
}

/** An icon over its name, lit when in use; a dot when it changes the picture. */
@Composable
fun ToolTab(icon: ImageVector, label: String, selected: Boolean, dot: Boolean = false, onClick: () -> Unit) {
    val choice = LocalNousSelectionColors.current.choice
    val accent = selectionAccent(choice, Candy.Sky)
    val ink = if (choice != null) clear.ink else LocalGlassInk.current
    Column(
        Modifier.width(68.dp).height(62.dp).pressable(onClick, pressedScale = 0.9f).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(34.dp).clip(ChromeCapsule).background(if (selected) accent else Color.Transparent), contentAlignment = Alignment.Center) {
                GlassIcon(icon, null, Modifier.size(19.dp), tint = if (selected) Color.White else ink)
            }
            if (dot && !selected) Box(Modifier.align(Alignment.TopEnd).size(7.dp).clip(CircleShape).background(Candy.Lemon))
        }
        Text(
            label,
            style = ClearType.Label.copy(fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (selected) ink else ink.copy(alpha = 0.62f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/** A capsule to pick, lit when picked. */
@Composable
fun Chip(label: String, on: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    val choice = LocalNousSelectionColors.current.choice
    val accent = selectionAccent(choice, Candy.Sky)
    val ink = if (choice != null) clear.ink else LocalGlassInk.current
    Row(
        Modifier.height(if (choice != null) 48.dp else 38.dp).clip(ChromeCapsule).background(if (on) accent else ink.copy(alpha = 0.08f))
            .pressable(onClick, pressedScale = 0.92f).padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (on) Color.White else ink, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = ClearType.Label.copy(fontSize = 12.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), color = if (on) Color.White else ink, maxLines = 1)
    }
}

/** A round icon button inside a bar. */
@Composable
fun RowScope.RoundTool(icon: ImageVector, label: String, tint: Color = LocalGlassInk.current, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).pressable({ if (enabled) onClick() }, pressedScale = 0.88f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = tint.copy(alpha = if (enabled) 1f else 0.35f), modifier = Modifier.size(19.dp))
    }
}

