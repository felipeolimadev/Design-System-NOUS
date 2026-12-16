package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

/** Measure actual legacy disabled behavior before changing library semantics. */
@Composable
internal fun TextActionLab(onExit: () -> Unit) {
    val initialClean = LocalCatalogAppearance.current.clean
    var clean by remember { mutableStateOf(initialClean) }
    var saved by remember { mutableIntStateOf(0) }
    var cancelled by remember { mutableIntStateOf(0) }
    var blocked by remember { mutableIntStateOf(0) }
    var unavailableFocused by remember { mutableStateOf(false) }
    val unavailable = remember { FocusRequester() }
    CatalogTheme(cleanAppearance = clean) {
        val dark = clear.dark
        LabSystemBars(dark)
        GlassStage(
            wallpaper = {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    if (dark) listOf(Color(0xFF18252C), Color(0xFF374A58))
                    else listOf(Color(0xFFE6E9DF), Color(0xFFD6E0EA))
                )))
            },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Text action lab", color = clear.ink, style = ClearType.Headline)
                    Text("Mode: " + if (clean) "Clean" else "Optical", color = clear.inkSoft, style = ClearType.Label)
                    GlassTextAction("Save action", { saved++ }, Modifier.fillMaxWidth(), primary = true)
                    GlassTextAction("Cancel action", { cancelled++ }, Modifier.fillMaxWidth())
                    GlassTextAction("Unavailable action", { blocked++ },
                        Modifier.fillMaxWidth().focusRequester(unavailable)
                            .onFocusChanged { unavailableFocused = it.isFocused },
                        primary = true, enabled = false)
                    Text("Saved: $saved | Cancelled: $cancelled | Blocked: $blocked",
                        color = clear.ink, style = ClearType.Body)
                    Text("Unavailable focus: " + if (unavailableFocused) "Yes" else "No",
                        color = clear.inkSoft, style = ClearType.Label)
                    OutlinedButton(onClick = { unavailable.requestFocus() }) { Text("Focus unavailable") }
                    OutlinedButton(onClick = { clean = !clean }) { Text("Change material") }
                    OutlinedButton(onClick = onExit) { Text("Back to catalog") }
                }
            }, chrome = {},
        )
    }
}
