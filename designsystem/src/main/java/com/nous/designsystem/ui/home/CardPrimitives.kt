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
import androidx.compose.ui.graphics.luminance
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
import com.nous.designsystem.ui.foundation.LocalNousCardAppearance
import com.nous.designsystem.ui.foundation.LocalNousThemeConfig
import com.nous.designsystem.ui.foundation.cardTone
import com.nous.designsystem.ui.foundation.contextualAppearance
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
    val appearance = LocalNousCardAppearance.current
    val shape = LocalNousThemeConfig.current.shapes.card ?: CardShape
    if (clear.clean) return clip(shape).background(if (appearance.useToneInClean) tone.top else clear.solidPanel)
    val dark = clear.dark
    return clip(shape)
        .drawBehind {
            drawRect(Brush.verticalGradient(listOf(tone.top, tone.bottom)))
            drawCircle(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = (if (dark) 0.10f else 0.32f) * (appearance.lightStrength ?: 1f)), Color.Transparent),
                    Offset(glow.x * size.width, glow.y * size.height), size.maxDimension * 0.75f,
                ),
                radius = size.maxDimension * 0.75f, center = Offset(glow.x * size.width, glow.y * size.height),
            )
            if (tint.alpha > 0f) drawRect(tint)
        }
        .border(1.dp, Brush.verticalGradient(appearance.edge?.let { listOf(it, it) } ?: listOf(Color.White.copy(alpha = if (dark) 0.18f else 0.6f), Color.White.copy(alpha = 0.05f))), shape)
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
    val textRoles = contextualAppearance()
    if (clear.clean) {
        Row(
            modifier.heightIn(min = 64.dp).cardPaint(tone).pressable(onOpen).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(LucideIcons.FolderOpen, null, Modifier.size(20.dp), tint = tone.accent)
            Text(word, style = textRoles.title ?: ClearType.Title, color = tone.ink, modifier = Modifier.weight(1f))
            if (count != null && count > 0) Text(count.toString(), style = textRoles.label ?: ClearType.Label, color = tone.ink)
        }
        return
    }
    Box(modifier.height(height).pressable(onOpen, pressedScale = 0.95f).cardPaint(tone, Offset(0.2f, 1.0f))) {
        Papers(Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp))
        Text(
            word, style = textRoles.title ?: ClearType.SerifWord, color = tone.accent, maxLines = 1,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 10.dp),
        )
        if (count != null && count > 0) {
            Text(
                count.toString(), style = textRoles.label ?: ClearType.Label, color = if (textRoles.label != null) tone.ink else tone.ink.copy(alpha = 0.6f),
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
    val shape = LocalNousThemeConfig.current.shapes.card ?: CardShape
    val textRoles = contextualAppearance()
    Box(modifier.height(height).pressable(onOpen, onLong, pressedScale = 0.95f)) {
        behind.forEachIndexed { i, t ->
            Box(
                Modifier.fillMaxSize().padding(vertical = 6.dp)
                    .graphicsLayer {
                        rotationZ = if (i == 0) 5f else -4f
                        translationX = (if (i == 0) 10 else -6).dp.toPx()
                    }
                    .clip(shape).background(Brush.verticalGradient(listOf(t.top, t.bottom))),
            )
        }
        // the picture and its shade are the layer the chips' glass refracts
        GlassHost(
            Modifier.fillMaxSize().clip(shape),
            paint = {
                Box(Modifier.fillMaxSize().background(Color.White))
                picture()
                // a shade over the top so the title reads on a white page or a bright photo
                Box(Modifier.fillMaxWidth().height(86.dp).background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = if (textRoles.title != null) .72f else .38f), Color.Transparent))))
            },
            opaque = true,
        ) {
            Column(Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp)) {
                Text(title, style = textRoles.title ?: ClearType.Title.copy(fontSize = 17.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = textRoles.label ?: ClearType.Caption, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
            }
            chips()
            Box(Modifier.matchParentSize().border(1.dp, Color.White.copy(alpha = 0.35f), shape))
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


data class ChecklistItem(val id: String, val text: String, val done: Boolean)
data class ChecklistCardData(val title: String, val items: List<ChecklistItem>)
@Composable
fun ListCard(
    note: ChecklistCardData,
    onOpen: () -> Unit,
    onLong: () -> Unit,
    onToggle: (ChecklistItem) -> Unit,
    modifier: Modifier = Modifier,
    /** Where each item's pill lands (the home screen widget lays its tap targets over them). */
    onItemPlaced: ((ChecklistItem, androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    /** How many items show (the desk shows four; a small widget fewer). */
    maxItems: Int = 4,
    emptyLabel: String,
    moreLabel: (Int) -> String,
) {
    val tone = cardTone(LocalNousCardAppearance.current.checklist, clear.tone(Tone.Sage))
    val textRoles = contextualAppearance()
    val shown = note.items.filter { it.text.isNotBlank() }.take(maxItems)
    val more = note.items.count { it.text.isNotBlank() } - shown.size
    // the card's paint is its own layer so the glass pills on it refract the card, not the wallpaper
    GlassHost(
        modifier.pressable(onOpen, onLong, pressedScale = 0.96f),
        paint = { Box(Modifier.fillMaxSize().cardPaint(tone, Offset(0.15f, 0.0f))) },
        opaque = true,
    ) {
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 14.dp)) {
            WordFitText(
                note.title,
                (textRoles.title ?: if (clear.clean) ClearType.Title else ClearType.DotTitle).copy(color = tone.ink.copy(alpha = 0.92f), textAlign = if (textRoles.title != null) TextAlign.Start else TextAlign.Center),
                maxLines = 3,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            )
            Spacer(Modifier.height(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEach { item ->
                    val placed = if (onItemPlaced != null) Modifier.onGloballyPositioned { onItemPlaced(item, it.boundsInRoot()) } else Modifier
                    CheckPill(item, tone, placed) { onToggle(item) }
                }
            }
            if (more > 0) {
                Spacer(Modifier.height(8.dp))
                Text(moreLabel(more), style = textRoles.label ?: ClearType.Caption, color = tone.ink.copy(alpha = 0.6f), modifier = Modifier.padding(start = 10.dp))
            }
            if (shown.isEmpty()) {
                Text(emptyLabel, style = textRoles.label ?: ClearType.Label, color = tone.ink.copy(alpha = 0.6f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun CheckPill(item: ChecklistItem, tone: CardTone, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    val haptics = com.nous.designsystem.ui.glass.LocalHaptics.current
    val dark = clear.dark
    val editorial = LocalNousCardAppearance.current.checklist != null
    val textRoles = contextualAppearance()
    val done = item.done
    // ticked: a deeper wash over the glass (the tone's ink on light cards, shade on dark ones)
    val doneWash = if (editorial) tone.accent else if (dark) Color.Black.copy(alpha = 0.34f) else tone.ink.copy(alpha = 0.58f)
    val wash by animateColorAsState(if (done) doneWash else Color.Transparent, com.nous.designsystem.ui.glass.Fluid.quick(), label = "pill")
    val selectedInk = if (editorial && tone.accent.luminance() > .179f) Color.Black else Color.White
    val ink by animateColorAsState(if (done) selectedInk else tone.ink, com.nous.designsystem.ui.glass.Fluid.quick(), label = "pillInk")
    val tick by animateFloatAsState(if (done) 1f else 0f, com.nous.designsystem.ui.glass.Fluid.quick(), label = "tick")
    GlassChip(
        onClick = { haptics?.play(if (done) com.nous.designsystem.ui.glass.Feel.ToggleOff else com.nous.designsystem.ui.glass.Feel.ToggleOn); onToggle() },
        modifier = Modifier.fillMaxWidth().then(modifier),
        height = if (editorial) 48.dp else 40.dp,
        fill = { wash },
        contentPadding = PaddingValues(start = 8.dp, end = 12.dp),
        horizontalArrangement = Arrangement.Start,
        tap = null,
        ink = ink,
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(24.dp).border(1.6.dp, ink.copy(alpha = 0.75f * (1f - tick)), CircleShape))
            Box(
                Modifier.size(24.dp).graphicsLayer { scaleX = tick; scaleY = tick }.clip(CircleShape).background(selectedInk),
                contentAlignment = Alignment.Center,
            ) { Icon(LucideIcons.Check, null, tint = if (editorial) tone.accent else if (dark) tone.bottom else tone.ink, modifier = Modifier.size(14.dp)) }
        }
        Spacer(Modifier.width(10.dp))
        Text(item.text, style = textRoles.body ?: ClearType.Body.copy(fontSize = 14.5.sp), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NoteCard(
    title: String,
    body: String,
    date: String,
    image: (@Composable () -> Unit)? = null,
    onOpen: () -> Unit,
    onLong: () -> Unit,
    modifier: Modifier = Modifier,
    /** Laid out at a fixed size (a home screen widget): the body takes only the lines that fit above the date. */
    fitHeight: Boolean = false,
) {
    val tone = cardTone(LocalNousCardAppearance.current.note, clear.tone(Tone.Paper))
    val textRoles = contextualAppearance()
    // at night, over a picture of the user's own, the card is smoked glass: its pale title blue sits on
    // a dark face, not on pale glass; on the app's own wallpapers the card is as it was
    val smoked = clear.dark && com.nous.designsystem.ui.glass.GlassSettings.wallpaper == com.nous.designsystem.ui.glass.Wallpaper.Custom
    val tint = if (smoked && LocalNousCardAppearance.current.note == null) Color(0xFF0B0F1A).copy(alpha = 0.34f) else Color.Transparent
    Column(
        modifier.heightIn(min = 156.dp).pressable(onOpen, onLong, pressedScale = 0.96f).cardPaint(tone, Offset(0.1f, 0.0f), tint).padding(18.dp),
    ) {
        WordFitText(title, (textRoles.title ?: if (clear.clean) ClearType.Title else ClearType.CardTitle).copy(color = tone.accent), maxLines = 4)
        if (body.isNotBlank() && title.length < 40) {
            Spacer(Modifier.height(8.dp))
            Text(body, style = textRoles.body ?: ClearType.Label, color = if (textRoles.body != null) tone.ink else tone.ink.copy(alpha = 0.82f), maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = if (fitHeight) Modifier.weight(1f, fill = false) else Modifier)
        }
        image?.let { drawImage ->
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(86.dp).clip(RoundedRectangle(16.dp))) { drawImage() }
        }
        Spacer(Modifier.height(12.dp).weight(1f, fill = false))
        Text(date, style = textRoles.label ?: ClearType.Caption.copy(fontSize = 12.sp), color = tone.ink.copy(alpha = 0.75f), modifier = Modifier.align(Alignment.End))
    }
}

@Composable
fun VoiceCard(title: String, durationLabel: String?, levels: List<Float>, playing: Boolean, progress: () -> Float, onPlay: () -> Unit, onLong: () -> Unit, modifier: Modifier = Modifier) {
    val appearance = LocalNousCardAppearance.current
    val tone = cardTone(appearance.voice, if (clear.clean) clear.tone(Tone.Paper) else VoiceTone)
    val textRoles = contextualAppearance()
    if (appearance.voice != null) {
        val bars = remember(levels) { voiceBars(levels) }
        Column(
            modifier.heightIn(min = 116.dp).pressable(onPlay, onLong, pressedScale = 0.96f)
                .cardPaint(tone).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PlayMark(playing, Modifier.size(16.dp), tone.ink)
                Spacer(Modifier.width(10.dp))
                Text(title, style = textRoles.title ?: ClearType.Title, color = tone.ink,
                    modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (durationLabel != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(durationLabel, style = (textRoles.label ?: ClearType.Caption).copy(fontFeatureSettings = "tnum"), color = tone.ink)
                }
            }
            Waveform(bars, { if (playing) progress() else -1f }, Modifier.fillMaxWidth().height(38.dp), color = tone.accent)
        }
        return
    }
    Box(
        modifier.height(92.dp).pressable(onPlay, onLong, pressedScale = 0.96f).voicePaint(tone),
    ) {
        Row(
            Modifier.align(Alignment.TopStart).fillMaxWidth().padding(start = 16.dp, end = 14.dp, top = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayMark(playing, Modifier.size(13.dp), tone.ink)
            Spacer(Modifier.width(8.dp))
            Text(
                title, style = textRoles.title ?: ClearType.Label.copy(fontSize = 12.sp, lineHeight = 14.sp), color = tone.ink.copy(alpha = 0.95f),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            if (durationLabel != null) {
                Text(durationLabel, style = (textRoles.label ?: ClearType.Caption).copy(fontFeatureSettings = "tnum"), color = tone.ink.copy(alpha = 0.78f))
            }
        }
        val bars = remember(levels) { voiceBars(levels) }
        val p = { if (playing) progress() else -1f }
        // the mock's waveform: under half the card's width, centred a little below the middle
        Box(Modifier.align(Alignment.Center).padding(top = 14.dp).fillMaxWidth(0.46f).height(46.dp)) {
            // the glow: the same bars, blurred, behind the crisp ones (a still layer: it's cached)
            if (!clear.clean) Waveform(bars, p, Modifier.matchParentSize().blur(9.dp, BlurredEdgeTreatment.Unbounded).graphicsLayer { alpha = 0.9f })
            Waveform(bars, p, Modifier.matchParentSize(), color = tone.accent)
        }
    }
}

/** The voice card's own periwinkle (the mock's: bluer on the left, lighter to the right). */
private val VoiceTone = CardTone(Color(0xFFA3AAF0), Color(0xFFC2C5F7), Color.White, Color.White)

@Composable
private fun Modifier.voicePaint(tone: CardTone): Modifier {
    if (clear.clean) return clip(CardShape).background(clear.solidPanel)
    val dark = clear.dark
    return clip(CardShape)
        .drawBehind {
            // at night the periwinkle becomes a vivid violet: darkening it only muddied it
            val top = if (dark) Color(0xFF6258E6) else tone.top
            val bottom = if (dark) Color(0xFF8B74F2) else tone.bottom
            drawRect(Brush.linearGradient(listOf(top, bottom), Offset.Zero, Offset(size.width, size.height * 0.6f)))
            drawCircle(
                Brush.radialGradient(listOf(Color.White.copy(alpha = if (dark) 0.08f else 0.22f), Color.Transparent), Offset(size.width * 0.5f, size.height * 0.62f), size.minDimension * 0.9f),
                radius = size.minDimension * 0.9f, center = Offset(size.width * 0.5f, size.height * 0.62f),
            )
        }
        .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.18f else 0.55f), Color.White.copy(alpha = 0.06f))), CardShape)
}

/** A rounded play triangle (or two pause bars), in white. */
@Composable
private fun PlayMark(playing: Boolean, modifier: Modifier, color: Color) {
    Canvas(modifier) {
        if (playing) {
            val w = size.width * 0.3f
            drawRoundRect(color, Offset(size.width * 0.1f, 0f), Size(w, size.height), CornerRadius(w / 2f))
            drawRoundRect(color, Offset(size.width * 0.6f, 0f), Size(w, size.height), CornerRadius(w / 2f))
        } else {
            val path = Path().apply {
                moveTo(size.width * 0.12f, size.height * 0.05f)
                lineTo(size.width * 0.95f, size.height * 0.5f)
                lineTo(size.width * 0.12f, size.height * 0.95f)
                close()
            }
            drawPath(path, color)
            drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.width * 0.16f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }
}

