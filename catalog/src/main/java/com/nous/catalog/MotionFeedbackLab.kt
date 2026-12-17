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
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

@Composable
internal fun MotionFeedbackLab(onExit: () -> Unit) {
    val activity = LocalView.current.context.findActivity()
    var compact by remember {
        mutableStateOf(activity?.intent?.getBooleanExtra("motion_adaptive_lab", false) == true)
    }
    var compactExternal by remember {
        mutableStateOf(activity?.intent?.getBooleanExtra("motion_external_lab", false) == true)
    }
    if (compactExternal) {
        ExternalMotionSpecimen(
            onExit = onExit, onFullLab = { compactExternal = false },
            forceCanvas = activity?.intent?.getBooleanExtra("motion_external_canvas", false) == true,
        )
        return
    }
    if (compact) {
        AdaptiveMotionSpecimen(onExit = onExit, onFullLab = { compact = false })
        return
    }
    var elegant by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(true) }
    var opticalSpecimen by remember { mutableStateOf(false) }
    var waveEvent by remember { mutableLongStateOf(0L) }
    var waveSequence by remember { mutableLongStateOf(0L) }
    var waveBackend by remember { mutableStateOf<NousWaveBackend?>(null) }
    var external by remember { mutableStateOf(false) }
    var externalVisible by remember { mutableStateOf(true) }
    var externalBeamEnabled by remember { mutableStateOf(true) }
    var externalWaveEnabled by remember { mutableStateOf(true) }
    var externalState by remember { mutableStateOf(NousTransientFeedbackState.Processing) }
    var externalOperation by remember { mutableLongStateOf(100L) }
    var externalDismisses by remember { mutableIntStateOf(0) }
    var externalMorphs by remember { mutableIntStateOf(0) }
    var interruptEvent by remember { mutableIntStateOf(0) }
    var operation by remember { mutableLongStateOf(1L) }
    var feedback by remember { mutableStateOf(NousTransientFeedbackState.Processing) }
    var dismissed by remember { mutableIntStateOf(0) }
    var fallback by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    val initialClean = LocalCatalogAppearance.current.clean
    var clean by remember { mutableStateOf(initialClean) }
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
    CatalogTheme(cleanAppearance = clean) {
        LabSystemBars(clear.dark)
        val p = catalogEditorialPalette()
        val card = RoundedCornerShape(22.dp)
        val field = RoundedRectangle(16.dp)
        val beamPreset = if (elegant) NousBeamPreset.Elegant else NousBeamPreset.Reference
        val wavePreset = if (elegant) NousWavePreset.Elegant else NousWavePreset.ReferenceCenter
        val style = (if (elegant) NousBeamStyle.Elegant else NousBeamStyle.ReferenceLarge).copy(
            speed = if (fast) 1.8f else 1f,
            direction = if (reverse) NousBeamDirection.CounterClockwise else NousBeamDirection.Clockwise,
        )
        ProvideNousMorphMotion(if (reduced) NousMorphMotion.Reduced else NousMorphMotion.FollowSystem) {
            GlassStage(wallpaper = { CatalogEditorialBackdrop() }, screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Motion feedback", style = ClearType.Headline, color = p.ink)
                    GlassTextAction("Adaptive specimen", { compact = true }, Modifier.fillMaxWidth())
                    GlassTextAction(if (opticalSpecimen) "Show lifecycle" else "Show optical specimen",
                        { opticalSpecimen = !opticalSpecimen; waveEvent = 0L; external = false }, Modifier.fillMaxWidth())
                    GlassTextAction(if (elegant) "Style: Elegant" else "Style: Reference", {
                        elegant = !elegant; waveBackend = null; waveEvent = 0L
                    }, Modifier.fillMaxWidth())
                    if (opticalSpecimen) {
                        GlassTextAction(if (external) "Show reference optics" else "Show external lifecycle",
                            { external = !external }, Modifier.fillMaxWidth())
                        if (external) {
                            Text("External morphs $externalMorphs · Dismissed $externalDismisses", style = ClearType.Body, color = p.secondary)
                            NousTransientFeedback(externalOperation, externalState, { externalDismisses++ },
                                dismissalMode = NousFeedbackDismissalMode.External,
                                optics = NousFeedbackOptics(
                                    beamEnabled = externalBeamEnabled, waveEnabled = externalWaveEnabled,
                                    beamPreset = beamPreset,
                                    beamColor = if (elegant) p.accent else androidx.compose.ui.graphics.Color.Unspecified,
                                    wavePalette = if (elegant) NousWavePalette.ProductTint else NousWavePalette.ReferenceGreen,
                                    waveReferenceUnits = !elegant, waveLightSurface = !clear.dark,
                                ),
                                visible = externalVisible, surfaceColor = p.panel, accentColor = p.accent,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                morphAlignment = Alignment.BottomCenter,
                                beamStyle = style, waveStyle = if (elegant) NousWaveStyle.Elegant else NousWaveStyle.ReferenceCenter, forceCanvas = fallback,
                                onMorphComplete = { _, _ -> externalMorphs++ },
                                processingContent = { Text("External processing", Modifier.width(250.dp).padding(24.dp), color = p.ink) },
                                successContent = { Text("External saved", Modifier.padding(16.dp), color = p.ink) },
                                queuedContent = { Text("External queued", Modifier.padding(16.dp), color = p.ink) },
                                errorContent = { Text("External failed", Modifier.padding(20.dp), color = p.ink) })
                            GlassTextAction(if (externalBeamEnabled) "External beam: On" else "External beam: Off",
                                { externalBeamEnabled = !externalBeamEnabled }, Modifier.fillMaxWidth())
                            GlassTextAction(if (externalWaveEnabled) "External wave: On" else "External wave: Off",
                                { externalWaveEnabled = !externalWaveEnabled }, Modifier.fillMaxWidth())
                            GlassTextAction("External confirm", { externalState = NousTransientFeedbackState.Success }, Modifier.fillMaxWidth())
                            GlassTextAction("External queue", { externalState = NousTransientFeedbackState.Queued }, Modifier.fillMaxWidth())
                            GlassTextAction("External hide", { externalVisible = false }, Modifier.fillMaxWidth())
                            GlassTextAction("External reset", { externalOperation++; externalState = NousTransientFeedbackState.Processing; externalVisible = true }, Modifier.fillMaxWidth())
                        } else {
                        Text(if (elegant) "Wave optics · Elegant 1.15 s" else "Wave optics · original Center 4.18 s", style = ClearType.Label, color = p.accent)
                        Box(Modifier.fillMaxWidth().height(160.dp)
                            .semantics { contentDescription = "Wave target" }
                            .nousDistortionWave(waveEvent.takeIf { it != 0L }, preset = wavePreset,
                                origin = Offset(.35f,.5f), shape = card,
                                lightSurface = !clear.dark, forceCanvas = fallback,
                                onBackendUsed = { waveBackend = it })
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
                            Column(Modifier.align(Alignment.Center).padding(14.dp)
                                .background(p.panel, RoundedCornerShape(10.dp)).padding(10.dp)) {
                                Text("Article saved", style = ClearType.Title, color = p.ink)
                                Text("Offline copy • ready to read", style = ClearType.Body, color = p.secondary)
                            }
                        }
                        GlassTextAction("Replay wave", { waveBackend = null; waveSequence++; waveEvent = waveSequence }, Modifier.fillMaxWidth())
                        GlassTextAction(if (fallback) "Canvas fallback" else "Automatic backend",
                            { fallback = !fallback }, Modifier.fillMaxWidth())
                        GlassTextAction(if (reduced) "Reduced motion" else "Follow system motion",
                            { reduced = !reduced }, Modifier.fillMaxWidth())
                        Text("Last wave renderer: ${waveBackend?.name ?: "None"}",
                            style = ClearType.Body, color = p.secondary)
                        Text(if (elegant) "Elegant: narrow front, single optical sample, product tint." else "Reference timing, green palette, content and grid; Canvas is non-optical.",
                            style = ClearType.Body, color = p.secondary)
                        }
                    } else {
                    Text("01  /  TRANSIENT FEEDBACK", style = ClearType.Label, color = p.accent)
                    Text("Demo operation $operation · Dismissed $dismissed", style = ClearType.Body, color = p.secondary)
                    NousTransientFeedback(operation, feedback, { dismissed++ },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        surfaceColor = p.panel, accentColor = p.accent, beamStyle = style,
                        waveStyle = if (elegant) NousWaveStyle.Elegant else NousWaveStyle.Success, forceCanvas = fallback,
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
                    Box(Modifier.fillMaxWidth().background(p.panel, card)
                        .nousActivityBeam(active, card, preset = beamPreset,
                            color = if (elegant) p.accent else androidx.compose.ui.graphics.Color.Unspecified,
                            style = style, forceCanvas = fallback)
                        .border(1.dp, p.line, card).padding(20.dp)) {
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
                    GlassTextAction("External specimen", { compactExternal = true }, Modifier.fillMaxWidth())
                    GlassTextAction("Back to catalog", onExit, Modifier.fillMaxWidth())
                }
            }, chrome = {})
        }
    }
}


/** Isolated real Adaptive host; reported motion exercises Moving, not thermal or frame pressure. */
@Composable
private fun AdaptiveMotionSpecimen(onExit: () -> Unit, onFullLab: () -> Unit) {
    var moving by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(false) }
    var event by remember { mutableLongStateOf(0L) }
    var backendHistory by remember { mutableStateOf(emptyList<NousWaveBackend>()) }
    var reduced by remember { mutableStateOf(false) }
    BackHandler(onBack = onExit)
    CatalogTheme {
        LabSystemBars(clear.dark)
        val p = catalogEditorialPalette()
        val shape = RoundedCornerShape(22.dp)
        GlassPerformanceHost(profile = GlassPerformanceProfile.Adaptive, window = null) {
            GlassPerformanceMotion { moving }
            val level = currentGlassQualityLevel()
            ProvideNousMorphMotion(if (reduced) NousMorphMotion.Reduced else NousMorphMotion.FollowSystem) {
                Column(Modifier.fillMaxSize().background(p.panel).statusBarsPadding()
                    .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Adaptive motion specimen", style = ClearType.Headline, color = p.ink)
                    Text("Level: ${level.name}", style = ClearType.Title, color = p.ink)
                    Text("Controlled motion signal; no window metrics or thermal injection.", color = p.secondary)
                    Box(Modifier.fillMaxWidth().height(120.dp).clip(shape)
                        .nousDistortionWave(event.takeIf { it != 0L }, preset = NousWavePreset.ReferenceCenter,
                            shape = shape, lightSurface = !clear.dark,
                            onBackendUsed = { backendHistory = (backendHistory + it).takeLast(8) })
                        .background(p.panel, shape)
                        // The beam draws over content, so the border must be inside it.
                        .nousActivityBeam(active, shape, preset = NousBeamPreset.Reference)
                        .border(1.dp, p.line, shape),
                        contentAlignment = Alignment.Center) {
                        Text(if (active) "Processing specimen" else "Confirmation specimen", color = p.ink)
                    }
                    Text("Wave backends: " + backendHistory.joinToString(" → ") { it.name }.ifEmpty { "None" },
                        color = p.ink)
                    OutlinedButton(onClick = { moving = !moving }) {
                        Text(if (moving) "End reported motion" else "Report motion")
                    }
                    OutlinedButton(onClick = { active = !active }) {
                        Text(if (active) "Stop beam" else "Start beam")
                    }
                    OutlinedButton(onClick = { active = false; backendHistory = emptyList(); event++ }) {
                        Text("Confirm wave")
                    }
                    OutlinedButton(onClick = { reduced = !reduced }) {
                        Text(if (reduced) "Reduced motion" else "Follow system motion")
                    }
                    OutlinedButton(onClick = onFullLab) { Text("Full motion lab") }
                    OutlinedButton(onClick = onExit) { Text("Back to catalog") }
                }
            }
        }
    }
}


/** Isolated consumer-style card using the actual External wrapper and its optical gates. */
@Composable
private fun ExternalMotionSpecimen(onExit: () -> Unit, onFullLab: () -> Unit, forceCanvas: Boolean) {
    var operation by remember { mutableLongStateOf(1L) }
    var state by remember { mutableStateOf(NousTransientFeedbackState.Processing) }
    var visible by remember { mutableStateOf(true) }
    var beamEnabled by remember { mutableStateOf(true) }
    var waveEnabled by remember { mutableStateOf(true) }
    var elegant by remember { mutableStateOf(false) }
    var reduced by remember { mutableStateOf(false) }
    var morphs by remember { mutableIntStateOf(0) }
    var dismisses by remember { mutableIntStateOf(0) }
    var backends by remember { mutableStateOf(emptyList<NousWaveBackend>()) }
    fun newOperation(target: NousTransientFeedbackState, beam: Boolean, wave: Boolean) {
        operation++
        state = target
        visible = true
        beamEnabled = beam
        waveEnabled = wave
        morphs = 0
        dismisses = 0
        backends = emptyList()
    }
    BackHandler(onBack = onExit)
    CatalogTheme {
        LabSystemBars(clear.dark)
        val p = catalogEditorialPalette()
        ProvideNousMorphMotion(if (reduced) NousMorphMotion.Reduced else NousMorphMotion.FollowSystem) {
            Column(Modifier.fillMaxSize().background(p.ground).statusBarsPadding()
                .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("External motion specimen", style = ClearType.Headline, color = p.ink)
                Text(if (forceCanvas) "Diagnostic Canvas" else "Automatic renderer", color = p.secondary)
                Text("Operation $operation · Morphs $morphs · Dismissed $dismisses", color = p.ink)
                Text("Wave backends: " + backends.joinToString(" → ") { it.name }.ifEmpty { "None" }, color = p.secondary)
                val optics = NousFeedbackOptics(
                    beamEnabled = beamEnabled, waveEnabled = waveEnabled,
                    beamPreset = if (elegant) NousBeamPreset.Elegant else NousBeamPreset.Reference,
                    beamColor = if (elegant) p.accent else androidx.compose.ui.graphics.Color.Unspecified,
                    wavePalette = if (elegant) NousWavePalette.ProductTint else NousWavePalette.ReferenceGreen,
                    waveReferenceUnits = !elegant, waveLightSurface = !clear.dark,
                )
                Box(Modifier.fillMaxWidth().heightIn(min = 104.dp), contentAlignment = Alignment.Center) {
                    NousTransientFeedback(operation, state, { dismisses++ },
                        dismissalMode = NousFeedbackDismissalMode.External, optics = optics,
                        forceCanvas = forceCanvas, visible = visible, surfaceColor = p.panel, accentColor = p.accent,
                        waveStyle = if (elegant) NousWaveStyle.Elegant else NousWaveStyle.ReferenceCenter,
                        onMorphComplete = { id, _ -> if (id == operation) morphs++ },
                        onWaveBackendUsed = { backends = (backends + it).takeLast(8) },
                        processingContent = {
                            Column(Modifier.width(260.dp).padding(18.dp)) {
                                Text(if (beamEnabled) "Saving specimen" else "Waiting specimen", color = p.ink, style = ClearType.Title)
                                Text("Simulated operation · external owner", color = p.secondary)
                            }
                        },
                        successContent = { Text("Saved specimen", Modifier.padding(18.dp), color = p.ink) },
                        queuedContent = { Text("Queued · not saved", Modifier.padding(18.dp), color = p.ink) },
                        errorContent = { Text("Failed specimen", Modifier.padding(18.dp), color = p.ink) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { newOperation(NousTransientFeedbackState.Processing, true, true) }) { Text("New operation") }
                    OutlinedButton(onClick = { beamEnabled = false }) { Text("Wait") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { state = NousTransientFeedbackState.Queued }) { Text("Queue") }
                    OutlinedButton(onClick = { state = NousTransientFeedbackState.Success }) { Text("Confirm") }
                }
                OutlinedButton(onClick = { newOperation(NousTransientFeedbackState.Success, false, false) }) {
                    Text("Restore success")
                }
                OutlinedButton(onClick = { waveEnabled = !waveEnabled }) {
                    Text(if (waveEnabled) "Wave gate: On" else "Wave gate: Off")
                }
                OutlinedButton(onClick = { visible = !visible }) { Text(if (visible) "Hide feedback" else "Show feedback") }
                OutlinedButton(onClick = { elegant = !elegant }) { Text(if (elegant) "Style: Elegant" else "Style: Reference") }
                OutlinedButton(onClick = { reduced = !reduced }) { Text(if (reduced) "Reduced motion" else "Follow system motion") }
                OutlinedButton(onClick = onFullLab) { Text("Full motion lab") }
                OutlinedButton(onClick = onExit) { Text("Back to catalog") }
            }
        }
    }
}
