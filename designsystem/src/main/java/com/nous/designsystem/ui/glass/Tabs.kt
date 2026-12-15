// Derived from Artefact (MIT OR Apache-2.0); NOUS: extracted and namespaced. See NOTICE.
package com.nous.designsystem.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.clear
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.GlassDiagnostics
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawOpaqueSurface
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** The chosen tab's pill: solid enough that its dark label reads whatever is behind (#158). */
private val SelectedPill = Color.White.copy(alpha = 0.92f)

/** One choice of [GlassTabs]: an icon, a label, or both, and the candy it lights up in. */
data class GlassTab(val label: String, val icon: ImageVector? = null, val accent: Color, val accessibilityLabel: String = label)

/**
 * A glass capsule of choices with a jelly blob over the chosen one. Drag the blob or tap a choice;
 * the blob is a lens, and under it the choices are drawn in the chosen tab's candy. The dock and the
 * segmented controls are both this.
 */
@Composable
fun GlassTabs(
    tabs: List<GlassTab>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    textStyle: TextStyle = ClearType.Label,
    selectedSurface: Color = SelectedPill,
    selectedInk: Color = InkOnLight,
    selectedTintAlpha: Float? = null,
    opaqueSelection: Color? = null,
    selectedBlur: Dp = 8.dp,
    selectedRestingLens: Float = 0f,
    labelReveal: Float = 1f,
) {
    val c = clear
    if (tabs.isEmpty()) return
    val reveal = labelReveal.coerceIn(0f, 1f)
    // at a large system font size the bar grows and a label may take two lines, never cut short
    val fontScale = LocalDensity.current.fontScale
    val height = height + (24f * (fontScale - 1f).coerceIn(0f, 1f) * reveal).dp
    val labelLines = if (fontScale > 1.15f) 2 else 1
    if (solidGlass) {
        Row(modifier.clip(Capsule).background(c.solidPanel).selectableGroup().padding(2.dp),
            verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, tab ->
                val active = index == selected
                Column(
                    Modifier.weight(1f).heightIn(min = height - 4.dp).clip(Capsule)
                        .background(if (active) opaqueSelection ?: com.nous.designsystem.ui.theme.Candy.Sky.copy(alpha = 0.16f) else Color.Transparent)
                        .pressable({ onSelect(index) }, role = Role.Tab).semantics { this.selected = active; contentDescription = tab.accessibilityLabel },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    tab.icon?.let { Icon(it, null, Modifier.size(20.dp), tint = c.ink) }
                    // the chosen one is told by its weight too, not by colour alone
                    if (tab.label.isNotEmpty()) Text(tab.label, modifier = Modifier.tabLabelReveal(reveal), style = if (active) textStyle.copy(fontWeight = FontWeight.SemiBold) else textStyle, color = c.ink, textAlign = TextAlign.Center, maxLines = labelLines, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        return
    }
    val opticalStyle = performanceStyle(GlassSettings.style)
    val dragOpticalStyle = performanceStyle(GlassSettings.style.copy(chromaticAberration = true))
    val backdrop = LocalBackdrop.current
    val haptics = LocalHaptics.current
    val count = tabs.size
    val container = c.glass
    // the bar's dimming layer, as the search bar's: the labels read over any wallpaper (#158)
    val dim = glassDim()
    val inner = (height - 8.dp).coerceAtLeast(0.dp)
    val accent by animateColorAsState(tabs.getOrNull(selected)?.accent ?: c.ink, GlassMotion.settle(), label = "tabAccent")
    val tabsLayer = rememberLayerBackdrop()
    val skipHiddenOptics = skipTabSelectionOptics(selectedSurface)
    val select by rememberUpdatedState(onSelect)
    val selectedNow by rememberUpdatedState(selected)

    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterStart) {
        val density = LocalDensity.current
        val tabWidth = with(density) { (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / count }
        val offsetAnim = remember { Animatable(0f) }
        val panelOffset by remember(density, constraints.maxWidth) {
            derivedStateOf {
                val f = (offsetAnim.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) { 4f.dp.toPx() * f.sign * EaseOut.transform(abs(f)) }
            }
        }
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val scope = rememberCoroutineScope()
        val currentTabWidth by rememberUpdatedState(tabWidth)
        val currentIsLtr by rememberUpdatedState(isLtr)
        var current by remember { mutableIntStateOf(selected) }
        val drag = remember(scope, count) {
            DampedDragAnimation(
                scope, selected.toFloat(), 0f..(count - 1).toFloat(), 0.001f, 1f, 78f / 56f,
                onDragStarted = {},
                onDragStopped = {
                    val target = targetValue.fastRoundToInt().fastCoerceIn(0, count - 1)
                    current = target
                    animateToValue(target.toFloat())
                    scope.launch { offsetAnim.animateTo(0f, spring(1f, 300f, 0.5f)) }
                },
                onDrag = { _, d ->
                    updateValue((targetValue + d.x / currentTabWidth.coerceAtLeast(1f) * if (currentIsLtr) 1f else -1f).fastCoerceIn(0f, (count - 1).toFloat()))
                    scope.launch { offsetAnim.snapTo(offsetAnim.value + d.x) }
                },
            )
        }
        // follow the caller from the first frame (the bar may be rebuilt mid-change), report only our own changes
        LaunchedEffect(selected) { current = selected }
        LaunchedEffect(drag) {
            snapshotFlow { current }.collectLatest { i ->
                if (drag.targetValue.fastRoundToInt() != i) drag.animateToValue(i.toFloat())
                if (i != selectedNow) {
                    haptics?.play(Feel.Tick)
                    select(i)
                }
            }
        }
        val highlight = remember(scope) {
            InteractiveHighlight(scope, position = { size, _ ->
                Offset(
                    if (currentIsLtr) (drag.value + 0.5f) * currentTabWidth + panelOffset else size.width - (drag.value + 0.5f) * currentTabWidth + panelOffset,
                    size.height / 2f,
                )
            })
        }
        val pressScale = { lerp(1f, 1.18f, drag.pressProgress) }

        @Composable
        fun RowScope.Cells(tinted: Boolean) {
            tabs.forEachIndexed { i, t ->
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .then(if (tinted) Modifier else Modifier.clickable(remember { MutableInteractionSource() }, null, role = Role.Tab) { current = i })
                        .semantics { if (!tinted) { this.selected = i == current; contentDescription = t.accessibilityLabel; role = Role.Tab } }
                        .graphicsLayer { val s = pressScale(); scaleX = s; scaleY = s },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Under the blob the chosen one sits on a solid light pill in dark ink, its candy only in
                    // its glyph and a breath of the pill: candy text on the blob's candy wash (Files' red
                    // Recent on pink) was the hardest thing on screen to read (#158). Every label is
                    // semibold, so none thins out over the glass.
                    val ink = if (tinted) selectedInk else c.ink
                    if (t.icon != null) Icon(t.icon, null, tint = if (tinted) accent else ink, modifier = Modifier.size(if (t.label.isEmpty()) 24.dp else (24f - 2f * reveal).dp))
                    if (t.icon != null && t.label.isNotEmpty()) Spacer(Modifier.height((3f * reveal).dp))
                    if (t.label.isNotEmpty()) Text(t.label, modifier = Modifier.tabLabelReveal(reveal), style = textStyle.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = labelLines, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
        }

        Row(
            Modifier
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule },
                    shadow = null,
                    effects = { glassEffects(opticalStyle, 4f.dp.toPx(), 24f.dp.toPx(), 24f.dp.toPx()) },
                    highlight = { glassHighlight(GlassSettings.style) },
                    layerBlock = {
                        val s = if (size.width <= 0f) 1f else lerp(1f, 1f + 16f.dp.toPx() / size.width, drag.pressProgress)
                        scaleX = s
                        scaleY = s
                    },
                    onDrawBackdrop = { drawSource ->
                        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Primary)
                        drawSource()
                    },
                    onDrawSurface = {
                        drawRect(container.glassTint(GlassSettings.style))
                        drawRect(dim)
                    },
                )
                .then(highlight.modifier)
                .height(height)
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { Cells(tinted = false) }

        // The hidden selection source is still recorded for the moving capsule.
        // Only an explicitly opaque base makes its underlying optical pass invisible.
        val hiddenSurface = if (skipHiddenOptics) {
            Modifier.drawOpaqueSurface(
                shape = { Capsule },
                base = selectedSurface,
                highlight = { glassHighlight(GlassSettings.style.copy(highlight = drag.pressProgress * GlassSettings.style.highlight)) },
                decoration = {
                    GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.StaticSecondary)
                    drawRect(accent.copy(alpha = selectedTintAlpha ?: if (c.dark) 0.10f else 0.24f))
                },
            )
        } else {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule },
                shadow = null,
                effects = {
                    val p = drag.pressProgress
                    val style = opticalStyle
                    vibrancy()
                    blur(selectedBlur.toPx() * style.blur)
                    lens(24f.dp.toPx() * maxOf(p, selectedRestingLens) * style.refractionHeight, 24f.dp.toPx() * maxOf(p, selectedRestingLens) * style.refractionAmount)
                },
                highlight = { glassHighlight(GlassSettings.style.copy(highlight = drag.pressProgress * GlassSettings.style.highlight)) },
                onDrawBackdrop = { drawSource ->
                    GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Secondary)
                    drawSource()
                },
                onDrawSurface = {
                    drawRect(selectedSurface)
                    drawRect(accent.copy(alpha = selectedTintAlpha ?: if (c.dark) 0.10f else 0.24f))
                },
            )
        }
        Row(
            Modifier
                .clearAndSetSemantics {}
                .alpha(0f)
                .layerBackdrop(tabsLayer)
                .graphicsLayer { translationX = panelOffset }
                .then(hiddenSurface)
                .height(inner)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { Cells(tinted = true) }

        Box(
            Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    translationX = if (isLtr) drag.value * tabWidth + panelOffset else size.width - (drag.value + 1f) * tabWidth + panelOffset
                }
                .then(highlight.gestureModifier)
                .then(drag.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsLayer),
                    shape = { Capsule },
                    effects = {
                        val p = drag.pressProgress
                        val style = dragOpticalStyle
                        lens(10f.dp.toPx() * p * style.refractionHeight, 14f.dp.toPx() * p * style.refractionAmount, chromaticAberration = style.chromaticAberration)
                    },
                    highlight = { glassHighlight(GlassSettings.style.copy(highlight = drag.pressProgress * GlassSettings.style.highlight)) },
                    shadow = null,
                    innerShadow = {
                        val p = drag.pressProgress
                        InnerShadow(radius = 8f.dp * p, alpha = p)
                    },
                    layerBlock = {
                        scaleX = drag.scaleX
                        scaleY = drag.scaleY
                        val v = drag.velocity / 10f
                        scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawBackdrop = { drawSource ->
                        GlassDiagnostics.recordSourceDraw(GlassDiagnostics.SourceRole.Selection)
                        drawSource()
                    },
                    // the pill under it is already solid: only the lens's own glint while it is held
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.04f * drag.pressProgress)) },
                )
                .height(inner)
                .fillMaxWidth(1f / count),
        )
    }
}

/** Keep both optical copies of a tab in composition; fade and collapse the same label
 * continuously rather than replacing the tab subtree when the dock compacts. */
private fun Modifier.tabLabelReveal(reveal: Float): Modifier =
    this.clipToBounds().layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minHeight = 0))
        val h = (placeable.height * reveal).fastRoundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(placeable.width, h) { placeable.placeRelative(0, 0) }
    }.alpha(reveal)
