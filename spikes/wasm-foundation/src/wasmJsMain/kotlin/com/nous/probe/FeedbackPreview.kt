package com.nous.probe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.glass.GlassLoaderIndicator
import com.nous.designsystem.ui.glass.GlassToastContent
import kotlinx.coroutines.delay

internal fun feedbackRoute(): Boolean = js("window.location.search === '?demo=feedback'")
internal fun reducedMotion(): Boolean = js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")

// One media-query subscription per mounted specimen; no polling.
internal fun observeReducedMotion(update: (Boolean) -> Unit): JsAny = js("""
    (() => {
        const media = window.matchMedia('(prefers-reduced-motion: reduce)');
        const listener = event => update(event.matches);
        media.addEventListener('change', listener);
        update(media.matches);
        return () => media.removeEventListener('change', listener);
    })()
""")
internal fun disposeReducedMotion(subscription: JsAny): Unit = js("subscription()")


/** Web specimen, not an optical port of the Android container. */
@Composable
internal fun FeedbackPreview() {
    val dark = isSystemInDarkTheme()
    val canvas = if (dark) Color(0xFF19251E) else Color(0xFFF2F4ED)
    val ink = if (dark) Color(0xFFE8EEE5) else Color(0xFF23382B)
    val accent = if (dark) Color(0xFF9BC8A5) else Color(0xFF416548)
    val surface = if (dark) Color(0xFF293C30) else Color(0xFFE0E7DA)
    var reduced by remember { mutableStateOf(reducedMotion()) }
    DisposableEffect(Unit) {
        val subscription = observeReducedMotion { reduced = it }
        onDispose { disposeReducedMotion(subscription) }
    }
    var running by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(canvas)) {
        Column(Modifier.offset(24.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BasicText("NOUS / FEEDBACK", style = TextStyle(color = accent, fontSize = 11.sp))
            BasicText("Loading", style = TextStyle(color = ink, fontSize = 26.sp))
        }
        Box(Modifier.offset(24.dp, 96.dp).size(64.dp).background(surface, CircleShape)
            .border(1.dp, ink.copy(alpha = .18f), CircleShape)
            .semantics { contentDescription = if (running) "Loading" else "Idle" },
            contentAlignment = Alignment.Center) {
            if (running && !reduced) {
                GlassLoaderIndicator(Modifier.size(64.dp * .78f), accent)
            } else if (running) {
                // Explicit static alternative, not a fake morphing indicator.
                Box(Modifier.size(18.dp).background(accent, CircleShape))
            }
        }
        Column(Modifier.offset(104.dp, 106.dp).padding(end = 24.dp)) {
            BasicText(if (running) "Loading…" else "Ready", style = TextStyle(color = ink, fontSize = 17.sp))
            BasicText(if (reduced) "Reduced motion" else "Shared morphing indicator",
                style = TextStyle(color = ink.copy(alpha = .75f), fontSize = 12.sp))
        }
        Box(Modifier.offset(24.dp, 184.dp).size(208.dp,48.dp)
            .clip(RoundedCornerShape(12.dp)).background(surface)
            .border(2.dp, if (focused) accent else Color.Transparent, RoundedCornerShape(12.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button) { running = !running },
            contentAlignment = Alignment.Center) {
            BasicText(if (running) "Stop loading" else "Start loading",
                style = TextStyle(color = ink, fontSize = 14.sp))
        }
        BasicText("Opaque web container · no optical parity", Modifier.offset(24.dp, 254.dp),
            style = TextStyle(color = ink.copy(alpha = .75f), fontSize = 12.sp))
        ToastSpecimen(Modifier.offset(y = 294.dp).padding(horizontal = 24.dp).fillMaxWidth(), ink, accent, surface, reduced)
    }
}

/** Transient sample state belongs to the web specimen, not to the library. */
@Composable
private fun ToastSpecimen(modifier: Modifier, ink: Color, accent: Color, surface: Color, reduced: Boolean) {
    var generation by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var undoCount by remember { mutableIntStateOf(0) }
    var showFocused by remember { mutableStateOf(false) }
    var hasAction by remember { mutableStateOf(true) }
    var actionFocused by remember { mutableStateOf(false) }
    val showUndoFocus = remember { FocusRequester() }
    // Specimen lifetime only. Never expire an action while it owns focus.
    // On blur, grant a fresh full interval instead of a short remainder.
    LaunchedEffect(generation, visible, actionFocused) {
        if (visible && !actionFocused) {
            delay(6000)
            visible = false
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText("Transient message", style = TextStyle(color = ink, fontSize = 21.sp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.height(44.dp).weight(1f)
                .clip(RoundedCornerShape(12.dp)).background(surface)
                .border(2.dp, if (showFocused) accent else Color.Transparent, RoundedCornerShape(12.dp))
                .focusRequester(showUndoFocus)
                .onFocusChanged { showFocused = it.isFocused }
                .clickable(role = Role.Button) { actionFocused = false; hasAction = true; generation++; visible = true },
                contentAlignment = Alignment.Center) {
                BasicText("Show undo", style = TextStyle(color = ink, fontSize = 14.sp))
            }
            Box(Modifier.height(44.dp).weight(1f)
                .clip(RoundedCornerShape(12.dp)).background(surface)
                .clickable(role = Role.Button) { actionFocused = false; hasAction = false; generation++; visible = true },
                contentAlignment = Alignment.Center) {
                BasicText("Show message", style = TextStyle(color = ink, fontSize = 14.sp))
            }
        }
        BasicText("Undo count: $undoCount", style = TextStyle(color = ink, fontSize = 14.sp))
        Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.TopStart) {
            if (visible) {
                key(generation) {
                    val appear = remember { Animatable(if (reduced) 1f else 0f) }
                    LaunchedEffect(reduced) {
                        if (reduced) appear.snapTo(1f) else appear.animateTo(1f, spring(.8f, 420f))
                    }
                    val shape = RoundedCornerShape(50)
                    GlassToastContent(
                        modifier = Modifier.widthIn(max = 520.dp)
                            .graphicsLayer { translationY = (1f - appear.value) * 24.dp.toPx(); alpha = appear.value.coerceIn(0f,1f) }
                            .background(surface, shape).border(1.dp, ink.copy(alpha = .18f), shape)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        hasAction = hasAction,
                        message = { msg -> BasicText(if (hasAction) "Item removed" else "Changes saved", msg,
                            style = TextStyle(color = ink, fontSize = 14.sp), maxLines = 3) },
                        action = {
                            Box(Modifier.height(38.dp).clip(shape).background(accent)
                                .border(2.dp, if (actionFocused) ink else Color.Transparent, shape)
                                .onFocusChanged { actionFocused = it.isFocused }
                                .clickable(role = Role.Button) {
                                    // Avoid losing keyboard focus when the action disappears.
                                    if (actionFocused) showUndoFocus.requestFocus()
                                    undoCount++
                                    visible = false
                                }
                                .padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                // Match accent against a contrasting ink in either palette.
                                BasicText("Undo", style = TextStyle(color = if (accent.red > .5f) Color(0xFF19251E) else Color.White, fontSize = 14.sp))
                            }
                        }
                    )
                }
            }
        }
    }
}
