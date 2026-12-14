// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted generic card primitives. See NOTICE.
package com.nous.designsystem.ui.home

import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.R
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.GlassChip
import com.nous.designsystem.ui.glass.GlassHost
import com.nous.designsystem.ui.glass.GlassMotion
import com.nous.designsystem.ui.glass.pressable
import com.nous.designsystem.ui.theme.CardTone
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.Tone
import com.nous.designsystem.ui.theme.clear
import com.nous.designsystem.ui.glass.Capsule
import com.nous.designsystem.ui.glass.RoundedRectangle
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The corner every desk card shares: big and continuous, like the mock's. */
val CardShape = RoundedRectangle(30.dp)

/**
 * A desk card's paint: its tone's gradient, a soft light in one corner, a lit rim, and [tint] over all
 * of it (a smoked face, so pale ink and a pale accent still read on it).
 */
@Composable
fun Modifier.cardPaint(tone: CardTone, glow: Offset = Offset(0.85f, 0.05f), tint: Color = Color.Transparent): Modifier {
    if (clear.clean) return clip(CardShape).background(clear.solidPanel)
    val dark = clear.dark
    return clip(CardShape)
        .drawBehind {
            drawRect(Brush.verticalGradient(listOf(tone.top, tone.bottom)))
            drawCircle(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = if (dark) 0.10f else 0.32f), Color.Transparent),
                    Offset(glow.x * size.width, glow.y * size.height), size.maxDimension * 0.75f,
                ),
                radius = size.maxDimension * 0.75f, center = Offset(glow.x * size.width, glow.y * size.height),
            )
            if (tint.alpha > 0f) drawRect(tint)
        }
        .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.18f else 0.6f), Color.White.copy(alpha = 0.05f))), CardShape)
}

/**
 * Cards rise into place one after another when the desk first shows ([active]), on the eased curve
 * (no overshoot); cards that come into view later, while scrolling, are simply there (nothing
 * animates under a moving finger).
 */
@Composable
fun Modifier.riseIn(index: Int, active: Boolean = true): Modifier {
    val p = remember { Animatable(if (active) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (p.value >= 1f) return@LaunchedEffect
        kotlinx.coroutines.delay(35L * index.coerceAtMost(8))
        p.animateTo(1f, androidx.compose.animation.core.tween(520, easing = com.nous.designsystem.ui.glass.Fluid.Ease))
    }
    return graphicsLayer {
        translationY = (1f - p.value) * 28.dp.toPx()
        alpha = p.value.coerceIn(0f, 1f)
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/** "1 Jun 2026". */
fun shortDate(t: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(t))

// ---- To-do list ----------------------------------------------------------------------------------


@Composable
fun WordFitText(text: String, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier, maxLines: Int = 2, minScale: Float = 0.5f) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val room = constraints.maxWidth
        val scale = remember(text, style, room) {
            val widest = text.split(' ', '\n').filter { it.isNotBlank() }
                .maxOfOrNull { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width } ?: 0
            if (widest <= room || widest == 0) 1f else (room.toFloat() / widest * 0.98f).coerceAtLeast(minScale)
        }
        Text(
            text, style = style.copy(fontSize = style.fontSize * scale, lineHeight = style.lineHeight * scale),
            maxLines = maxLines, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
        )
    }
}

fun voiceBars(levels: List<Float>, count: Int = 15): List<Float> {
    val texture = floatArrayOf(0.94f, 1f, 0.9f, 1f, 0.96f, 1f, 0.92f)
    val bell = List(count) { i ->
        val x = (i + 0.5f) / count
        (0.26f + 0.74f * kotlin.math.sin(Math.PI.toFloat() * x).let { kotlin.math.sqrt(it) }) * texture[i % texture.size]
    }
    if (levels.isEmpty()) return bell
    return List(count) { i ->
        val from = i * levels.size / count
        val to = ((i + 1) * levels.size / count).coerceAtLeast(from + 1).coerceAtMost(levels.size)
        val v = levels.subList(from.coerceAtMost(levels.size - 1), to).average().toFloat()
        (bell[i] * (0.78f + 0.22f * v.coerceIn(0f, 1f))).coerceIn(0.2f, 1f)
    }
}

/** Mirrored rounded bars: [levels] 0..1; with [progress] in 0..1 the bars past it are dimmed. */
@Composable
fun Waveform(levels: List<Float>, progress: Float, modifier: Modifier, color: Color = Color.White) = Waveform(levels, { progress }, modifier, color)

/** [Waveform] whose progress is read only while drawing. */
@Composable
fun Waveform(levels: List<Float>, progress: () -> Float, modifier: Modifier, color: Color = Color.White) {
    Canvas(modifier) {
        val bars = levels.ifEmpty { List(15) { 0.4f } }
        val progress = progress()
        // dense, as the mock's: the gaps a third of a bar
        val gap = size.width / bars.size * 0.26f
        val w = ((size.width - gap * (bars.size - 1)) / bars.size).coerceAtLeast(1.5f)
        bars.forEachIndexed { i, v ->
            val h = (size.height * v).coerceAtLeast(w)
            val x = i * (w + gap)
            val lit = progress < 0f || (i + 0.5f) / bars.size <= progress
            drawRoundRect(
                color.copy(alpha = if (lit) 1f else 0.45f),
                topLeft = Offset(x, (size.height - h) / 2f), size = Size(w, h), cornerRadius = CornerRadius(w / 2f, w / 2f),
            )
        }
    }
}

// ---- Collections ---------------------------------------------------------------------------------

/** A collection ("Files", "Pdf"): its word set big in serif, and two papers fanned in the corner. */
@Composable
fun CollectionCard(word: String, tone: CardTone, onOpen: () -> Unit, modifier: Modifier = Modifier, height: Dp = 150.dp, count: Int? = null) {
    if (clear.clean) {
        Row(
            modifier.heightIn(min = 64.dp).cardPaint(tone).pressable(onOpen).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(LucideIcons.FolderOpen, null, Modifier.size(20.dp), tint = tone.accent)
            Text(word, style = ClearType.Title, color = tone.ink, modifier = Modifier.weight(1f))
            if (count != null && count > 0) Text(count.toString(), style = ClearType.Label, color = tone.ink)
        }
        return
    }
    Box(modifier.height(height).pressable(onOpen, pressedScale = 0.95f).cardPaint(tone, Offset(0.2f, 1.0f))) {
        Papers(Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp))
        Text(
            word, style = ClearType.SerifWord, color = tone.accent, maxLines = 1,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 10.dp),
        )
        if (count != null && count > 0) {
            Text(
                count.toString(), style = ClearType.Label, color = tone.ink.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
            )
        }
    }
}

/** Two sheets of paper with grey lines, one turned each way. */
@Composable
private fun Papers(modifier: Modifier) {
    Box(modifier.size(84.dp, 64.dp)) {
        Paper(Modifier.align(Alignment.CenterStart).rotate(-10f))
        Paper(Modifier.align(Alignment.CenterEnd).offset(y = 4.dp).rotate(7f))
    }
}

@Composable
private fun Paper(modifier: Modifier) {
    Column(
        modifier.size(46.dp, 56.dp)
            .graphicsLayer { shadowElevation = 6.dp.toPx(); shape = RoundedRectangle(8.dp); clip = true }
            .background(Color.White).padding(horizontal = 8.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(5) { k -> Box(Modifier.fillMaxWidth(if (k == 4) 0.6f else 1f).height(2.5.dp).clip(Capsule).background(Color(0xFF17141F).copy(alpha = 0.16f))) }
    }
}

// ---- Stacks of papers or pictures ------------------------------------------------------------------

/**
 * A stack: the newest document's first page (or a picture) filling the card, two tinted cards
 * peeking out behind it at angles, a title over the top, and glass chips along the bottom.
 */
@Composable
fun StackCard(
    title: String,
    subtitle: String?,
    behind: List<CardTone>,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 214.dp,
    onLong: (() -> Unit)? = null,
    chips: @Composable BoxScope.() -> Unit = {},
    picture: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.height(height).pressable(onOpen, onLong, pressedScale = 0.95f)) {
        behind.forEachIndexed { i, t ->
            Box(
                Modifier.fillMaxSize().padding(vertical = 6.dp)
                    .graphicsLayer {
                        rotationZ = if (i == 0) 5f else -4f
                        translationX = (if (i == 0) 10 else -6).dp.toPx()
                    }
                    .clip(CardShape).background(Brush.verticalGradient(listOf(t.top, t.bottom))),
            )
        }
        // the picture and its shade are the layer the chips' glass refracts
        GlassHost(
            Modifier.fillMaxSize().clip(CardShape),
            paint = {
                Box(Modifier.fillMaxSize().background(Color.White))
                picture()
                // a shade over the top so the title reads on a white page or a bright photo
                Box(Modifier.fillMaxWidth().height(86.dp).background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.38f), Color.Transparent))))
            },
            opaque = true,
        ) {
            Column(Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp)) {
                Text(title, style = ClearType.Title.copy(fontSize = 17.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = ClearType.Caption, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
            }
            chips()
            Box(Modifier.matchParentSize().border(1.dp, Color.White.copy(alpha = 0.35f), CardShape))
        }
    }
}

/**
 * A liquid glass chip on a picture or card: "+5", or an icon and a word. The same glass as the Back
 * and menu buttons (follows Settings ▸ liquid glass and motion), with white ink for the photo behind.
 */
@Composable
fun PhotoChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, style: androidx.compose.ui.text.TextStyle = ClearType.Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)) {
    // white over a photo; with Adaptive luminance, dark wherever the glass turns light
    val ink = com.nous.designsystem.ui.glass.rememberGlassInk(Color.White)
    GlassChip(
        onClick = onClick, modifier = modifier.then(ink.modifier), height = 34.dp, contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), ink = ink.color,
    ) {
        if (icon != null) Icon(icon, null, tint = ink.color, modifier = Modifier.size(15.dp))
        Text(text, style = style, color = ink.color, maxLines = 1)
    }
}

@Composable
fun FourDots(color: Color, modifier: Modifier = Modifier) {
    // unspecified: the ink of the glass button it sits on
    val glassInk = com.nous.designsystem.ui.glass.LocalGlassInk.current
    val ink = when {
        color != Color.Unspecified -> color
        glassInk != Color.Unspecified -> glassInk
        else -> clear.ink
    }
    Canvas(modifier.size(16.dp)) {
        val r = 2.dp.toPx()
        val d = 4.2.dp.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        for (dx in listOf(-d, d)) for (dy in listOf(-d, d)) drawCircle(ink, r, c + Offset(dx, dy))
    }
}

/** A plus drawn with round ends (the create button's). */
@Composable
fun PlusGlyph(color: Color, modifier: Modifier = Modifier, stroke: Dp = 2.6.dp) {
    Canvas(modifier) {
        val s = stroke.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        val h = size.minDimension / 2f
        drawLine(color, Offset(c.x - h, c.y), Offset(c.x + h, c.y), s, StrokeCap.Round)
        drawLine(color, Offset(c.x, c.y - h), Offset(c.x, c.y + h), s, StrokeCap.Round)
    }
}

/** A tick drawn as a path (for places that animate it). */
fun tickPath(size: Size): Path = Path().apply {
    moveTo(size.width * 0.22f, size.height * 0.52f)
    lineTo(size.width * 0.42f, size.height * 0.72f)
    lineTo(size.width * 0.78f, size.height * 0.3f)
}

