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
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.drawPlainBackdropSharedExport
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.theme.clear
import kotlinx.coroutines.delay

/** Deterministic isolated optical specimen. Controls are a measurement harness, not DS components. */
@Composable
internal fun ExportCaptureLab(onExit: () -> Unit) {
    var phase by remember { mutableIntStateOf(0) }
    var candidate by remember { mutableStateOf(false) }
    var run by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Not measured") }
    val source = rememberLayerBackdrop()
    val exported = rememberLayerBackdrop()
    val shape = remember { RoundedCornerShape(28.dp) }
    val smallShape = remember { RoundedCornerShape(20.dp) }
    LaunchedEffect(run) {
        if (run == 0) return@LaunchedEffect
        phase = 0
        delay(500)
        GlassDiagnostics.start()
        try {
            repeat(8) { index -> phase = index + 1; delay(220) }
            delay(350)
        } finally {
            val stats = GlassDiagnostics.stop()
            result = "Captures: ${stats["BackdropCapture"]} | Exports: ${stats["ExportCapture"]} | Reused: ${stats["ExportBackdropReuse"]}"
            busy = false
        }
    }
    NousTheme {
        LabSystemBars(clear.dark)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Optical export lab", color = clear.ink)
            Text("Same source, same geometry sequence, eight background steps.", color = clear.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy, onClick = { candidate = false; busy = true; result = "Running"; run++ }) { Text("Run baseline") }
                Button(enabled = !busy, onClick = { candidate = true; busy = true; result = "Running"; run++ }) { Text("Run candidate") }
            }
            Text(result, color = clear.ink)
            Box(Modifier.fillMaxWidth().height(330.dp)) {
                Canvas(Modifier.matchParentSize().layerBackdrop(source)) {
                    drawRect(Color(0xFF193E5B))
                    val band = size.width / 7f
                    repeat(10) { i ->
                        val x = (i - 1) * band + (phase % 5) * band / 5f
                        drawRect(if (i % 2 == 0) Color(0xFF76C9BC) else Color(0xFFECBA79),
                            Offset(x, 0f), Size(band * .55f, size.height))
                    }
                    repeat(5) { i ->
                        drawLine(Color.White.copy(alpha = .8f), Offset(0f, size.height * (i + 1) / 6f),
                            Offset(size.width, size.height * (i + 1) / 6f), 3f)
                    }
                }
                val optical = if (candidate) Modifier.drawPlainBackdropSharedExport(
                    backdrop = source, shape = { shape }, effects = { blur(6.dp.toPx()); lens(14.dp.toPx(), 28.dp.toPx()) },
                    exportedBackdrop = exported,
                ) else Modifier.drawPlainBackdrop(
                    backdrop = source, shape = { shape }, effects = { blur(6.dp.toPx()); lens(14.dp.toPx(), 28.dp.toPx()) },
                    exportedBackdrop = exported,
                )
                Box(Modifier.align(Alignment.Center).size((250 + (phase % 4) * 4).dp, 180.dp).then(optical))
                Box(Modifier.align(Alignment.Center).offset(x = 40.dp, y = 26.dp).size(120.dp, 80.dp)
                    .drawPlainBackdrop(exported, { smallShape }, { blur(3.dp.toPx()); lens(8.dp.toPx(), 12.dp.toPx()) }))
            }
            Text("The inner lens samples the exported outer surface. Compare the same final phase in both runs.", color = clear.ink)
            OutlinedButton(onClick = onExit, enabled = !busy) { Text("Back to catalog") }
        }
    }
}
