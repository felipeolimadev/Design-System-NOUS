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
import com.kyant.backdrop.OpticalResolution
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawScaledFrostedBackdrop
import com.kyant.backdrop.drawScaledRefractiveBackdrop
import com.kyant.backdrop.drawScaledDispersiveBackdrop
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.theme.*
import kotlinx.coroutines.delay

/** Compare actual requested layer bounds, not estimated GPU utilization. */
@Composable
internal fun OpticalResolutionLab(refractive: Boolean = false, dispersive: Boolean = false, onExit: () -> Unit) {
    var resolution by remember { mutableStateOf(OpticalResolution.Full) }
    var phase by remember { mutableIntStateOf(0) }
    var run by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Not measured") }
    val source = rememberLayerBackdrop()
    val shape = remember { RoundedCornerShape(28.dp) }
    LaunchedEffect(run) {
        if (run == 0) return@LaunchedEffect
        phase = 0
        delay(650)
        GlassDiagnostics.start()
        try {
            repeat(8) { phase = it + 1; delay(250) }
            delay(350)
            val stats = GlassDiagnostics.stop()
            result = "Scale: ${(resolution.fraction * 100).toInt()} | Captures: ${stats["BackdropCapture"]} | Pixels: ${stats["BackdropCapturePixels"]} | Scaled: ${stats["ScaledBackdropCapture"]} | Logical: ${stats["ScaledBackdropLogicalPixels"]}"
            if (refractive || dispersive) result += " | Lens: ${stats["LensUniformBatch"]}"
            if (dispersive) result += " | Dispersion: ${stats["DispersionUniformBatch"]}"
        } finally {
            GlassDiagnostics.stop()
            busy = false
        }
    }
    NousTheme {
        LabSystemBars(clear.dark)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (dispersive) "Dispersion resolution lab" else if (refractive) "Lens resolution lab" else "Optical resolution lab", color = clear.ink, style = ClearType.Headline)
            Text(if (dispersive) "Logical dispersion thresholds. Native text." else if (refractive) "Single lens. Native text and silhouette." else "Clamp blur only. Native text and silhouette.", color = clear.ink, style = ClearType.Body)
            OpticalResolution.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { mode ->
                        Button(enabled = !busy, modifier = Modifier.weight(1f), onClick = {
                            resolution = mode
                            busy = true
                            result = "Running"
                            run++
                        }) { Text("Run ${(mode.fraction * 100).toInt()}%") }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(if (dispersive) 84.dp else 64.dp)) {
                Text(result, color = clear.ink, style = ClearType.Label)
            }
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                Canvas(Modifier.matchParentSize().layerBackdrop(source)) {
                    drawRect(Color(0xFF193E5B))
                    val band = size.width / 11f
                    repeat(14) { i ->
                        val x = (i - 1) * band + (phase % 5) * band / 5f
                        drawRect(if (i % 2 == 0) Color(0xFF76C9BC) else Color(0xFFECBA79),
                            Offset(x, 0f), Size(band * .55f, size.height))
                    }
                    repeat(8) { i ->
                        val y = size.height * (i + 1) / 9f
                        drawLine(Color.White.copy(alpha = .8f), Offset(0f, y), Offset(size.width, y), 3f)
                    }
                }
                val optical = if (dispersive)
                    Modifier.drawScaledDispersiveBackdrop(source, { shape }, 2.dp, 20.dp, 32.dp, resolution)
                else if (refractive)
                    Modifier.drawScaledRefractiveBackdrop(source, { shape }, 2.dp, 20.dp, 32.dp, resolution)
                else Modifier.drawScaledFrostedBackdrop(source, { shape }, 12.dp, resolution)
                Box(Modifier.align(Alignment.Center).size((248 + phase % 2 * 4).dp, 176.dp)
                    .then(optical),
                    contentAlignment = Alignment.Center) {
                    Text("Native text", style = ClearType.Title, color = Color.White,
                        modifier = Modifier.background(Color(0xB2193E5B), RoundedCornerShape(8.dp)).padding(12.dp))
                }
            }
            Text("The target resolution changes, not the size of the card or foreground.", color = clear.ink)
            OutlinedButton(onClick = onExit, enabled = !busy) { Text("Back to catalog") }
        }
    }
}
