package com.nous.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.kyant.backdrop.GlassDiagnostics
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*
import kotlinx.coroutines.delay

private enum class MaterialCase(val label: String, val material: NousMaterial, val opaque: Boolean = false) {
    Editorial("Editorial", NousMaterial.Editorial),
    Static("Static", NousMaterial.StaticTranslucent),
    Frosted("Frosted", NousMaterial.Frosted),
    Refractive("Refractive", NousMaterial.Refractive),
    Opaque("Opaque fallback", NousMaterial.Refractive, true),
}

@Composable
internal fun MaterialPolicyLab(onExit: () -> Unit) {
    var mode by remember { mutableStateOf(MaterialCase.Editorial) }
    var phase by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Not measured") }
    val source = rememberLayerBackdrop()
    val shape = remember { RoundedCornerShape(24.dp) }
    LaunchedEffect(run) {
        if (run == 0) return@LaunchedEffect
        phase = 0
        delay(650)
        GlassDiagnostics.start()
        try {
            repeat(8) { phase = it + 1; delay(250) }
            delay(350)
            val stats = GlassDiagnostics.stop()
            result = "Mode: ${mode.name} | Capture: ${stats["BackdropCapture"]} | Native: ${stats["NativeEffectCreate"]} | Lens: ${stats["LensUniformBatch"]} | Source: ${stats["StageCapture"]}"
        } finally {
            GlassDiagnostics.stop()
            busy = false
        }
    }
    NousTheme {
        LabSystemBars(clear.dark)
        val dark = clear.dark
        val solid = if (dark) Color(0xFF24323C) else Color(0xFFF4F0E7)
        val wash = solid.copy(alpha = .75f)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Material policy lab", color = clear.ink, style = ClearType.Headline)
            Text("Same content and shape; distinct rendering paths.", color = clear.ink)
            MaterialCase.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { entry ->
                        Button(enabled = !busy, modifier = Modifier.weight(1f), onClick = {
                            mode = entry; busy = true; result = "Running"; run++
                        }) { Text("Run ${entry.label}") }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(64.dp)) {
                Text(result, color = clear.ink, style = ClearType.Label)
            }
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                Canvas(Modifier.matchParentSize().layerBackdrop(source)) {
                    drawRect(Color(0xFF193E5B))
                    val band = size.width / 10f
                    repeat(13) { i ->
                        val x = (i - 1) * band + (phase % 5) * band / 5f
                        drawRect(if (i % 2 == 0) Color(0xFF76C9BC) else Color(0xFFECBA79),
                            Offset(x, 0f), Size(band * .55f, size.height))
                    }
                    repeat(8) { i ->
                        val y = size.height * (i + 1) / 9f
                        drawLine(Color.White.copy(alpha = .8f), Offset(0f, y), Offset(size.width, y), 3f)
                    }
                }
                CompositionLocalProvider(LocalBackdrop provides source) {
                    Box(Modifier.align(Alignment.Center).size((248 + phase % 2 * 4).dp, 176.dp)
                        .nousMaterial(mode.material, shape, wash, solid, 12.dp,
                            styleOverride = GlassStyle.Default.copy(tint = 1f), forceOpaque = mode.opaque),
                        contentAlignment = Alignment.Center) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Quiet surfaces", color = clear.ink, style = ClearType.Title)
                            Text("Content remains the focus.", color = clear.ink, style = ClearType.Body)
                        }
                    }
                }
            }
            OutlinedButton(onClick = onExit, enabled = !busy) { Text("Back to catalog") }
        }
    }
}
