package com.nous.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalView
import com.nous.designsystem.performance.PerformanceLab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*
import kotlinx.coroutines.delay

@Composable
internal fun TabsOpticalLab(onExit: () -> Unit) {
    var candidate by remember { mutableStateOf(false) }
    var phase by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Not measured") }
    var breakdown by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var frames by remember { mutableStateOf("") }
    var identities by remember { mutableStateOf("") }
    var timings by remember { mutableStateOf("") }
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val activity = requireNotNull(LocalView.current.context.findActivity())
    val lab = remember(activity) { PerformanceLab(activity) }
    DisposableEffect(lab) { onDispose { lab.close() } }
    val source = rememberLayerBackdrop()
    val tabs = remember { listOf(
        GlassTab("Read", accent = Color(0xFF647EAA)),
        GlassTab("Notes", accent = Color(0xFFB68564)),
        GlassTab("Index", accent = Color(0xFF589D8B)),
    ) }
    LaunchedEffect(run) {
        if (run == 0) return@LaunchedEffect
        phase = 0
        selected = 0
        delay(1200)
        lab.start(systemTrace = false, profile = "TabsAB", opaque = false, theme = if (dark) "dark" else "light")
        try {
            repeat(6) { i ->
                selected = (i + 1) % 3
                phase = i + 1
                delay(650)
            }
            delay(900)
            lab.stop()
            val sample = withContext(Dispatchers.IO) { TabsFrameSample.read(lab) }
            val stats = sample.engine
            frames = sample.frameLine
            identities = sample.identityLine
            timings = sample.timingLine
            breakdown = "Primary: ${stats["PrimarySourceDraw"]} | Tonal: ${stats["SecondarySourceDraw"]} | Capsule: ${stats["SelectionSourceDraw"]} | Opaque: ${stats["StaticSecondaryDraw"]}"
            area = "Pixels: ${stats["BackdropCapturePixels"]} | Record ns: ${stats["BackdropRecordCpuNs"]}"
            result = "Mode: ${if (candidate) "candidate" else "baseline"} | Captures: ${stats["BackdropCapture"]} | Native: ${stats["NativeEffectCreate"]} | Source: ${stats["StageCapture"]}"
        } finally {
            lab.stop()
            busy = false
        }
    }
    NousTheme {
        LabSystemBars(clear.dark)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tabs optical lab", color = clear.ink, style = ClearType.Headline)
            Text("Same fully opaque selection; six animated changes.", color = clear.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy, onClick = { candidate = false; busy = true; result = "Running"; breakdown = ""; area = ""; frames = ""; identities = ""; timings = ""; run++ }) { Text("Run baseline") }
                Button(enabled = !busy, onClick = { candidate = true; busy = true; result = "Running"; breakdown = ""; area = ""; frames = ""; identities = ""; timings = ""; run++ }) { Text("Run candidate") }
            }
            Column(Modifier.fillMaxWidth().height(190.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(result, color = clear.ink, style = ClearType.Label)
                Text(breakdown, color = clear.ink, style = ClearType.Label)
                Text(area, color = clear.ink, style = ClearType.Label)
                Text(frames, color = clear.ink, style = ClearType.Label)
                Text(identities, color = clear.ink, style = ClearType.Label)
                Text(timings, color = clear.ink, style = ClearType.Label)
            }
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                Canvas(Modifier.matchParentSize().layerBackdrop(source)) {
                    drawRect(Color(0xFF193E5B))
                    val band = size.width / 9f
                    repeat(12) { i ->
                        val x = (i - 1) * band + (phase % 5) * band / 5f
                        drawRect(if (i % 2 == 0) Color(0xFF76C9BC) else Color(0xFFECBA79),
                            Offset(x,0f),Size(band*.55f,size.height))
                    }
                }
                CompositionLocalProvider(LocalBackdrop provides source) {
                    ProvideOpaqueTabSelectionOptimization(candidate) {
                        GlassTabs(tabs, selected, { if (!busy) selected = it },
                            modifier = Modifier.align(Alignment.Center).padding(horizontal = 12.dp).fillMaxWidth(),
                            selectedSurface = Color.White, selectedRestingLens = .35f)
                    }
                }
            }
            Text("The visible row and moving capsule remain optical in both modes.", color = clear.ink)
            OutlinedButton(onClick = onExit, enabled = !busy) { Text("Back to catalog") }
        }
    }
}
