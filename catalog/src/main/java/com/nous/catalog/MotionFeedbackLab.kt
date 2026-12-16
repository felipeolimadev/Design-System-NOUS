package com.nous.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

@Composable
internal fun MotionFeedbackLab(onExit: () -> Unit) {
    var active by remember { mutableStateOf(true) }
    var fallback by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    var clean by remember { mutableStateOf(false) }
    var reverse by remember { mutableStateOf(false) }
    var fast by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    BackHandler(onBack = onExit)
    NousTheme(cleanAppearance = clean) {
        LabSystemBars(clear.dark)
        val p = catalogEditorialPalette()
        val card = RoundedCornerShape(22.dp)
        val field = RoundedRectangle(16.dp)
        val style = NousBeamStyle(
            speed = if (fast) 1.8f else 1f,
            direction = if (reverse) NousBeamDirection.CounterClockwise else NousBeamDirection.Clockwise,
        )
        ProvideNousMorphMotion(if (reduced) NousMorphMotion.Reduced else NousMorphMotion.FollowSystem) {
            GlassStage(wallpaper = { CatalogEditorialBackdrop() }, screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Motion feedback", style = ClearType.Headline, color = p.ink)
                    Text("01  /  ACTIVITY BEAM", style = ClearType.Label, color = p.accent)
                    Text(if (active) "Processing • indeterminate" else "Idle", style = ClearType.Body, color = p.secondary)
                    Box(Modifier.fillMaxWidth().background(p.panel, card).border(1.dp, p.line, card)
                        .nousActivityBeam(active, card, p.accent, style = style, forceCanvas = fallback)
                        .padding(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Preparing content", color = p.ink, style = ClearType.Title)
                            Text("A light trace follows the actual surface.", color = p.secondary, style = ClearType.Body)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassPill(onClick = { active = !active }, shape = CircleShape,
                            modifier = Modifier.weight(1f).nousActivityBeam(active, CircleShape, p.accent, style = style, forceCanvas = fallback)) {
                            Text(if (active) "Pause" else "Start", color = p.ink)
                        }
                        Box(Modifier.size(48.dp).background(p.panel, CircleShape)
                            .nousActivityBeam(active, CircleShape, p.accent, style = style, forceCanvas = fallback),
                            contentAlignment = Alignment.Center) {
                            GlassIcon(LucideIcons.Check, null, Modifier.size(20.dp), tint = p.ink)
                        }
                    }
                    GlassTextField(text, { text = it }, "Example input",
                        Modifier.nousActivityBeam(active, field, p.accent, style = style, forceCanvas = fallback))
                    Text("Rendering", color = p.ink, style = ClearType.Title)
                    GlassTextAction(if (fallback) "Canvas fallback" else "Automatic backend", { fallback = !fallback }, Modifier.fillMaxWidth())
                    GlassTextAction(if (reduced) "Reduced motion" else "Follow system motion", { reduced = !reduced }, Modifier.fillMaxWidth())
                    GlassTextAction(if (clean) "Reduced transparency" else "Optical material", { clean = !clean }, Modifier.fillMaxWidth())
                    GlassTextAction(if (reverse) "Counter-clockwise" else "Clockwise", { reverse = !reverse }, Modifier.fillMaxWidth())
                    GlassTextAction(if (fast) "Speed: 1.8x" else "Speed: 1x", { fast = !fast }, Modifier.fillMaxWidth())
                    GlassTextAction("Back to catalog", onExit, Modifier.fillMaxWidth())
                }
            }, chrome = {})
        }
    }
}
