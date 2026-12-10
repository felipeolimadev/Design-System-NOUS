package com.felipeserver.nous.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.motion.*
import com.felipeserver.nous.designsystem.patterns.*

@Composable
internal fun StudioHost(legacy: @Composable () -> Unit) {
    var old by rememberSaveable { mutableStateOf(false) }
    if (old) {
        NousTheme {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                NousButton({ old = false }, Modifier.fillMaxWidth()) { Text("Return to NOUS Studio") }
                Box(Modifier.weight(1f)) { legacy() }
            }
        }
    } else Studio { old = true }
}

@Composable
private fun Studio(onLegacy: () -> Unit = {}) {
    var dark by rememberSaveable { mutableStateOf(false) }
    var reduce by rememberSaveable { mutableStateOf(false) }
    var motion by rememberSaveable { mutableStateOf(false) }
    var scale by rememberSaveable { mutableFloatStateOf(1f) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var profileId by rememberSaveable { mutableStateOf(NousProductProfile.Editorial.name) }
    var page by rememberSaveable { mutableStateOf("Components") }
    val pages = listOf("Foundations", "Components", "Optical Lab", "Motion Lab", "Accessibility Lab", "Product Gallery", "Visual Review", "Performance Lab", "Organic Spatial")
    val density = LocalDensity.current
    NousProductTheme(NousProductProfile.valueOf(profileId), dark, reduce, motion) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, scale),
            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            NousAdaptiveScaffold(top = {
                NousFloatingTopBar("NOUS Studio", Modifier.padding(NousSpacing.sm),
                    trailing = { NousIconButton(NousIcons.Settings, "Legacy catalog", onLegacy) })
            }, content = { padding ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding)
                    .padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
                    NousSelectField("Laboratory", pages.map { it to it }, page, { page = it }, Modifier.fillMaxWidth())
                    NousSettingsSwitch("Dark theme", null, dark, { dark = it })
                    NousSettingsSwitch("Reduce transparency", null, reduce, { reduce = it })
                    NousSettingsSwitch("Reduce motion", null, motion, { motion = it })
                    when (page) {
                        "Foundations" -> FoundationLab()
                        "Components" -> ComponentLab()
                        "Optical Lab" -> OpticalLab()
                        "Motion Lab" -> MotionLab()
                        "Accessibility Lab" -> {
                            Text("Font scale: " + (scale * 100).toInt() + "%")
                            NousSlider(scale, { scale = it }, valueRange = 1f..2f)
                            NousSettingsSwitch("RTL", null, rtl, { rtl = it })
                            FoundationLab()
                            ComponentLab()
                        }
                        "Product Gallery" -> {
                            NousRadioGroup(NousProductProfile.entries.map { it.name to it.name }, profileId, { profileId = it })
                            ProductLab(NousProductProfile.valueOf(profileId))
                        }
                        "Visual Review" -> {
                            Text("Compare the same fixture under the legacy and proposed typography. Real screenshot baselines are reviewed separately.")
                            NousTheme(dark, reduce, motion) { ProductLab(NousProductProfile.Editorial) }
                            ProductLab(NousProductProfile.valueOf(profileId))
                        }
                        "Organic Spatial" -> SpatialLab(dark, reduce, motion)
                        else -> PerformanceLab()
                    }
                }
            })
        }
    }
}

@Composable
private fun FoundationLab() {
    NousCard {
        Text("Organic Editorial", style = MaterialTheme.typography.displaySmall)
        Text("Extensions of the mind.", style = MaterialTheme.typography.headlineMedium)
        Text("A consistent, accessible interface.", style = MaterialTheme.typography.bodyLarge)
        Text("2026 · 0123456789", style = MaterialTheme.typography.labelLarge.copy(fontFamily = NousFonts.Technical))
        listOf("Paper" to NousColors.Canvas, "Ink" to NousColors.Ink, "Olive" to NousColors.Olive,
            "Clay" to NousColors.Clay, "Surface" to NousColors.Surface).forEach { (name, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                Box(Modifier.size(NousSpacing.xxxl).background(color, NousShapes.control))
                Text(name)
            }
        }
        Text("Ink / canvas contrast: " + String.format(java.util.Locale.ROOT, "%.2f:1", NousSemantic.contrast(NousColors.Ink, NousColors.Canvas)))
        NousStatus.entries.forEach { NousStatusBadge(it.name, it) }
        Row(horizontalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
            listOf(NousSymbols.Home, NousSymbols.Search, NousSymbols.Bookmark, NousSymbols.Add,
                NousSymbols.Close, NousSymbols.Check).forEach { Icon(it, null) }
        }
    }
}

@Composable
private fun ComponentLab() {
    var selection by rememberSaveable { mutableStateOf("one") }
    var query by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var number by rememberSaveable { mutableIntStateOf(2) }
    var range by remember { mutableStateOf(0.2f..0.8f) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("Select an action") }
    var dialog by rememberSaveable { mutableStateOf(false) }
    val options = listOf("one" to "First", "two" to "Second", "three" to "Third")
    val actions = listOf(NousAction("search", "Search", NousSymbols.Search),
        NousAction("add", "Add", NousSymbols.Add), NousAction("save", "Save", NousSymbols.Bookmark),
        NousAction("close", "Close", NousSymbols.Close, false))
    NousFloatingTopBar("Component lab", trailing = { NousIconButton(NousSymbols.Add, "Add", { message = "Add" }) })
    NousSplitToolbar(primary = { NousFloatingButton(NousSymbols.Add, "New", { message = "New" }) },
        secondary = { NousIconButton(NousSymbols.Search, "Search", { message = "Search" }) })
    NousActionToolbar(actions, { message = it }, "More", maxVisible = 2)
    NousContextualToolbar("Selected", "Clear selection", { message = "Cleared" }, actions, { message = it }, "More")
    NousCollapsingHeader("Header", "Expanded subtitle", if (expanded) 1f else 0f)
    NousCard {
        Text(message)
        NousSegmentedControl(options, selection, { selection = it })
        NousRadioGroup(options, selection, { selection = it })
        NousSelectField("Choose", options, selection, { selection = it })
        NousChip("Filter", selection == "one", { selection = "one" })
        NousSettingsRow("Increment", description = "Bounded input") { Text(number.toString()) }
        NousStepper(number, 0..5, { number = it }, "Less", "More")
        NousRangeSlider(range, { range = it })
        NousPasswordField(password, { password = it }, "Password", "Show", "Hide", Modifier.fillMaxWidth())
        NousSearchField(query, { query = it }, "Search", "Clear",
            options.filter { it.second.contains(query, true) }, { selection = it }, emptyLabel = "No results")
        NousCommandPalette(query, { query = it }, actions, { message = it }, "Commands", "Clear")
    }
    NousCard {
        NousActionButton("Primary", { message = "Primary" })
        NousActionButton("Loading", {}, loading = true)
        NousActionButton("Destructive", { dialog = true }, variant = NousActionVariant.Destructive)
        NousTooltip("Save item") { NousIconButton(NousSymbols.Bookmark, "Save", { message = "Saved" }) }
        NousSkeleton(Modifier.fillMaxWidth().height(24.dp))
        NousBanner("Offline", "A semantic status banner", NousStatus.Warning)
        NousErrorState(NousSymbols.Close, "Unable to load", "Try again.", "Retry", { message = "Retry" })
        NousListItem("Item", subtitle = "Optional detail", leading = { Icon(NousSymbols.Home, null) }, onClick = { message = "Item" })
        NousMediaCard("Media", description = "Caller-provided media", media = {
            Box(Modifier.fillMaxWidth().height(100.dp).background(NousColors.OliveSoft, NousShapes.card))
        })
        NousExpandableCard("Details", expanded, { expanded = it }) { Text("Expanded content") }
        NousBottomActionBar { NousButton({ dialog = true }) { Text("Continue") } }
    }
    NousAdaptiveNavigation(listOf(NousDestination("one", "Library", NousSymbols.Bookmark),
        NousDestination("two", "Search", NousSymbols.Search)), selection, { selection = it })
    if (dialog) NousPermissionRationale("Permission example", "The app owns the actual permission request.", "Continue", "Cancel", { dialog = false }, { dialog = false })
}

@Composable
private fun OpticalLab() {
    var qualityId by rememberSaveable { mutableStateOf(NousOpticalQuality.Full.name) }
    var moving by rememberSaveable { mutableStateOf(false) }
    val shift by animateFloatAsState(if (moving) 1f else 0f, nousMotionSpec( NousMotionRole.Navigation), label = "backdrop")
    val quality = NousOpticalQuality.valueOf(qualityId)
    NousRadioGroup(NousOpticalQuality.entries.map { it.name to it.name }, qualityId, { qualityId = it })
    NousButton({ moving = !moving }) { Text("Move backdrop") }
    Text("Device quality recommendation: " + rememberNousOpticalQuality().name)
    NousGlassHost(Modifier.fillMaxWidth().height(340.dp), background = {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth().background(NousColors.OliveSoft))
            Box(Modifier.weight(1f).fillMaxWidth().background(NousColors.Clay))
            Box(Modifier.weight(1f).fillMaxWidth().background(NousColors.Canvas))
        }
        Box(Modifier.offset(x = (shift * 100).dp, y = 50.dp).size(100.dp).background(NousColors.Olive, NousShapes.pill))
    }, content = {
        Column(Modifier.align(Alignment.Center).padding(NousSpacing.md),
            verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            NousOpticalProfile.entries.forEach { profile ->
                NousOpticalSurface(profile, Modifier.fillMaxWidth(), quality, estimatedBackdrop = NousColors.Canvas) {
                    Text(profile.name, Modifier.padding(NousSpacing.md))
                }
            }
        }
    })
    Text("Estimated contrast is a conservative input, not live GPU sampling. Review actual render on device.")
}

@Composable
private fun MotionLab() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val size by animateFloatAsState(if (expanded) 1f else 0f, nousMotionSpec( NousMotionRole.Expand), label = "expansion")
    val haptic = rememberNousHaptics()
    NousButton({ expanded = !expanded; haptic(NousHaptic.Selection) }) { Text("Animate + haptic") }
    Box(Modifier.fillMaxWidth(.35f + size * .65f).height(64.dp).background(NousColors.OliveSoft, NousShapes.card))
    NousButton({ haptic(NousHaptic.Confirm) }) { Text("Confirm haptic") }
}

@Composable
private fun ProductLab(profile: NousProductProfile) {
    NousCard {
        Text(profile.name, style = MaterialTheme.typography.labelLarge)
        val title = when (profile) {
            NousProductProfile.Editorial -> "Folio · Library"
            NousProductProfile.Utility -> "Orbit · Browser"
            NousProductProfile.Immersive -> "Lens · Capture"
            NousProductProfile.Workspace -> "NOUS · Your space"
        }
        Text(title, style = MaterialTheme.typography.headlineLarge)
        NousListItem("Shared item", subtitle = "Product-specific logic stays in the application")
        NousActionButton("Continue", {})
    }
}

@Composable
private fun PerformanceLab() {
    var running by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No sample yet") }
    LaunchedEffect(running) {
        if (running) {
            val intervals = mutableListOf<Long>()
            var previous = withFrameNanos { it }
            repeat(120) {
                val now = withFrameNanos { it }
                intervals.add(now - previous)
                previous = now
            }
            val sorted = intervals.sorted()
            result = String.format(java.util.Locale.ROOT, "Median %.1f ms · p95 %.1f ms",
                sorted[59] / 1e6, sorted[113] / 1e6)
            running = false
        }
    }
    NousButton({ running = true }, enabled = !running) { Text(if (running) "Sampling..." else "Sample 120 frame-clock intervals") }
    Text(result)
    Text("Frame-clock observation only, not GPU rendering time or a Macrobenchmark result.")
    MotionLab()
}

@Preview(name = "Studio light components", widthDp = 390, heightDp = 850)
@Composable private fun StudioLightPreview() { NousProductTheme(NousProductProfile.Editorial, false, true) { Column { ComponentLab() } } }

@Preview(name = "Studio dark components", widthDp = 390, heightDp = 850)
@Composable private fun StudioDarkPreview() { NousProductTheme(NousProductProfile.Editorial, true, true) { Column { ComponentLab() } } }

@Preview(name = "Optical fallback", widthDp = 390, heightDp = 700)
@Composable private fun OpticalPreview() { NousProductTheme(NousProductProfile.Immersive, false, true) { Column { OpticalLab() } } }
