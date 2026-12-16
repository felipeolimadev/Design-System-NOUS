package com.nous.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.nous.designsystem.ui.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.theme.*
import com.nous.designsystem.ui.home.*
import com.nous.designsystem.ui.desk.*
import com.nous.designsystem.ui.viewer.*
import com.nous.designsystem.ui.editor.*
import com.nous.designsystem.ui.mascot.*

class MainActivity : ComponentActivity() {
    private val windowGestureTrace = WindowGestureTrace()

    override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
        if (intent.getBooleanExtra("selection_trace", false)) windowGestureTrace.observe(event)
        return super.dispatchTouchEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var exportLab by remember { mutableStateOf(intent.getBooleanExtra("export_lab", false)) }
            var themeLab by remember { mutableStateOf(intent.getBooleanExtra("theme_lab", false)) }
            var invalidationLab by remember { mutableStateOf(intent.getBooleanExtra("invalidation_lab", false)) }
            var deadlineLab by remember { mutableStateOf(intent.getBooleanExtra("deadline_lab", false)) }
            var resolutionLab by remember { mutableStateOf(intent.getBooleanExtra("resolution_lab", false)) }
            var lensResolutionLab by remember { mutableStateOf(intent.getBooleanExtra("lens_resolution_lab", false)) }
            var materialLab by remember { mutableStateOf(intent.getBooleanExtra("material_lab", false)) }
            var tabsLab by remember { mutableStateOf(intent.getBooleanExtra("tabs_lab", false)) }
            var morphLab by remember { mutableStateOf(intent.getBooleanExtra("morph_lab", false)) }
            var dispersionLab by remember { mutableStateOf(intent.getBooleanExtra("dispersion_lab", false)) }
            var reducedMorphLab by remember { mutableStateOf(intent.getBooleanExtra("reduced_morph_lab", false)) }
            var feedbackLab by remember { mutableStateOf(intent.getBooleanExtra("feedback_lab", false)) }
            var selectionLab by remember { mutableStateOf(intent.getBooleanExtra("selection_lab", false)) }
            var textActionLab by remember { mutableStateOf(intent.getBooleanExtra("text_action_lab", false)) }
            var motionFeedbackLab by remember { mutableStateOf(intent.getBooleanExtra("motion_feedback_lab", false)) }
            if (motionFeedbackLab) MotionFeedbackLab { motionFeedbackLab = false }
            else if (textActionLab) TextActionLab { textActionLab = false }
            else if (exportLab) ExportCaptureLab { exportLab = false }
            else if (themeLab) ThemeFoundationLab { themeLab = false }
            else if (invalidationLab) EffectInvalidationLab { invalidationLab = false }
            else if (deadlineLab) DeadlineQualityLab { deadlineLab = false }
            else if (resolutionLab) OpticalResolutionLab { resolutionLab = false }
            else if (lensResolutionLab) OpticalResolutionLab(refractive = true) { lensResolutionLab = false }
            else if (materialLab) MaterialPolicyLab { materialLab = false }
            else if (tabsLab) TabsOpticalLab { tabsLab = false }
            else if (morphLab) MorphLifecycleLab { morphLab = false }
            else if (dispersionLab) OpticalResolutionLab(dispersive = true) { dispersionLab = false }
            else if (reducedMorphLab) MorphLifecycleLab(reduced = true) { reducedMorphLab = false }
            else if (feedbackLab) FeedbackColorsLab { feedbackLab = false }
            else if (selectionLab) SelectionColorsLab(trace = intent.getBooleanExtra("selection_trace", false)) { selectionLab = false }
            else Catalog(onExportLab = { exportLab = true }, onThemeLab = { themeLab = true },
                onInvalidationLab = { invalidationLab = true }, onDeadlineLab = { deadlineLab = true }, onResolutionLab = { resolutionLab = true }, onLensResolutionLab = { lensResolutionLab = true }, onMaterialLab = { materialLab = true }, onTabsLab = { tabsLab = true }, onMorphLab = { morphLab = true }, onDispersionLab = { dispersionLab = true }, onReducedMorphLab = { reducedMorphLab = true }, onFeedbackLab = { feedbackLab = true }, onSelectionLab = { selectionLab = true }, onTextActionLab = { textActionLab = true }, onMotionFeedbackLab = { motionFeedbackLab = true })
        }
    }
}
@Composable
private fun Catalog(onExportLab: () -> Unit, onThemeLab: () -> Unit, onInvalidationLab: () -> Unit, onDeadlineLab: () -> Unit, onResolutionLab: () -> Unit, onLensResolutionLab: () -> Unit, onMaterialLab: () -> Unit, onTabsLab: () -> Unit, onMorphLab: () -> Unit, onDispersionLab: () -> Unit, onReducedMorphLab: () -> Unit, onFeedbackLab: () -> Unit, onSelectionLab: () -> Unit, onTextActionLab: () -> Unit, onMotionFeedbackLab: () -> Unit) {
    var theme by remember { mutableStateOf(ThemeChoice.System) }
    var clean by remember { mutableStateOf(false) }
    var customAppearance by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var value by remember { mutableFloatStateOf(.5f) }
    var selected by remember { mutableIntStateOf(0) }
    var page by remember { mutableIntStateOf(0) }
    var labGroup by remember { mutableIntStateOf(0) }
    val catalogScroll = remember(page, if (page == 4) labGroup else 0) { ScrollState(0) }
    BackHandler(enabled = page == 4) { page = 3 }
    var sheet by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }
    var text by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf<Rect?>(null) }
    var angle by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf(listOf(ChecklistItem("one", "Explore glass", false), ChecklistItem("two", "Try the motion", true))) }
    val context = LocalContext.current
    val actions = remember { listOf(
        ToolbarAction("edit", "Edit", LucideIcons.SquarePen),
        ToolbarAction("search", "Find", LucideIcons.Search),
        ToolbarAction("share", "Share", LucideIcons.Share2),
        ToolbarAction("folder", "Folder", LucideIcons.FolderOpen),
        ToolbarAction("more", "More", LucideIcons.Ellipsis),
        ToolbarAction("check", "Check", LucideIcons.Check)
    ) }
    NousTheme(theme, cleanAppearance = clean) {
        val editorial = page == 0 || page == 4
        val palette = catalogEditorialPalette()
        val actionFill = if (clear.dark) Color(0xFF4C707E) else Color(0xFF3D6577)
        if (editorial) LabSystemBars(clear.dark)
        val appearance = if (customAppearance) GlassComponentAppearance(
            body = ClearType.Body.copy(fontFamily = FontFamily.SansSerif),
            bodyStrong = ClearType.BodyStrong.copy(fontFamily = FontFamily.SansSerif),
            headline = ClearType.Headline.copy(fontFamily = FontFamily.Serif),
            fieldShape = RoundedCornerShape(8.dp), actionShape = RoundedCornerShape(12.dp),
            rowLabelMaxLines = 2, scrim = Color.Black.copy(alpha = .30f),
        ) else GlassComponentAppearance()
        // Scope the new identity to the catalogue specimen, never to consumers.
        val specimenConfig = if (page == 0) NousThemeConfig(
            colors = NousColors(actionPrimary = actionFill),
            typography = NousTypography(actionLabel = ClearType.BodyStrong, body = ClearType.Body),
            shapes = NousShapes(action = RoundedCornerShape(16.dp), field = RoundedCornerShape(14.dp))
        ) else NousThemeConfig()
        CompositionLocalProvider(
            LocalGlassComponentAppearance provides appearance,
            LocalNousThemeConfig provides specimenConfig,
            LocalNousSelectionColors provides if (page == 0)
                NousSelectionColors(actionFill, actionFill, actionFill) else NousSelectionColors(),
            LocalNousFeedbackColors provides if (page == 0)
                NousFeedbackColors(rowIcon = palette.accent, focusRing = palette.accent) else NousFeedbackColors(),
        ) {
        GlassStage(
            wallpaper = { if (editorial) CatalogEditorialBackdrop() else Aurora(AuroraMoods.Desk, Modifier.fillMaxSize()) },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(catalogScroll).padding(bottom = if (editorial) 32.dp else 116.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (page == 4) {
                        val palette = catalogEditorialPalette()
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassBackButton({ page = 3 }, label = "Back to Style", immediate = true)
                                Text("NOUS / REFERENCE", style = ClearType.Eyebrow, color = palette.accent)
                            }
                            Text("Laboratories", style = ClearType.Display.copy(fontSize = 34.sp,
                                lineHeight = 39.sp, fontWeight = FontWeight.Medium), color = palette.ink)
                            Text("14 native specimens · three families", color = palette.secondary, style = ClearType.Body)
                        }
                        GlassTabs(listOf("Foundation", "Optics", "Motion").map {
                            GlassTab(it, accent = palette.tabAccent)
                        }, labGroup, { labGroup = it }, modifier = Modifier.padding(horizontal = 20.dp))
                    } else if (page == 0) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("DESIGN SYSTEM", style = ClearType.Eyebrow, color = palette.accent)
                                MorphButton(items = listOf(GlassMenuItem("Dialog") { dialog = true },
                                    GlassMenuItem("Sheet") { sheet = true }), label = "More") {
                                    GlassIcon(LucideIcons.Ellipsis, null)
                                }
                            }
                            Text("NOUS", style = ClearType.Display.copy(fontSize = 46.sp, lineHeight = 49.sp,
                                fontWeight = FontWeight.Medium), color = palette.ink)
                            Text("Extensions of the mind", style = ClearType.Body, color = palette.secondary)
                        }
                        GlassTabs(listOf("Controls", "Cards", "Bars", "Style").map {
                            GlassTab(it, accent = palette.tabAccent)
                        }, page, { page = it }, modifier = Modifier.padding(horizontal = 20.dp),
                            height = 54.dp, selectedSurface = Color(0xFFE1E9EC).copy(alpha = .92f),
                            selectedInk = Color(0xFF233039), opaqueSelection = actionFill.copy(alpha = .22f))
                    } else {
                        ScreenHeader("Design system", "NOUS", onWallpaper = true) {
                            MorphButton(items = listOf(GlassMenuItem("Dialog") { dialog = true }, GlassMenuItem("Sheet") { sheet = true }), label = "More") { GlassIcon(LucideIcons.Ellipsis, null) }
                        }
                        GlassTabs(listOf(GlassTab("Controls", accent = Candy.Sky), GlassTab("Cards", accent = Candy.Mint), GlassTab("Bars", accent = Candy.Grape), GlassTab("Style", accent = Candy.Tomato)), page, { page = it }, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    when (page) {
                        0 -> Column(Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            CatalogSpecimen("01", "Buttons", "Actions with optical depth", solid = false) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    GlassPill(onClick = { toast = "Pill" }) {
                                        Text("Neutral", color = LocalGlassInk.current, style = ClearType.BodyStrong)
                                    }
                                    GlassPill(onClick = { toast = "Primary" }, tint = actionFill) {
                                        Text("Primary", color = Color.White, style = ClearType.BodyStrong)
                                    }
                                    GlassCircle(onClick = { toast = "Circle" }, label = "Circle") {
                                        GlassIcon(LucideIcons.Check, null)
                                    }
                                }
                                GlassChip(onClick = { checked = !checked }) {
                                    Text("Filter", color = LocalGlassInk.current, style = ClearType.Label)
                                }
                            }
                            CatalogSpecimen("02", "Selection", "Independent control materials") {
                                GlassRow("Toggle", {}, trailing = { GlassToggle(checked, { checked = it }) })
                                GlassSlider(value, { value = it }, modifier = Modifier.padding(horizontal = 16.dp))
                                GlassRow("Consumer appearance override", { customAppearance = !customAppearance },
                                    trailing = { GlassToggle(customAppearance, { customAppearance = it }) })
                                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    GlassRadio(checked, { checked = !checked })
                                    GlassTick(checked)
                                }
                            }
                            CatalogSpecimen("03", "Input", "A quiet surface for text") {
                                GlassTextField(text, { text = it }, "Type something",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                            CatalogSpecimen("04", "Feedback", "Contextual motion and responses", solid = false) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    GlassLoader(size = 40.dp, color = actionFill)
                                    Text("Loading indicator", color = palette.secondary, style = ClearType.Label)
                                }
                                GlassTextAction("Open sheet", { sheet = true }, Modifier.fillMaxWidth(), primary = true)
                                GlassTextAction("Open dialog", { dialog = true }, Modifier.fillMaxWidth())
                                GlassTextAction("Toast", { toast = "Glass notification" }, Modifier.fillMaxWidth())
                            }
                            CatalogSpecimen("05", "Rows", "Structured content") {
                                GlassRow("List row", { toast = "Row" }, icon = LucideIcons.Check, value = "Value")
                            }
                            CatalogSpecimen("06", "Instruments", "Precision and tactile adjustment") {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Editor controls", color = palette.ink, style = ClearType.BodyStrong)
                                    FeltSlider(value, 0f..1f, palette.ink, Modifier.fillMaxWidth(), "felt") { value = it }
                                    StraightenDial(angle, palette.ink, Modifier.fillMaxWidth().height(64.dp)) { angle = it }
                                    Row { ToolTab(LucideIcons.SquarePen, "Edit", checked) { checked = !checked }; Chip("Chip", checked) { checked = !checked } }
                                }
                            }
                        }
                        1 -> Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ListCard(ChecklistCardData("Checklist", items), {}, {}, { item -> items = items.map { if (it.id == item.id) it.copy(done = !it.done) else it } }, modifier = Modifier.fillMaxWidth(), emptyLabel = "Empty", moreLabel = { "+$it more" })
                            NoteCard("Paper card", "This is a reusable note surface.", "14 Dec 2026", onOpen = {}, onLong = {}, modifier = Modifier.fillMaxWidth())
                            CollectionCard("Files", clear.tone(Tone.Lavender), {}, Modifier.fillMaxWidth(), count = 5)
                            StackCard("Layered card", "Photo glass", listOf(clear.tone(Tone.Sky), clear.tone(Tone.Butter)), {}, Modifier.fillMaxWidth(), chips = { PhotoChip("Open", {}, Modifier.align(Alignment.BottomEnd).padding(12.dp)) }) {
                                Box(Modifier.fillMaxSize().background(Candy.Grape))
                            }
                            VoiceCard("Recording", "0:24", listOf(.2f,.6f,.8f,.5f), playing, { value }, { playing = !playing }, {}, Modifier.fillMaxWidth())
                            EmptyHero("Nothing here", "An illustrated empty state.", "Create", onAction = { sheet = true })
                            Mascot("bot", MascotMood.Happy, 100.dp, label = "Mascot")
                        }
                        2 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            GlassTopBar(title = "Sample", subtitle = "1 of 2", toolTitle = null, toolActive = false, doneIsCheck = false, canUndo = true, canRedo = true, onBack = { page = 0 }, onUndo = { toast = "Undo" }, onRedo = { toast = "Redo" }, onTitle = { menu = it }, onSearch = { search = !search }, onShare = { toast = "Share" }, onMore = { menu = it }, tabCount = 2, onTabs = { sheet = true })
                            if (search) SearchBar({ 1f }, text, { text = it }, true, {}, { text = "" }, {}, {})
                            QuickToolbar(actions, { toast = it.label })
                            SubToolbar {
                                SubTool(LucideIcons.SquarePen, "Edit", selected == 0, { selected = 0 })
                                SubTextField("Text", selected == 1, { selected = 1 })
                                SubDot("Dot", selected == 2, { selected = 2 })
                                SubDivider()
                                ColorDot(Candy.Tomato, selected == 3) { selected = 3 }
                            }
                            Text("The create dock below uses the original cascading fan.", modifier = Modifier.padding(20.dp), style = ClearType.Body, color = clear.ink)
                        }
                        3 -> Column {
                            SettingsPanel {
                                SettingRow(LucideIcons.Layers, if (clear.dark) Color(0xFF364F63) else Color(0xFF45586A), "Laboratories", { labGroup = 0; page = 4 },
                                    value = "14 native specimens", chevron = true, first = true)
                            }
                            ThemePicker(theme) { theme = it }
                            AppearancePicker(clean) { clean = it }
                            WallpaperPicker(context)
                            SettingsSection("Glass")
                            SettingsPanel {
                                ToggleRow(LucideIcons.Check, Candy.Sky, "Adaptive luminance", "React to backdrop", GlassSettings.adaptive, first = true) { GlassSettings.updateAdaptive(context, it) }
                                ToggleRow(LucideIcons.Check, Candy.Mint, "Reduce transparency", "Opaque controls", GlassSettings.reduceTransparency) { GlassSettings.updateReduceTransparency(context, it) }
                                SettingRow(LucideIcons.FolderOpen, Candy.Grape, "Settings row", { sheet = true }, chevron = true)
                            }
                            SettingsSection("Sobre")
                            SettingsPanel {
                                SettingRow(LucideIcons.FolderOpen, Candy.Sky, "Licenças e créditos", { showCredits = true }, chevron = true, first = true)
                            }
                        }
                        4 -> when (labGroup) {
                            0 -> CatalogLabGroup("Foundation", LucideIcons.Palette, listOf(
                                CatalogLabEntry("Theme foundation lab", "Typography, shape and spacing", onThemeLab),
                                CatalogLabEntry("Feedback colors lab", "Focus, error and action roles", onFeedbackLab),
                                CatalogLabEntry("Selection colors lab", "Independent control colors", onSelectionLab),
                                CatalogLabEntry("Material policy lab", "Explicit surface roles", onMaterialLab),
                                CatalogLabEntry("Text action lab", "Activation and disabled semantics", onTextActionLab),
                            ))
                            1 -> CatalogLabGroup("Optical engineering", LucideIcons.Layers, listOf(
                                CatalogLabEntry("Optical export lab", "Shared source recording", onExportLab),
                                CatalogLabEntry("Effect invalidation lab", "Effect creation and reuse", onInvalidationLab),
                                CatalogLabEntry("Optical resolution lab", "Frosted raster targets", onResolutionLab),
                                CatalogLabEntry("Lens resolution lab", "Refractive raster targets", onLensResolutionLab),
                                CatalogLabEntry("Dispersion resolution lab", "Chromatic sampling", onDispersionLab),
                                CatalogLabEntry("Tabs optical lab", "Layer attribution and frame metrics", onTabsLab),
                                CatalogLabEntry("Deadline quality lab", "Adaptive render policy", onDeadlineLab),
                            ))
                            2 -> CatalogLabGroup("Motion & interaction", LucideIcons.Ellipsis, listOf(
                                CatalogLabEntry("Morph lifecycle lab", "Open, select and dismiss", onMorphLab),
                                CatalogLabEntry("Reduced morph lab", "Reduced motion lifecycle", onReducedMorphLab),
                                CatalogLabEntry("Motion feedback lab", "Activity beam, material and motion", onMotionFeedbackLab),
                            ))
                            else -> Unit
                        }
                    }
                    if (showCredits) CatalogCreditsSheet { showCredits = false }
                    if (sheet) GlassSheet(onDismiss = { sheet = false }, title = "Sheet") { GlassRow("Sheet action", { sheet = false }, icon = LucideIcons.Check) }
                    if (dialog) GlassDialog(onDismiss = { dialog = false }, title = "Glass dialog", confirm = "Done", onConfirm = { dialog = false })
                    menu?.let { GlassMenu(it, { menu = null }, listOf(GlassMenuItem("Open") { sheet = true }, GlassMenuItem("Close", destructive = true) { menu = null })) }
                }
            },
            chrome = {
                if (page == 2) CreateDock(listOf(CreateAction(LucideIcons.SquarePen, "New note", Candy.Sky) { sheet = true }, CreateAction(LucideIcons.FolderOpen, "Open file", Candy.Mint) { toast = "File" }), "Create", CreateAction(LucideIcons.Search, "Find", Candy.Grape) { search = true })
                toast?.let { GlassToast(it, "Dismiss", { toast = null }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp)) }
            },
        )
        }
    }
}
