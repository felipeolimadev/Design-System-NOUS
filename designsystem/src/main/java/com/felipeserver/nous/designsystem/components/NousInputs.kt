package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import com.felipeserver.nous.designsystem.spatial.SpatialMotionPhase
import com.felipeserver.nous.designsystem.spatial.spatialMotionSpec

/** Enabled fields need a functional outline; disabled and decorative roles remain separate. */
internal fun nousUnfocusedFieldBorder(palette: NousPalette, forced: Boolean): Color =
    if (forced) palette.olive else palette.secondary

@Composable
internal fun nousFieldColors(): TextFieldColors {
    val p=NousColors.current
    val status=NousSemantic.status(NousStatus.Error)
    val forced=LocalNousSpecimenState.current=="Focused"
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor=p.surface, unfocusedContainerColor=p.surface,
        disabledContainerColor=p.muted, errorContainerColor=p.surface,
        focusedBorderColor=p.olive, unfocusedBorderColor=nousUnfocusedFieldBorder(p, forced),
        disabledBorderColor=p.border,errorBorderColor=status.foreground,
        focusedLabelColor=p.olive,unfocusedLabelColor=p.secondary,
        disabledLabelColor=p.secondary,errorLabelColor=status.foreground,
        disabledTextColor=p.secondary,errorSupportingTextColor=status.foreground
    )
}
@Composable
fun NousTextField(value: String, onValueChange: (String) -> Unit, label: String,
                  modifier: Modifier = Modifier, enabled: Boolean = true, isError: Boolean = false,
                  supportingText: String? = null, singleLine: Boolean = true) {
    OutlinedTextField(value, onValueChange, modifier, enabled = enabled, label = { Text(label) },
        isError = isError, singleLine = singleLine, shape = NousShapes.control,colors=nousFieldColors(),
        supportingText = supportingText?.let { message -> { Text(message) } })
}
@Composable
fun NousSearchBar(query: String, onQueryChange: (String) -> Unit, label: String,
    clearLabel: String, modifier: Modifier = Modifier) {
    val palette = NousColors.current
    val shape = NousShapes.control
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val focusFrame = if (focused) Modifier.nousFocusIndicator(shape, outside = true) else Modifier
    val paperRecess = remember(palette) {
        Brush.verticalGradient(
            0f to palette.ink.copy(alpha = .07f).compositeOver(palette.muted),
            .35f to palette.muted,
            .8f to palette.muted,
            1f to palette.canvas.copy(alpha = .4f).compositeOver(palette.muted),
        )
    }
    val clear: (@Composable () -> Unit)? = if (query.isNotEmpty()) {
        { NousIconButton(NousIcons.Close, clearLabel, { onQueryChange("") }) }
    } else null
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth().then(focusFrame)
            .background(paperRecess, shape)
            .border(1.dp, if (focused) palette.olive else palette.secondary, shape),
        label = { Text(label) },
        leadingIcon = { Icon(NousIcons.Search, null) },
        trailingIcon = clear,
        singleLine = true,
        shape = shape,
        interactionSource = source,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = palette.ink,
            unfocusedTextColor = palette.ink,
            focusedLabelColor = palette.ink,
            unfocusedLabelColor = palette.secondary,
            focusedLeadingIconColor = palette.ink,
            unfocusedLeadingIconColor = palette.secondary,
            cursorColor = palette.ink,
        ),
    )
}
@Composable
internal fun NousSwitchTrack(checked: Boolean, enabled: Boolean, source: MutableInteractionSource,
    tactile: Boolean = false) {
    val p = NousColors.current
    val reduced = LocalReduceMotion.current
    val focused by source.collectIsFocusedAsState()
    val contact = nousContactProgress(source, enabled)
    val focusFrame = if (enabled && focused) Modifier.nousFocusIndicator(CircleShape, outside = true) else Modifier
    val defaultDuration = 180
    val width = 54.dp
    val height = 32.dp
    val thumbSize = 26.dp
    val inset = (height - thumbSize) / 2
    val travel = width - thumbSize - inset * 2
    val position = animateDpAsState(
        if (checked) inset + travel else inset,
        animationSpec = if (tactile) spatialMotionSpec(SpatialMotionPhase.Feedback)
            else if (reduced) snap() else tween(defaultDuration),
        label = "NOUS switch detent"
    )
    val progress = remember(position, inset, travel) {
        derivedStateOf { ((position.value - inset) / travel).coerceIn(0f, 1f) }
    }
    val paint = remember(p, enabled, tactile) { NousSwitchMotionPaint(p, enabled, tactile) }
    val relief = enabled && LocalNousSwitchReliefStudy.current
    val reliefTones = remember(paint, progress) {
        derivedStateOf { paint.relief(progress.value) }
    }
    val checkInk by remember(paint, progress) { derivedStateOf { paint.mark(progress.value, checked = true) } }
    val ringInk by remember(paint, progress) { derivedStateOf { paint.mark(progress.value, checked = false) } }

    Box(Modifier.size(width, height).then(focusFrame)
        .drawWithCache {
            val outline = CircleShape.createOutline(size, layoutDirection, this)
            val movingLight = Brush.verticalGradient(listOf(paint.shade, Color.Transparent))
            fun restingLight(position: Float): Brush {
                val pigment = paint.track(position)
                return Brush.verticalGradient(listOf(paint.shade.compositeOver(pigment), pigment))
            }
            val offLight = restingLight(0f)
            val onLight = restingLight(1f)
            onDrawBehind {
                val at = progress.value
                when {
                    relief -> {
                        val tones = reliefTones.value
                        drawOutline(outline, Brush.verticalGradient(
                            0f to tones.trackTop, .26f to tones.track,
                            .72f to tones.track, 1f to tones.trackBottom))
                    }
                    at == 0f -> drawOutline(outline, offLight)
                    at == 1f -> drawOutline(outline, onLight)
                    else -> {
                        drawOutline(outline, paint.track(at))
                        drawOutline(outline, movingLight)
                    }
                }
            }
        }
        .border(1.dp, if (enabled) p.secondary else p.border, CircleShape)) {
        // CenterStart and offset(x) are both logical: do not negate x in RTL.
        Box(Modifier.align(Alignment.CenterStart)
            .offset { IntOffset(position.value.roundToPx(), 0) }.size(thumbSize)
            .shadow(if (!enabled) 0.dp else if (relief) (2f - contact.value.coerceIn(0f, 1f)).dp else 2.dp,
                CircleShape, clip = false)
            .drawWithCache {
                val outline = CircleShape.createOutline(size, layoutDirection, this)
                val restingEdge = Stroke(1.dp.toPx())
                val movingEdge = Stroke(1.25f)
                val radius = size.minDimension / 2
                onDrawBehind {
                    val at = progress.value
                    val face = paint.face(at)
                    if (relief) {
                        val tones = reliefTones.value
                        drawOutline(outline, Brush.radialGradient(
                            0f to tones.diskLight, .48f to face, 1f to tones.diskShade,
                            center = Offset(size.width * .32f, size.height * .24f),
                            radius = radius * 1.65f))
                    } else drawOutline(outline, face)
                    paint.edge(at, face)?.let {
                        val stroke = if (at == 0f || at == 1f) restingEdge else movingEdge
                        drawCircle(it, radius = (radius - stroke.width / 2).coerceAtLeast(0f), style = stroke)
                    }
                }
            }
            .clip(CircleShape)
            .nousContactFace(CircleShape, if (checked) checkInk else ringInk, contact),
            contentAlignment = Alignment.Center) {
            Icon(NousSymbols.Check, null, Modifier.size(16.dp).graphicsLayer {
                alpha = nousSwitchGlyphAlpha(progress.value, checkedGlyph = true)
            }, tint = checkInk)
            Box(Modifier.size(if (tactile) 9.dp else 8.dp).graphicsLayer {
                alpha = nousSwitchGlyphAlpha(progress.value, checkedGlyph = false)
            }.border(1.dp, ringInk, CircleShape))
        }
    }
}
/** Read the signal from the physical detent. The two marks never overlap. */
internal fun nousSwitchGlyphAlpha(position: Float, checkedGlyph: Boolean): Float =
    if (checkedGlyph) ((position - .52f) / (.75f - .52f)).coerceIn(0f, 1f)
    else ((.48f - position) / (.48f - .25f)).coerceIn(0f, 1f)

/** Candidate colors remain opaque and preserve the baseline contrast floor.
 * Reject the entire extra shading where an existing edge is needed.
 * This avoids interpolating through a foreground's luminance. */
internal data class NousSwitchReliefTones(
    val track: Color, val trackTop: Color, val trackBottom: Color,
    val diskLight: Color, val diskShade: Color
)

internal fun nousSwitchSafeTone(base: Color, candidate: Color, references: List<Color>): Color {
    val safe = references.all { reference ->
        val referenceLuminance = reference.luminance()
        val sameSide = (base.luminance() > referenceLuminance) ==
            (candidate.luminance() > referenceLuminance)
        sameSide && SpatialFinishPolicy.contrast(reference, candidate) >=
            minOf(3f, SpatialFinishPolicy.contrast(reference, base))
    }
    return if (safe) candidate else base
}

/** One detent fraction supplies the pigment, silhouette and marks. */
internal class NousSwitchMotionPaint(private val palette: NousPalette, private val enabled: Boolean, tactile: Boolean) {
    private val off = resolveNousSwitchFinish(palette, false, enabled, tactile)
    private val on = resolveNousSwitchFinish(palette, true, enabled, tactile)
    val shade = Color.Black.copy(alpha = if (tactile) .10f else .065f)

    private fun blend(start: Color, end: Color, position: Float): Color = when {
        position <= 0f || start == end -> start
        position >= 1f -> end
        else -> lerp(start, end, position)
    }

    fun track(position: Float): Color = if (enabled) blend(palette.muted, palette.olive, position) else palette.muted
    fun face(position: Float): Color = blend(off.thumb, on.thumb, position)

    fun mark(position: Float, checked: Boolean): Color {
        val preferred = if (checked) on.glyph else off.ring
        val pigment = face(position)
        if (SpatialFinishPolicy.contrast(preferred, pigment) >= 3f) return preferred
        return if (SpatialFinishPolicy.contrast(Color.Black, pigment) >=
            SpatialFinishPolicy.contrast(Color.White, pigment)) Color.Black else Color.White
    }

    fun relief(position: Float): NousSwitchReliefTones {
        val track = track(position)
        val disk = face(position)
        val top = shade.compositeOver(track)
        // Keep the existing contour/contrast solution at difficult midpoints.
        if (edge(position, disk) != null) return NousSwitchReliefTones(track, top, track, disk, disk)
        val cavityTop = nousSwitchSafeTone(top, Color.Black.copy(alpha = .18f).compositeOver(track), listOf(disk))
        val cavityBottom = nousSwitchSafeTone(track, Color.White.copy(alpha = .10f).compositeOver(track), listOf(disk))
        val check = mark(position, true)
        val ring = mark(position, false)
        val light = nousSwitchSafeTone(disk, Color.White.copy(alpha = .14f).compositeOver(disk),
            listOf(check, ring, track, cavityTop, cavityBottom))
        val shadow = nousSwitchSafeTone(disk, Color.Black.copy(alpha = .12f).compositeOver(disk),
            listOf(check, ring, track, cavityTop, cavityBottom))
        return NousSwitchReliefTones(track, cavityTop, cavityBottom, light, shadow)
    }

    fun edge(position: Float, pigment: Color): Color? {
        if (!enabled) return null
        if (position <= 0f) return off.outline
        if (position >= 1f) return on.outline
        val base = track(position)
        val top = shade.compositeOver(base)
        fun contrast(color: Color) = minOf(
            SpatialFinishPolicy.contrast(color, base), SpatialFinishPolicy.contrast(color, top))
        val alpha = ((3.35f - contrast(pigment)) / .35f).coerceIn(0f, 1f)
        if (alpha == 0f) return null
        val ink = when {
            contrast(palette.secondary) >= 3f -> palette.secondary
            contrast(palette.ink) >= 3f -> palette.ink
            contrast(Color.Black) > contrast(Color.White) -> Color.Black
            else -> Color.White
        }
        return ink.copy(alpha = alpha)
    }
}

/** Pure finish policy: disabled controls stay neutral, and active thumbs retain
 * a distinguishable edge even when custom palette colors nearly coincide.
 * Resolve against both ends of the actual resting gradient. */
internal data class NousSwitchFinish(
    val thumb: Color, val glyph: Color, val ring: Color, val outline: Color?
)

internal fun resolveNousSwitchFinish(
    p: NousPalette, checked: Boolean, enabled: Boolean, tactile: Boolean
): NousSwitchFinish {
    val target = if (enabled && checked) p.olive else p.muted
    val top = Color.Black.copy(alpha = if (tactile) .10f else .065f).compositeOver(target)
    fun againstTrack(color: Color) = minOf(
        SpatialFinishPolicy.contrast(color, target), SpatialFinishPolicy.contrast(color, top))
    val candidates = listOf(p.canvas, p.surface, p.ink, Color.Black, Color.White)
    // Prefer a material-toned disk over another concentric outline.
    // Sample the shortest progression toward a contrasting palette anchor.
    fun offThumb(): Color {
        if (againstTrack(p.surface) >= 3.2f) return p.surface
        val anchors = listOf(p.ink, p.secondary, Color.Black, Color.White)
            .filter { againstTrack(it) >= 3.2f }
        for (step in 1..100) {
            val fraction = step / 100f
            for (anchor in anchors) {
                val tone = lerp(p.surface, anchor, fraction)
                if (againstTrack(tone) >= 3.2f) return tone
            }
        }
        return p.surface
    }
    val thumb = when {
        !enabled -> p.surface
        !checked -> offThumb()
        else -> candidates.firstOrNull { againstTrack(it) >= 3f }
            ?: candidates.maxBy { againstTrack(it) }
    }
    val preferred = if (enabled) listOf(p.ink, p.canvas) else listOf(p.secondary, p.ink, p.canvas)
    val glyphCandidates = preferred + listOf(Color.Black, Color.White)
    val glyph = glyphCandidates.firstOrNull { SpatialFinishPolicy.contrast(it, thumb) >= 3f }
        ?: glyphCandidates.maxBy { SpatialFinishPolicy.contrast(it, thumb) }
    val ring = if (!tactile && SpatialFinishPolicy.contrast(p.secondary, thumb) >= 3f)
        p.secondary else glyph
    val outline = if (enabled && againstTrack(thumb) < 3f)
        (listOf(p.secondary, p.ink, Color.Black, Color.White).firstOrNull { againstTrack(it) >= 3f }
            ?: listOf(Color.Black, Color.White).maxBy { againstTrack(it) }) else null
    return NousSwitchFinish(thumb, glyph, ring, outline)
}

@Composable
fun NousSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    Box(modifier.sizeIn(minWidth = 80.dp, minHeight = 48.dp).toggleable(
        value = checked, interactionSource = source, indication = null, enabled = enabled,
        role = Role.Switch, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center) {
        NousSwitchTrack(checked, enabled, source)
    }
}
@Composable
fun NousCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val p=NousColors.current
    val shape=RoundedCornerShape(4.dp)
    Box(modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).toggleable(checked,enabled=enabled,
        role=Role.Checkbox,onValueChange=onCheckedChange),contentAlignment=Alignment.Center) {
        Box(Modifier.size(22.dp).background(if(!enabled)p.muted else if(checked)p.olive else Color.Transparent,shape)
            .border(1.dp,if(!enabled)p.border else if(checked)p.olive else p.secondary,shape),
            contentAlignment=Alignment.Center) {
            if(checked)Icon(NousSymbols.Check,null,Modifier.size(18.dp),tint=if(enabled)MaterialTheme.colorScheme.onPrimary else p.secondary)
        }
    }
}
/** Figma's disabled Touch track group uses 48% opacity in both themes.
 * Fade the entire visual group, not the labels or its native semantics. */
internal fun Modifier.nousInstrumentState(enabled: Boolean): Modifier =
    heightIn(min = 48.dp).then(if (enabled) Modifier else Modifier.alpha(.48f))

/** Shared instrument geometry. Material3 owns the surrounding slider semantics and gestures. */
@Composable
internal fun NousInstrumentThumb(enabled: Boolean, reliefContact: State<Float>? = null) {
    val p = NousColors.current
    val study = LocalNousControlStudy.current
    val underStudy = enabled && study.finish != NousControlFinish.Current
    val outlineWidth = if (underStudy) nousStudyOutlineWidth() else 1.dp
    Surface(Modifier.size(20.dp), shape = CircleShape, color = p.surface,
        border = androidx.compose.foundation.BorderStroke(outlineWidth, p.olive),
        shadowElevation = if (!enabled) 0.dp else if (reliefContact != null)
            (2f - reliefContact.value.coerceIn(0f, 1f)).dp else if (underStudy) 1.dp else 2.dp) {
        if (reliefContact != null) Box(Modifier.fillMaxSize().drawWithCache {
            val top = nousInstrumentTone(p.surface, p.olive, Color.White, .14f)
            val bottom = nousInstrumentTone(p.surface, p.olive, Color.Black, .12f)
            val convex = Brush.radialGradient(0f to top, .48f to p.surface, 1f to bottom,
                center = Offset(size.width * .30f, size.height * .22f), radius = size.minDimension * .83f)
            val contact = Brush.radialGradient(0f to p.surface, 1f to bottom,
                center = Offset(size.width * .30f, size.height * .22f), radius = size.minDimension * .83f)
            onDrawBehind {
                drawCircle(convex)
                val at = reliefContact.value.coerceIn(0f, 1f)
                if (at > 0f) drawCircle(contact, alpha = at)
            }
        }) else if (underStudy) Box(Modifier.fillMaxSize().nousStudyFace(study, CircleShape,
            p.canvas.luminance() < .5f, p.surface, p.ink))
    }
}

/** Fractions are logical start-to-end, including in RTL. */
@Composable
internal fun NousInstrumentTrack(startFraction: Float, endFraction: Float,
    graduations: Boolean = false, relief: Boolean = false) {
    val p = NousColors.current
    val ink = p.olive
    Canvas(Modifier.fillMaxWidth().height(48.dp)) {
        val y = size.height / 2
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun x(f: Float) = size.width * (if (rtl) 1f - f else f)
        if (relief) {
            // The wider cavity is decorative; the original 6dp signal stays intact.
            val cavity = Brush.verticalGradient(
                0f to Color.Black.copy(alpha = .18f).compositeOver(p.muted),
                .48f to p.muted,
                1f to Color.White.copy(alpha = .10f).compositeOver(p.muted),
                startY = y - 4.dp.toPx(), endY = y + 4.dp.toPx())
            drawLine(cavity, Offset(0f,y), Offset(size.width,y), 8.dp.toPx(), StrokeCap.Round)
            drawLine(p.muted, Offset(0f,y), Offset(size.width,y), 4.dp.toPx(), StrokeCap.Round)
        } else drawLine(p.muted, Offset(0f,y), Offset(size.width,y), 6.dp.toPx(), StrokeCap.Round)
        drawLine(ink, Offset(x(startFraction),y), Offset(x(endFraction),y), 6.dp.toPx(), StrokeCap.Round)
        if (graduations) repeat(7) { i ->
            val tick = size.width * i / 6f
            drawLine(p.secondary, Offset(tick,y+11.dp.toPx()), Offset(tick,y+16.dp.toPx()), 1.dp.toPx())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NousInstrumentSlider(value:Float,onValueChange:(Float)->Unit,modifier:Modifier=Modifier,
    range:ClosedFloatingPointRange<Float> = 0f..1f, enabled:Boolean=true, steps:Int=0,graduations:Boolean=false) {
    val fraction=((value-range.start)/(range.endInclusive-range.start).coerceAtLeast(.00001f)).coerceIn(0f,1f)
    // Material3 1.5 exposes custom thumb and track only through SliderState.
    val state = remember(range, steps) { SliderState(value=value, steps=steps, trackRange=range) }
    SideEffect { if (state.value != value) state.value = value }
    val relief = enabled && LocalNousInstrumentReliefStudy.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val dragged by source.collectIsDraggedAsState()
    val contact = nousInstrumentContact(relief && (pressed || dragged), relief)
    Slider(state=state, onValueChange=onValueChange, modifier=modifier.nousInstrumentState(enabled), enabled=enabled,
        interactionSource=source,
        thumb={ NousInstrumentThumb(enabled, if (relief) contact else null) },
        track={ NousInstrumentTrack(0f, fraction, graduations, relief) })
}
@Composable
fun NousSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier,
               valueRange: ClosedFloatingPointRange<Float> = 0f..1f, enabled: Boolean = true) =
    NousInstrumentSlider(value,onValueChange,modifier,valueRange,enabled)
