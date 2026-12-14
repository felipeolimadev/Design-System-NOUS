package com.nous.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Catalog() }
    }
}
@Composable
private fun Catalog() {
    var dark by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var value by remember { mutableFloatStateOf(.5f) }
    var selected by remember { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    NousTheme(if (dark) ThemeChoice.Dark else ThemeChoice.Light) {
        GlassStage(
            wallpaper = { Aurora(AuroraMoods.Desk, Modifier.fillMaxSize()) },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("NOUS", style = ClearType.Display, color = clear.ink)
                    Text("Artefact foundation", style = ClearType.Body, color = clear.ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassPill(onClick = { dark = !dark }) { Text("Theme", color = LocalGlassInk.current) }
                        MorphButton(items = listOf(GlassMenuItem("Dialog") { dialog = true }, GlassMenuItem("Sheet") { sheet = true }), label = "More") { Text("···", color = LocalGlassInk.current) }
                    }
                    GlassPanel {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            GlassToggle(checked, { checked = it })
                            GlassSlider(value, { value = it })
                            GlassTabs(listOf(GlassTab("One", accent = Candy.Sky), GlassTab("Two", accent = Candy.Mint), GlassTab("Three", accent = Candy.Grape)), selected, { selected = it })
                            GlassTextAction("Open sheet", { sheet = true }, primary = true)
                            GlassTextAction("Open dialog", { dialog = true })
                            GlassLoader()
                        }
                    }
                    if (sheet) GlassSheet(onDismiss = { sheet = false }, title = "Sheet") { Text("Glass sheet", color = clear.ink) }
                    if (dialog) GlassDialog(onDismiss = { dialog = false }, title = "Glass dialog", confirm = "Done", onConfirm = { dialog = false })
                }
            },
            chrome = {},
        )
    }
}
