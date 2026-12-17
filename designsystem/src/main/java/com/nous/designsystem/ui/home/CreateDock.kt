// Derived from Artefact (MIT OR Apache-2.0); NOUS: generic action callbacks and namespace. See NOTICE.
package com.nous.designsystem.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.saveable.rememberSaveable
import com.nous.designsystem.ui.foundation.LocalNousBarAppearance
import com.nous.designsystem.ui.glass.GlassPill
import com.nous.designsystem.ui.glass.GlassDialog
import com.nous.designsystem.ui.glass.cleanFloatingSurface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.kyant.backdrop.floatingLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nous.designsystem.R
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.Feel
import com.nous.designsystem.ui.glass.Fluid
import com.nous.designsystem.ui.glass.GlassChip
import com.nous.designsystem.ui.glass.GlassCircle
import com.nous.designsystem.ui.glass.GlassIcon
import com.nous.designsystem.ui.glass.GlassMotion
import com.nous.designsystem.ui.glass.LocalHaptics
import com.nous.designsystem.ui.glass.MotionSettings
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import com.nous.designsystem.ui.glass.glass
import com.nous.designsystem.ui.glass.pressable
import com.nous.designsystem.ui.theme.Candy
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.clear
import com.nous.designsystem.ui.glass.Capsule
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch


private val DockInk = Color(0xFF1C2433)
private val FanSwingRoom = 32.dp

data class CreateAction(val icon: ImageVector, val label: String, val accent: Color, val onClick: () -> Unit)

/** Floating dock with the original cascading fan and app-owned callbacks. */
@Composable
fun BoxScope.CreateDock(actions: List<CreateAction>, createLabel: String, shortcut: CreateAction? = null, modifier: Modifier = Modifier) {
    val c = clear
    val appearance = LocalNousBarAppearance.current
    val haptics = LocalHaptics.current
    var open by remember { mutableStateOf(false) }
    BackHandler(enabled = open) { open = false }
    val scrim = remember { Animatable(0f) }
    LaunchedEffect(open) {
        launch { scrim.animateTo(if (open) 1f else 0f, Fluid.quick()) }
        if (open) { delay(60); haptics?.cascade(actions.size) }
    }
    val shown by remember { derivedStateOf { open || scrim.value > 0.01f } }
    val host = com.nous.designsystem.ui.glass.LocalGlassOverlayHost.current
    if (host != null && shown) DisposableEffect(host) { host.stillHolds++; onDispose { host.stillHolds-- } }
    if (shown) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            alpha = scrim.value
            compositingStrategy = CompositingStrategy.ModulateAlpha
        }.background(Color.Black.copy(alpha = if (c.dark) 0.45f else 0.24f))
            .clickable(remember { MutableInteractionSource() }, null) { open = false })
        val body = c.frost.copy(alpha = c.frost.alpha * if (c.dark) 0.40f else 0.32f)
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp)
            .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(FanSwingRoom))
            actions.forEachIndexed { index, item ->
                FanChip(item.copy(onClick = { open = false; item.onClick() }), index, actions.size, open, body)
            }
        }
    }
    Row(modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 18.dp)
        .then(if (c.clean) Modifier.cleanFloatingSurface(Capsule) else Modifier.glass(Capsule, c.glass, blur = 3.dp, lensHeight = 14.dp, lensAmount = 26.dp))
        .graphicsLayer { clip = true; shape = Capsule }
        .drawBehind { if (!c.clean) drawRect(c.capsule, alpha = 0.5f) }.padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        PlusButton(open, createLabel) { open = !open; haptics?.play(if (open) Feel.Rise else Feel.Fall) }
        shortcut?.let { action ->
            GlassCircle(onClick = { open = false; action.onClick() }, tap = null, size = 54.dp,
                surface = appearance.shortcutFill ?: if (c.clean) c.solidPanel else Color.White.copy(alpha = 0.30f),
                tint = appearance.shortcutFill ?: Color.Unspecified, solid = appearance.shortcutFill != null, label = action.label) {
                GlassIcon(action.icon, null, Modifier.size(22.dp), tint = appearance.shortcutInk ?: if (c.clean) c.ink else DockInk)
            }
        }
    }
}

@Composable
private fun PlusButton(open: Boolean, label: String, onClick: () -> Unit) {
    val turn by animateFloatAsState(if (open) 45f else 0f, if (open) GlassMotion.morph() else Fluid.dismiss(), label = "plus")
    Box(
        Modifier.size(58.dp)
            .pressable(onClick, pressedScale = 0.9f, feel = null)
            .graphicsLayer { shadowElevation = 4.dp.toPx(); shape = CircleShape; clip = true }
            .background(Color.White)
            .semantics { contentDescription = label; this.selected = open },
        contentAlignment = Alignment.Center,
    ) { PlusGlyph(DockInk, Modifier.size(22.dp).graphicsLayer { rotationZ = turn }) }
}


@Composable
private fun FanChip(item: CreateAction, index: Int, count: Int, open: Boolean, body: Color) {
    val c = clear
    val p = remember { Animatable(0f) }
    val a = remember { Animatable(0f) }
    var live by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (open) {
            delay(26L * (count - 1 - index))
            live = true
            launch { a.animateTo(1f, Fluid.fade()) }
            p.animateTo(1f, GlassMotion.unfold())
        } else {
            launch { a.animateTo(0f, Fluid.fade()) }
            p.animateTo(0f, Fluid.dismiss())
        }
    }
    if (!live) return
    GlassChip(
        onClick = { if (open) item.onClick() },
        modifier = Modifier.floatingLayer {
            translationY = (1f - p.value) * (28 + 10 * (count - index)).dp.toPx()
            val s = 0.86f + 0.14f * p.value
            scaleX = s
            scaleY = s
            alpha = a.value.coerceIn(0f, 1f)
        },
        height = 54.dp,
        fill = { body },
        contentPadding = PaddingValues(start = 8.dp, end = 22.dp),
        horizontalArrangement = Arrangement.Start,
        blur = 6.dp,
        tap = Feel.Tap,
        label = item.label,
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(item.accent), contentAlignment = Alignment.Center) {
            Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(item.label, style = ClearType.BodyStrong, color = c.ink)
    }
}

@Composable
fun LiveWave(levels: List<Float>, modifier: Modifier) {
    Canvas(modifier) {
        val n = 22
        val gap = 3.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        val recent = levels.takeLast(n)
        val peak = (recent.maxOrNull() ?: 0f).coerceAtLeast(0.08f)
        for (i in 0 until n) {
            val v = recent.getOrNull(recent.size - n + i) ?: 0f
            val h = (size.height * (0.12f + 0.88f * (v / peak))).coerceAtLeast(w)
            drawRoundRect(Color.White, Offset(i * (w + gap), (size.height - h) / 2f), Size(w, h), CornerRadius(w / 2f))
        }
    }
}
