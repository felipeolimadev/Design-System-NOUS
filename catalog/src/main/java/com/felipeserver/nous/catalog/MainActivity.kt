package com.felipeserver.nous.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.patterns.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { StudioHost { Catalog() } }
    }
}
@Composable
private fun Catalog() {
    var dark by rememberSaveable { mutableStateOf(false) }
    var reduce by rememberSaveable { mutableStateOf(false) }
    var motion by rememberSaveable { mutableStateOf(false) }
    var diffusion by rememberSaveable { mutableFloatStateOf(.72f) }
    var refraction by rememberSaveable { mutableFloatStateOf(.35f) }
    var page by rememberSaveable { mutableStateOf("foundations") }
    val tabs = listOf(NousDestination("foundations", "Foundations", NousIcons.Home),
        NousDestination("components", "Components", NousIcons.Bookmark),
        NousDestination("materials", "Materials", NousIcons.Browser),
        NousDestination("settings", "Settings", NousIcons.Settings))
    NousTheme(dark, reduce, motion, NousGlassStyle(diffusion, refraction)) {
        NousScaffold(content = {
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = NousSpacing.lg).padding(top = NousSpacing.xl, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(NousSpacing.lg)) {
                Text("N O U S   ·   D E S I G N   S Y S T E M", color = NousColors.Olive, style = MaterialTheme.typography.labelSmall)
                NousScreenHeader(tabs.first { it.id == page }.label, "Extensions of the mind.")
                when (page) {
                    "foundations" -> Foundations()
                    "components" -> Components()
                    "materials" -> Materials(diffusion, refraction, { diffusion = it }, { refraction = it })
                    else -> NousSettingsGroup("Appearance") {
                        NousSettingsSwitch("Dark theme", "Preview the dark palette", dark, { dark = it })
                        HorizontalDivider(color = NousColors.Border)
                        NousSettingsSwitch("Reduce transparency", "Use opaque surfaces", reduce, { reduce = it })
                        HorizontalDivider(color = NousColors.Border)
                        NousSettingsSwitch("Reduce motion", "Prefer immediate transitions", motion, { motion = it })
                    }
                }
            }
        }, floatingControls = {
            NousNavigationBar(tabs, page, { page = it }, Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding().padding(NousSpacing.lg).fillMaxWidth(), compact = false)
        })
    }
}
@Composable
private fun Foundations() {
    val p = NousColors.current
    NousCard {
        Text("Palette", style = MaterialTheme.typography.headlineMedium)
        listOf("Canvas" to p.canvas, "Surface" to p.surface, "Ink" to p.ink, "Olive" to p.olive,
            "Clay" to p.clay, "Muted" to p.muted, "Border" to p.border).forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                Box(Modifier.size(42.dp).background(color, NousShapes.control))
                Text(name)
            }
        }
    }
    NousCard {
        Text("Editorial display", style = MaterialTheme.typography.displaySmall)
        Text("Headline medium", style = MaterialTheme.typography.headlineMedium)
        Text("Functional title", style = MaterialTheme.typography.titleMedium)
        Text("Paper-like surfaces and focused, readable text.", style = MaterialTheme.typography.bodyMedium)
        Text("LABEL", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
    }
    NousCard {
        Text("Spacing", style = MaterialTheme.typography.headlineMedium)
        listOf(4, 8, 12, 16, 24, 32, 48).forEach { size ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                Box(Modifier.width(size.dp).height(12.dp).background(NousColors.Olive, NousShapes.compact))
                Text("$size dp")
            }
        }
    }
}
@Composable
private fun Components() {
    var selected by rememberSaveable { mutableStateOf(true) }
    var text by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var dialog by rememberSaveable { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var slider by rememberSaveable { mutableFloatStateOf(.45f) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    NousCard {
        Text("Actions", style = MaterialTheme.typography.headlineMedium)
        NousButton({ dialog = true }, Modifier.fillMaxWidth()) { Text("Primary action") }
        NousButton({ sheet = true }, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Open sheet") }
        NousButton({}, enabled = false) { Text("Disabled") }
        Box { NousIconButton(NousIcons.More, "Show menu", { menu = true })
            NousDropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text("Example item") }, onClick = { menu = false })
            }
        }
        NousFloatingButton(NousIcons.Add, "Add example", { dialog = true })
    }
    NousCard {
        Text("Inputs & selection", style = MaterialTheme.typography.headlineMedium)
        NousTextField(text, { text = it }, "Title", Modifier.fillMaxWidth())
        NousSearchBar(query, { query = it }, "Search", "Clear search")
        NousOptionSurface(selected, { selected = !selected }) { Text(if (selected) "Selected" else "Unselected") }
        NousSettingsSwitch("Enabled", "Selection example", selected, { selected = it })
        Row(verticalAlignment = Alignment.CenterVertically) { NousCheckbox(selected, { selected = it }); Text("Checkbox") }
        NousSlider(slider, { slider = it })
    }
    NousCard {
        Text("Navigation", style = MaterialTheme.typography.headlineMedium)
        NousTabBar(listOf("One", "Two"), tab, { tab = it })
        NousToolbar(listOf(NousToolbarAction("Search", NousIcons.Search), NousToolbarAction("Settings", NousIcons.Settings)), onAction = { dialog = true })
    }
    NousCard { NousEmptyState(NousIcons.Bookmark, "Nothing saved", "An empty state shared by every app.", actionLabel = "Add", onAction = { dialog = true }) }
    if (dialog) NousDialog("Example dialog", "This is a shared confirmation pattern.", "Confirm", "Cancel", { dialog = false }, { dialog = false })
    if (sheet) NousSheet({ sheet = false }) { Column(Modifier.padding(NousSpacing.xl)) { Text("Example sheet", style = MaterialTheme.typography.headlineMedium); NousButton({ sheet = false }) { Text("Close") } } }
}
@Composable
private fun Materials(diffusion: Float, refraction: Float, onDiffusion: (Float) -> Unit, onRefraction: (Float) -> Unit) {
    NousCard {
        Text("Optical settings", style = MaterialTheme.typography.headlineMedium)
        Text("Diffusion: ${(diffusion * 100).toInt()}%")
        NousSlider(diffusion, onDiffusion)
        Text("Refraction: ${(refraction * 100).toInt()}%")
        NousSlider(refraction, onRefraction)
    }
    NousGlassHost(Modifier.fillMaxWidth().height(260.dp), background = {
        Column(Modifier.fillMaxSize()) {
            listOf(NousColors.Olive, NousColors.Clay, NousColors.OliveSoft, NousColors.Ink).forEach { color ->
                Box(Modifier.weight(1f).fillMaxWidth().background(color))
            }
        }
    }, content = {
        Column(Modifier.align(Alignment.Center).padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            NousMaterial.entries.forEach { material ->
                NousGlassSurface(Modifier.fillMaxWidth(), material) {
                    Text(material.name, Modifier.padding(NousSpacing.md), color = NousColors.Ink)
                }
            }
        }
    })
    Text("Regular and Thin sample the colored backdrop on supported devices. Dense and Solid are intentionally opaque.", color = NousColors.Secondary)
}
@Preview(showBackground = true, widthDp = 412, heightDp = 800)
@Composable private fun CatalogPreview() { Catalog() }
