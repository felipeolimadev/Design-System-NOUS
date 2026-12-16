package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*
import kotlin.math.roundToInt

@Composable
internal fun SelectionColorsLab(trace: Boolean = false, onExit: () -> Unit) {
    CatalogTheme {
        LabSystemBars(clear.dark)
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Selection colors lab", style = ClearType.Headline, color = clear.ink)
            Text("Independent control fills, not action colors.", color = clear.inkSoft, style = ClearType.Body)
            SelectionSpecimen("Editorial", NousSelectionColors(Color(0xFF416548), Color(0xFF85603B), Color(0xFF486A62)), trace = trace)
            SelectionSpecimen("Spatial", NousSelectionColors(Color(0xFF315C9B), Color(0xFF77518F), Color(0xFF286B86)), trace = trace)
            OutlinedButton(onClick = onExit) { Text("Back to catalog") }
        }
    }
}

@Composable
private fun SelectionSpecimen(name: String, colors: NousSelectionColors, trace: Boolean) {
    var enabled by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(true) }
    var value by remember { mutableFloatStateOf(.65f) }
    val appearance = if (name == "Editorial") {
        if (clear.dark) NousSliderAppearance(
            inactiveTrack = Color(0xFF82949B), thumbFill = Color(0xFFEAF0EE), thumbOutline = Color(0xFFB8D1D6),
        ) else NousSliderAppearance(
            inactiveTrack = Color(0xFF758185), thumbFill = Color(0xFFFDFCF8), thumbOutline = Color(0xFF426572),
        )
    } else NousSliderAppearance()
    ProvideNousSliderAppearance(appearance) {
    ProvideNousSelectionColors(colors) {
        Column(Modifier.fillMaxWidth().background(clear.solidPanel, RoundedCornerShape(20.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(name, style = ClearType.Title, color = clear.ink)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Enabled", color = clear.ink)
                GlassToggle(enabled, {
                    if (trace) android.util.Log.i(ToggleTraceTag, "$name callback from=$enabled to=$it")
                    enabled = it
                }, modifier = Modifier
                    .then(if (trace) Modifier.traceToggleGesture(name) else Modifier)
                    .semantics { contentDescription = "$name toggle" })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Selected", color = clear.ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassRadio(selected, { selected = !selected }, modifier = Modifier.semantics { contentDescription = "$name choice" })
                    GlassTick(selected)
                }
            }
            GlassSlider(value, { value = it }, modifier = Modifier.semantics { contentDescription = "$name adjustment" })
            Text("$name toggle: ${if (enabled) "On" else "Off"} | Choice: ${if (selected) "On" else "Off"} | Value: ${(value*100).roundToInt()}",
                color = clear.inkSoft, style = ClearType.Label)
        }
    }
}
}
