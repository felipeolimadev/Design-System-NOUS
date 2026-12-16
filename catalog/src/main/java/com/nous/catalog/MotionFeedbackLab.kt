package com.nous.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

@Composable
internal fun MotionFeedbackLab(onExit: () -> Unit) {
    var active by remember { mutableStateOf(true) }
    var opticalSpecimen by remember { mutableStateOf(false) }
    var waveEvent by remember { mutableLongStateOf(0L) }
    var interruptEvent by remember { mutableIntStateOf(0) }
    var operation by remember { mutableLongStateOf(1L) }
    var feedback by remember { mutableStateOf(NousTransientFeedbackState.Processing) }
    var dismissed by remember { mutableIntStateOf(0) }
    var fallback by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    var clean by remember { mutableStateOf(false) }
    var reverse by remember { mutableStateOf(false) }
    var fast by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    LaunchedEffect(interruptEvent) {
        if (interruptEvent != 0) {
            delay(250)
            operation++
            feedback = NousTransientFeedbackState.Processing
        }
    }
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
                    GlassTextAction(if (opticalSpecimen) "Show lifecycle" else "Show optical specimen",
                        { opticalSpecimen = !opticalSpecimen; waveEvent = 0L }, Modifier.fillMaxWidth())
                    if (opticalSpecimen) {
                        Text("Wave optics · slowed diagnostic", style = ClearType.Label, color = p.accent)
                        Box(Modifier.fillMaxWidth().height(160.dp)
                            .semantics { contentDescription = "Wave target" }
                            .nousDistortionWave(waveEvent.takeIf { it != 0L }, origin = Offset(.35f,.5f),
                                shape = card, style = NousWaveStyle.Success.copy(durationMillis = 2800),
                                color = p.accent, forceCanvas = fallback)
                            .background(p.panel, card).border(1.dp,p.line,card)) {
                            Canvas(Modifier.fillMaxSize().padding(14.dp)) {
                                val step = 12.dp.toPx()
                                var x = 0f
                                while (x < size.width) {
                                    drawLine(p.ink.copy(alpha=.65f),Offset(x,0f),Offset(x,size.height),1.5.dp.toPx())
                                    x += step
                                }
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(p.accent.copy(alpha=.65f),Offset(0f,y),Offset(size.width,y),1.dp.toPx())
                                    y += step
                                }
                            }
                        }
                        GlassTextAction("Replay wave", { waveEvent++ }, Modifier.fillMaxWidth())
                        GlassTextAction(if (fallback) "Canvas fallback" else "Automatic backend",
                            { fallback = !fallback }, Modifier.fillMaxWidth())
                        GlassTextAction(if (reduced) "Reduced motion" else "Follow system motion",
                            { reduced = !reduced }, Modifier.fillMaxWidth())
                        Text("Same preset amplitude and decay; duration 2800 ms for inspection only.",
                            style = ClearType.Body, color = p.secondary)
                    } else {
                    Text("01  /  TRANSIENT FEEDBACK", style = ClearType.Label, color = p.accent)
                    Text("Demo operation $operation · Dismissed $dismissed", style = ClearType.Body, color = p.secondary)
                    NousTransientFeedback(operation, feedback, { dismissed++ },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        surfaceColor = p.panel, accentColor = p.accent, forceCanvas = fallback,
                        processingContent = {
                            Column(Modifier.width(264.dp).padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Saving specimen", color = p.ink, style = ClearType.Title)
                                Text("Processing · simulated operation", color = p.secondary, style = ClearType.Body)
                            }
                        },
                        successContent = {
                            Row(Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlassIcon(LucideIcons.Check, null, Modifier.size(20.dp), tint = p.accent)
                                Text("Saved specimen", color = p.ink, style = ClearType.BodyStrong)
                            }
                        },
                        errorContent = {
                            Column(Modifier.width(264.dp).padding(18.dp)) {
                                Text("Capture failed", color = p.ink, style = ClearType.Title)
                                GlassTextAction("Retry specimen", { feedback = NousTransientFeedbackState.Processing })
                            }
                        },
                        queuedContent = {
                            Text("Queued · not saved", Modifier.padding(20.dp), color = p.ink, style = ClearType.BodyStrong)
                        }
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTextAction("New operation", { operation++; feedback = NousTransientFeedbackState.Processing }, Modifier.weight(1f))
                        GlassTextAction("Confirm success", { feedback = NousTransientFeedbackState.Success }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTextAction("Queue specimen", { feedback = NousTransientFeedbackState.Queued }, Modifier.weight(1f))
                        GlassTextAction("Fail specimen", { feedback = NousTransientFeedbackState.Error }, Modifier.weight(1f))
                    }
                    GlassTextAction(if (fallback) "Canvas fallback" else "Automatic backend", { fallback = !fallback }, Modifier.fillMaxWidth())
                    GlassTextAction(if (reduced) "Reduced motion" else "Follow system motion", { reduced = !reduced }, Modifier.fillMaxWidth())
                    GlassTextAction("Interrupt success", {
                        operation++; feedback = NousTransientFeedbackState.Success; interruptEvent++
                    }, Modifier.fillMaxWidth())
                    Text("02  /  ACTIVITY BEAM", style = ClearType.Label, color = p.accent)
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
                    GlassTextAction(if (clean) "Reduced transparency" else "Optical material", { clean = !clean }, Modifier.fillMaxWidth())
                    GlassTextAction(if (reverse) "Counter-clockwise" else "Clockwise", { reverse = !reverse }, Modifier.fillMaxWidth())
                    GlassTextAction(if (fast) "Speed: 1.8x" else "Speed: 1x", { fast = !fast }, Modifier.fillMaxWidth())
                    }
                    GlassTextAction("Back to catalog", onExit, Modifier.fillMaxWidth())
                }
            }, chrome = {})
        }
    }
}
