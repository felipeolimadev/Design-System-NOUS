package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

/** Actual window metrics and scroll motion; no injected load or simulated frame times. */
@Composable
internal fun DeadlineQualityLab(onExit: () -> Unit) {
    var profile by remember { mutableStateOf(GlassPerformanceProfile.Quality) }
    val window = LocalView.current.context.findActivity()?.window
    NousTheme {
        val dark = clear.dark
        LabSystemBars(dark)
        GlassDeadlinePerformanceHost(GlassThermalPolicy.ReduceAtSevere, profile, window) {
            val level = currentGlassQualityLevel()
            var observed by remember(profile) { mutableStateOf(emptyList<GlassQualityLevel>()) }
            ObserveGlassQuality { observed = (observed + it).takeLast(8) }
            val scroll = rememberLazyListState()
            GlassPerformanceMotion { scroll.isScrollInProgress }
            GlassStage(
                wallpaper = {
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                        if (dark) listOf(Color(0xFF1F2E39), Color(0xFF45556B), Color(0xFF18252C))
                        else listOf(Color(0xFFDFE5E4), Color(0xFFAFCACB), Color(0xFFE8E3D5))
                    )))
                },
                screens = {
                    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Deadline quality lab", color = clear.ink, style = ClearType.Headline)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassPerformanceProfile.entries.forEach { choice ->
                                GlassTextAction(choice.name, { profile = choice }, primary = choice == profile,
                                    modifier = Modifier.weight(1f))
                            }
                        }
                        Text("Level: ${level.name}", color = clear.ink, style = ClearType.Title)
                        val thermalStatus = currentGlassThermalStatus()
                        val thermalPressure = currentGlassThermalPressure()
                        Text("Thermal: ${thermalStatus?.toString() ?: "Unavailable"} | Pressure: ${if (thermalPressure) "Yes" else "No"}",
                            color = clear.inkSoft, style = ClearType.Label)
                        Text("Observed: " + observed.joinToString(" → ") { it.name },
                            color = clear.inkSoft, style = ClearType.Label)
                        Text("Scroll to exercise actual motion and window deadlines.", color = clear.inkSoft, style = ClearType.Body)
                        LazyColumn(state = scroll, modifier = Modifier.weight(1f).glassPerformanceThrottle(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items((1..24).toList()) { index ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Surface " + index.toString().padStart(2,'0'), color = clear.ink, style = ClearType.Title)
                                        Text("Content remains readable while optical complexity changes.", color = clear.ink, style = ClearType.Body)
                                    }
                                }
                            }
                        }
                        OutlinedButton(onClick = onExit) { Text("Back to catalog") }
                    }
                },
                chrome = {},
            )
        }
    }
}
