package com.nous.probe

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.glass.GlassTabContent

internal fun navigationRoute(): Boolean = js("window.location.search === '?demo=navigation'")

/** Shared cell content only; opaque capsule and motion belong to this web specimen. */
@Composable
internal fun NavigationPreview() {
    val dark = isSystemInDarkTheme()
    val canvas = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val accent = if (dark) Color(0xFF9BC8A5) else Color(0xFF416548)
    val surface = if (dark) Color(0xFF293C30) else Color(0xFFE0E7DA)
    val selection = if (dark) Color(0xFF45624C) else Color(0xFFB9D2B8)
    val labels = listOf("Home", "Search", "Saved")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.Search, Icons.Filled.Favorite)
    var selected by remember { mutableIntStateOf(0) }
    val focusTargets = remember { List(labels.size) { FocusRequester() } }
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    var reduced by remember { mutableStateOf(reducedMotion()) }
    DisposableEffect(Unit) {
        val subscription = observeReducedMotion { reduced = it }
        onDispose { disposeReducedMotion(subscription) }
    }
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    val target = dragPosition ?: selected.toFloat()
    val animated by animateFloatAsState(target,
        if (reduced || dragPosition != null) snap() else spring(.8f, 420f), label = "web tab capsule")
    val position = dragPosition ?: if (reduced) selected.toFloat() else animated.coerceIn(0f, 2f)
    val displayedPosition by rememberUpdatedState(position)
    val shape = RoundedCornerShape(50)
    Box(Modifier.fillMaxSize().background(canvas)) {
        Column(Modifier.offset(24.dp,20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText("NOUS / NAVIGATION", style=TextStyle(color=accent,fontSize=11.sp))
            BasicText("Destinations", style=TextStyle(color=ink,fontSize=26.sp))
        }
        BoxWithConstraints(Modifier.offset(y=96.dp).padding(horizontal=24.dp)
            .widthIn(max=360.dp).fillMaxWidth().height(64.dp)
            .background(surface,shape).padding(4.dp), contentAlignment=Alignment.CenterStart) {
            val cellWidth=maxWidth/3
            Box(Modifier.offset(x=cellWidth*position).width(cellWidth).fillMaxHeight()
                .background(selection,shape)
                .border(2.dp, if (dragPosition != null) accent else Color.Transparent, shape))
            Row(Modifier.fillMaxSize().selectableGroup().pointerInput(ltr, labels.size) {
                awaitEachGesture {
                    // Observe before the selectable children. Leave a stationary
                    // press to their normal click/focus handling.
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val width = size.width / labels.size.toFloat()
                    if (width <= 0f) return@awaitEachGesture
                    val start = displayedPosition
                    val logicalX = if (ltr) down.position.x else size.width - down.position.x
                    if (logicalX < start * width || logicalX > (start + 1f) * width) return@awaitEachGesture
                    val threshold = 6.dp.toPx()
                    var dragging = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (pointer.isConsumed || event.changes.any { it.id != down.id && it.pressed }) break
                            val dx = pointer.position.x - down.position.x
                            val dy = pointer.position.y - down.position.y
                            if (!dragging && abs(dy) >= threshold && abs(dy) > abs(dx)) break
                            if (dragging || (abs(dx) >= threshold && abs(dx) >= abs(dy))) {
                                dragging = true
                                val next = (start + (if (ltr) dx else -dx) / width).coerceIn(0f, labels.lastIndex.toFloat())
                                dragPosition = next
                                pointer.consume()
                                if (!pointer.pressed) {
                                    selected = next.roundToInt()
                                    focusTargets[selected].requestFocus()
                                    break
                                }
                            } else if (!pointer.pressed) break
                        }
                    } finally {
                        // Cancelled gesture leaves the committed destination unchanged.
                        dragPosition = null
                    }
                }
            }, verticalAlignment=Alignment.CenterVertically) {
                labels.forEachIndexed { i,label ->
                    var focused by remember(i) { mutableStateOf(false) }
                    val interactions = remember(i) { MutableInteractionSource() }
                    val pressed by interactions.collectIsPressedAsState()
                    // Pointer drag has its own moving outline. Keep the actual
                    // focus target until release, without a second stationary
                    // outline or the default rectangular indication tint.
                    val showFocus = focused && dragPosition == null
                    val pressWash = if (pressed && dragPosition == null)
                        Color.Black.copy(alpha = .12f) else Color.Transparent
                    Column(Modifier.weight(1f).fillMaxHeight()
                        .clip(shape)
                        .background(pressWash, shape)
                        .border(2.dp,if (showFocus) accent else Color.Transparent,shape)
                        .focusRequester(focusTargets[i])
                        .onFocusChanged { focused=it.isFocused }
                        .onPreviewKeyEvent { event ->
                            val target = when (event.key) {
                                Key.DirectionRight -> (i + (if (ltr) 1 else -1) + labels.size) % labels.size
                                Key.DirectionLeft -> (i + (if (ltr) -1 else 1) + labels.size) % labels.size
                                Key.MoveHome -> 0
                                Key.MoveEnd -> labels.lastIndex
                                else -> null
                            }
                            if (target == null) false else {
                                if (event.type == KeyEventType.KeyDown) {
                                    selected = target
                                    focusTargets[target].requestFocus()
                                }
                                true
                            }
                        }
                        .selectable(selected=selected==i, interactionSource=interactions, indication=null,
                            role=Role.Tab,onClick={ selected=i }),
                        horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.Center) {
                        GlassTabContent(label,icons[i],1f,TextStyle(fontSize=13.sp),ink,
                            if (selected==i) accent else ink,1)
                    }
                }
            }
        }
        BasicText("Current destination · "+labels[selected],Modifier.offset(24.dp,184.dp),
            style=TextStyle(color=ink,fontSize=16.sp))
        BasicText("Shared tab content · opaque web capsule",Modifier.offset(24.dp,218.dp),
            style=TextStyle(color=ink.copy(alpha=.75f),fontSize=12.sp))
    }
}
