package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.felipeserver.nous.designsystem.motion.NousMotion
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*

@Composable
fun NousCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier, shape = NousShapes.card, color = NousColors.Surface, border = BorderStroke(1.dp, NousColors.Border)) {
        Column(Modifier.fillMaxWidth().padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm), content = content)
    }
}
@Composable
fun NousOptionSurface(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
                      enabled: Boolean = true, content: @Composable () -> Unit) {
    Surface(modifier, shape=NousShapes.control,
        color=if(!enabled)NousColors.Muted else if(selected)NousColors.Olive else NousColors.Surface,
        contentColor=if(!enabled)NousColors.Secondary else if(selected)MaterialTheme.colorScheme.onPrimary else NousColors.Ink,
        border=BorderStroke(1.dp,if(selected&&enabled)NousColors.Olive else NousColors.Border),
        shadowElevation=if(selected&&enabled)1.dp else 0.dp) {
        Box(Modifier.heightIn(min=48.dp).toggleable(selected,enabled=enabled,role=Role.Checkbox,onValueChange={onClick()})
            .padding(horizontal=12.dp),contentAlignment=Alignment.Center){content()}
    }
}
@Composable
fun NousDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
                     content: @Composable ColumnScope.() -> Unit) {
    if (LocalNousMenuOriginStudy.current) {
        NousOriginMenu(expanded, onDismissRequest, modifier, content)
        return
    }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.onPreviewKeyEvent { event ->
            if (event.key != Key.Escape) return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyUp) onDismissRequest()
            true
        },
        offset = DpOffset(0.dp, 4.dp),
        shape = NousShapes.menu,
        containerColor = NousColors.Surface,
        border = BorderStroke(1.dp, NousColors.Border),
        tonalElevation = 0.dp,
        shadowElevation = NousElevation.floating,
        content = content,
    )
}
/** G27 candidate: keep the native dropdown as the default and the A/B reference. */
internal val LocalNousMenuOriginStudy = staticCompositionLocalOf { false }

internal data class NousMenuPlacement(val offset: IntOffset, val fromRight: Boolean, val fromBottom: Boolean)

/** All quantities are in window pixels. Fit the logical edge first, then flip, then clamp. */
internal fun nousMenuPlacement(anchor: IntRect, window: IntSize, popup: IntSize,
    direction: LayoutDirection, gap: Int, margin: Int): NousMenuPlacement {
    val maxX = (window.width - popup.width - margin).coerceAtLeast(0)
    val minX = minOf(margin, maxX)
    val logicalStart = if (direction == LayoutDirection.Ltr) anchor.left else anchor.right - popup.width
    val logicalEnd = if (direction == LayoutDirection.Ltr) anchor.right - popup.width else anchor.left
    val x = listOf(logicalStart, logicalEnd).firstOrNull { it in minX..maxX }
        ?: logicalStart.coerceIn(minX, maxX)
    val maxY = (window.height - popup.height - margin).coerceAtLeast(0)
    val minY = minOf(margin, maxY)
    val below = anchor.bottom + gap
    val above = anchor.top - gap - popup.height
    val preferred = when {
        below in minY..maxY -> below
        above in minY..maxY -> above
        window.height - anchor.bottom >= anchor.top -> below
        else -> above
    }
    val y = preferred.coerceIn(minY, maxY)
    return NousMenuPlacement(IntOffset(x, y),
        (anchor.left + anchor.right) / 2 >= x + popup.width / 2,
        (anchor.top + anchor.bottom) / 2 >= y + popup.height / 2)
}

/** Reveal a vector-aligned rectangular extent without scaling or fading glyphs.
 * At rest bypass the clip entirely so elevation keeps its normal rendering. */
private fun Modifier.nousMenuReveal(progress: State<Float>, origin: State<NousMenuPlacement>,
    minimum: Float): Modifier = drawWithContent {
    val at = progress.value.coerceIn(0f, 1f)
    if (at >= 1f) drawContent() else {
        val visible = minimum + (1f - minimum) * at
        val dx = size.width * (1f - visible)
        val dy = size.height * (1f - visible)
        val edge = origin.value
        clipRect(
            left = if (edge.fromRight) dx else 0f,
            top = if (edge.fromBottom) dy else 0f,
            right = if (edge.fromRight) size.width else size.width - dx,
            bottom = if (edge.fromBottom) size.height else size.height - dy,
        ) { this@drawWithContent.drawContent() }
    }
}

@Composable
private fun NousOriginMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit) {
    val reduced = LocalReduceMotion.current
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = expanded
    val transition = updateTransition(visibility, label = "NOUS anchored menu")
    val body = transition.animateFloat(transitionSpec = {
        if (reduced) snap() else tween(if (targetState) 200 else 140, easing = NousMotion.easing)
    }, label = "Porcelain extent") { if (it) 1f else 0f }
    val actions = transition.animateFloat(transitionSpec = {
        if (reduced) snap() else if (targetState) tween(160, delayMillis = 40, easing = NousMotion.easing)
        else tween(100, easing = NousMotion.easing)
    }, label = "Action group") { if (it) 1f else 0f }
    if (!visibility.currentState && !visibility.targetState && visibility.isIdle) return
    val p = NousColors.current
    val density = LocalDensity.current
    val margin = with(density) { 8.dp.roundToPx() }
    val gap = with(density) { 4.dp.roundToPx() }
    val origin = remember { mutableStateOf(NousMenuPlacement(IntOffset.Zero, false, false)) }
    val provider = remember(gap, margin) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
                layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                val result = nousMenuPlacement(anchorBounds, windowSize, popupContentSize, layoutDirection, gap, margin)
                if (origin.value != result) origin.value = result
                return result.offset
            }
        }
    }
    // Keep the focusable popup alive through the reverse transition. The background cannot
    // receive new gestures until the window closes; closing rows reject pointer/key input.
    Popup(popupPositionProvider = provider, onDismissRequest = { if (expanded) onDismissRequest() },
        properties = PopupProperties(focusable = true)) {
        BoxWithConstraints {
            val availableWidth = (maxWidth - 16.dp).coerceAtLeast(1.dp)
            val availableHeight = (maxHeight - 16.dp).coerceAtLeast(1.dp)
            val widthLimit = minOf(320.dp, availableWidth)
            Surface(
                modifier.widthIn(min = minOf(176.dp, widthLimit), max = widthLimit)
                    .heightIn(max = availableHeight)
                    .nousMenuReveal(body, origin, .96f)
                    .onPreviewKeyEvent { event ->
                        if (!expanded) true
                        else if (event.key == Key.Escape) {
                            if (event.type == KeyEventType.KeyUp) onDismissRequest()
                            true
                        } else false
                    }.pointerInput(expanded) {
                        if (!expanded) awaitPointerEventScope {
                            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    },
                shape = NousShapes.menu, color = p.surface, contentColor = p.ink,
                border = BorderStroke(1.dp, p.border), tonalElevation = 0.dp,
                shadowElevation = 1.dp + (NousElevation.floating - 1.dp) * body.value.coerceIn(0f, 1f),
            ) {
                Column(Modifier.width(IntrinsicSize.Max)
                    .drawWithCache {
                        val porcelain = Brush.verticalGradient(
                            0f to nousStudyTint(p.surface, p.ink, Color.White, .035f),
                            .48f to p.surface,
                            1f to nousStudyTint(p.surface, p.ink, Color.Black, .025f))
                        onDrawBehind { drawRect(porcelain) }
                    }
                    .nousMenuReveal(actions, origin, .84f)
                    .verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                    content = content)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismissRequest, shape = NousShapes.panel,
        containerColor = NousColors.Surface, content = content)
}
