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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.GlassDiagnostics
import com.kyant.backdrop.GlassExperiments
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.theme.clear
import kotlinx.coroutines.delay

/** Isolated A/B: change only the wash callback, then change observed optical state.
 * No stage-reuse or effect-cache experiment participates in either measurement.
 */
@Composable
internal fun EffectInvalidationLab(onExit: () -> Unit) {
    var candidate by remember { mutableStateOf(false) }
    var washPhase by remember { mutableIntStateOf(0) }
    val radius = remember { mutableIntStateOf(6) }
    var run by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Not measured") }
    val source = rememberLayerBackdrop()
    val shape: () -> Shape = remember { { RoundedCornerShape(28.dp) } }
    val effects: BackdropEffectScope.() -> Unit = remember {
        { blur(radius.intValue.dp.toPx()); lens(14.dp.toPx(), 28.dp.toPx()) }
    }
    LaunchedEffect(run) {
        if (run == 0) return@LaunchedEffect
        val previous = GlassDiagnostics.experiments
        try {
            GlassDiagnostics.configure(GlassExperiments(selectiveInvalidation = candidate))
            washPhase = 0
            radius.intValue = 6
            delay(650)
            GlassDiagnostics.start()
            repeat(8) { washPhase = it + 1; delay(250) }
            delay(350)
            val washStats = GlassDiagnostics.stop()
            GlassDiagnostics.start()
            repeat(4) { radius.intValue = 7 + it * 2; delay(250) }
            delay(350)
            val opticalStats = GlassDiagnostics.stop()
            result = "Wash updates: ${washStats["EffectUpdate"]} | Optical updates: ${opticalStats["EffectUpdate"]} | Wash native: ${washStats["NativeEffectCreate"]} | Optical native: ${opticalStats["NativeEffectCreate"]}"
        } finally {
            GlassDiagnostics.stop()
            GlassDiagnostics.configure(previous)
            busy = false
        }
    }
    NousTheme {
        LabSystemBars(clear.dark)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Effect invalidation lab", color = clear.ink)
            Text("Eight wash changes, then four blur changes. Same lens and background.", color = clear.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy, onClick = { candidate = false; busy = true; result = "Running"; run++ }) { Text("Run baseline") }
                Button(enabled = !busy, onClick = { candidate = true; busy = true; result = "Running"; run++ }) { Text("Run candidate") }
            }
            Text(result, color = clear.ink)
            val tint = if (washPhase % 2 == 0) Color(0xFF6EACD0).copy(alpha = .25f)
                else Color(0xFFE2AE7A).copy(alpha = .35f)
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                Canvas(Modifier.matchParentSize().layerBackdrop(source)) {
                    drawRect(Color(0xFF193E5B))
                    val band = size.width / 7f
                    repeat(8) { i ->
                        drawRect(if (i % 2 == 0) Color(0xFF76C9BC) else Color(0xFFECBA79),
                            Offset(i * band, 0f), Size(band * .55f, size.height))
                    }
                    repeat(5) { i ->
                        drawLine(Color.White.copy(alpha = .8f), Offset(0f, size.height * (i + 1) / 6f),
                            Offset(size.width, size.height * (i + 1) / 6f), 3f)
                    }
                }
                Box(Modifier.align(Alignment.Center).size(250.dp, 180.dp)
                    .drawPlainBackdrop(source, shape, effects, onDrawSurface = { drawRect(tint) }))
            }
            Text("The candidate must skip unnecessary effect updates, but still update when blur changes.", color = clear.ink)
            OutlinedButton(onClick = onExit, enabled = !busy) { Text("Back to catalog") }
        }
    }
}
