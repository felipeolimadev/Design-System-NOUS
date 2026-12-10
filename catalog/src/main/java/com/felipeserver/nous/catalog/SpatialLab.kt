package com.felipeserver.nous.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.spatial.*

@Composable
internal fun SpatialLab(dark: Boolean, reduce: Boolean, motion: Boolean) {
    var direction by rememberSaveable { mutableStateOf(SpatialDirection.Editorial.name) }
    var product by rememberSaveable { mutableStateOf(NousProductProfile.Editorial.name) }
    var selected by rememberSaveable { mutableStateOf("library") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var compact by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var context by rememberSaveable { mutableStateOf(false) }
    var value by rememberSaveable { mutableFloatStateOf(100f) }
    var text by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("Select a control") }
    val actions = listOf(NousAction("search", "Search", NousIcons.Search), NousAction("save", "Save", NousIcons.Bookmark),
        NousAction("create", "Create", NousIcons.Add))
    val destinations = listOf(NousDestination("home", "Home", NousIcons.Home),
        NousDestination("library", "Library", NousIcons.Bookmark), NousDestination("search", "Search", NousIcons.Search))
    OrganicSpatialTheme(NousProductProfile.valueOf(product), SpatialDirection.valueOf(direction), dark, reduce, motion) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SpatialEditorialHeader("NOUS / EXPERIMENT 01", "Organic Spatial.", "Prototype only — not an approved release.")
            NousSelectField("Product", NousProductProfile.entries.map { it.name to it.name }, product, { product = it })
            NousSelectField("Direction", SpatialDirection.entries.map { it.name to it.name }, direction, { direction = it })
            Box(Modifier.fillMaxWidth().height(420.dp)) {
                SpatialScaffold(top = {
                    SpatialSplitBar(actions, { message = it }, "More", Modifier.padding(8.dp),
                        leading = NousAction("back", "Back", NousIcons.Home), contextLabel = "Workspace")
                }, bottom = {
                    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { SpatialDock(destinations, selected, { selected = it }, "More destinations", compact = compact) }
                        NousFloatingButton(NousIcons.Add, "Create", { expanded = !expanded })
                    }
                }, contextual = {
                    if (context) SpatialContextCapsule("Selected", "Clear", { context = false }, actions, { message = it }, "More")
                }, content = { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SpatialEditorialHeader("COLLECTION / 01", selected.replaceFirstChar { it.uppercase() }, "Content first.")
                        Text(message)
                        NousButton({ context = !context }) { Text("Toggle selection") }
                        NousButton({ compact = !compact }) { Text("Compact dock") }
                    }
                })
            }
            SpatialMorphMenu(expanded, { expanded = it }, "Create", "Close", actions, { message = it })
            SpatialComposer(text, { text = it }, "Search or ask", "Go", { message = text; text = "" },
                actions = actions, onAction = { message = it }, moreLabel = "More")
            SpatialPrecisionDial(value, { value = it }, 50f..400f, 10f, "ISO", "Less", "More", display = { it.toInt().toString() })
            SpatialPrecisionSlider(value, { value = it }, "ISO", range = 50f..400f, display = { it.toInt().toString() })
            SpatialEditorialGrid(feature = {
                SpatialSurface(SpatialMaterial.Mineral, SpatialLayer.Content, Modifier.fillMaxWidth()) {
                    SpatialMetadata("FEATURE", "01", Modifier.padding(16.dp))
                }
            }, secondary = {
                SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
                    SpatialMetadata("READY", "98%", Modifier.padding(16.dp))
                }
            })
            NousButton({ sheet = true }) { Text("Open spatial sheet") }
            SpatialMaterial.entries.forEach { material ->
                SpatialSurface(material, SpatialLayer.Content, Modifier.fillMaxWidth()) { Text(material.name, Modifier.padding(16.dp)) }
            }
        }
        if (sheet) SpatialDetentSheet({ sheet = false }) {
            Text("Spatial sheet", style = MaterialTheme.typography.headlineMedium)
            NousButton({ sheet = false }) { Text("Close") }
        }
    }
}
