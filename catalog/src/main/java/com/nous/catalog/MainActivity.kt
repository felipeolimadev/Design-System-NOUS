package com.nous.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.platform.LocalFocusManager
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
            val catalogState = rememberSaveableStateHolder()
            var theme by rememberSaveable { mutableStateOf(ThemeChoice.System) }
            val initialClean = savedCleanAppearance(this@MainActivity)
            var clean by rememberSaveable { mutableStateOf(initialClean) }
            var backdrop by rememberSaveable { mutableStateOf(CatalogBackdrop.Editorial) }
            CompositionLocalProvider(LocalCatalogAppearance provides CatalogAppearance(theme, clean, backdrop)) {
                var exportLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("export_lab", false)) }
                var themeLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("theme_lab", false)) }
                var invalidationLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("invalidation_lab", false)) }
                var deadlineLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("deadline_lab", false)) }
                var resolutionLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("resolution_lab", false)) }
                var lensResolutionLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("lens_resolution_lab", false)) }
                var materialLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("material_lab", false)) }
                var tabsLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("tabs_lab", false)) }
                var morphLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("morph_lab", false)) }
                var dispersionLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("dispersion_lab", false)) }
                var reducedMorphLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("reduced_morph_lab", false)) }
                var feedbackLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("feedback_lab", false)) }
                var selectionLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("selection_lab", false)) }
                var textActionLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("text_action_lab", false)) }
                var motionFeedbackLab by rememberSaveable { mutableStateOf(intent.getBooleanExtra("motion_feedback_lab", false)) }
                BackHandler(enabled = motionFeedbackLab || textActionLab || exportLab || themeLab || invalidationLab || deadlineLab || resolutionLab || lensResolutionLab || materialLab || tabsLab || morphLab || dispersionLab || reducedMorphLab || feedbackLab || selectionLab) {
                    motionFeedbackLab = false; textActionLab = false; exportLab = false; themeLab = false
                    invalidationLab = false; deadlineLab = false; resolutionLab = false; lensResolutionLab = false
                    materialLab = false; tabsLab = false; morphLab = false; dispersionLab = false
                    reducedMorphLab = false; feedbackLab = false; selectionLab = false
                }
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
                else catalogState.SaveableStateProvider("catalog") { Catalog(onThemeChange = { theme = it }, onCleanChange = { clean = it }, onBackdropChange = { backdrop = it }, onExportLab = { exportLab = true }, onThemeLab = { themeLab = true },
                    onInvalidationLab = { invalidationLab = true }, onDeadlineLab = { deadlineLab = true }, onResolutionLab = { resolutionLab = true }, onLensResolutionLab = { lensResolutionLab = true }, onMaterialLab = { materialLab = true }, onTabsLab = { tabsLab = true }, onMorphLab = { morphLab = true }, onDispersionLab = { dispersionLab = true }, onReducedMorphLab = { reducedMorphLab = true }, onFeedbackLab = { feedbackLab = true }, onSelectionLab = { selectionLab = true }, onTextActionLab = { textActionLab = true }, onMotionFeedbackLab = { motionFeedbackLab = true }) }
            }
        }
    }
}
internal fun handleCatalogBack(isSearching: Boolean, closeSearch: () -> Unit, navigateBack: () -> Unit) {
    if (isSearching) closeSearch() else navigateBack()
}

@Composable
private fun Catalog(onThemeChange: (ThemeChoice) -> Unit, onCleanChange: (Boolean) -> Unit, onBackdropChange: (CatalogBackdrop) -> Unit, onExportLab: () -> Unit, onThemeLab: () -> Unit, onInvalidationLab: () -> Unit, onDeadlineLab: () -> Unit, onResolutionLab: () -> Unit, onLensResolutionLab: () -> Unit, onMaterialLab: () -> Unit, onTabsLab: () -> Unit, onMorphLab: () -> Unit, onDispersionLab: () -> Unit, onReducedMorphLab: () -> Unit, onFeedbackLab: () -> Unit, onSelectionLab: () -> Unit, onTextActionLab: () -> Unit, onMotionFeedbackLab: () -> Unit) {
    val catalogAppearance = LocalCatalogAppearance.current
    var showLabWallpaper by rememberSaveable { mutableStateOf(false) }
    var customAppearance by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var value by remember { mutableFloatStateOf(.5f) }
    var selected by remember { mutableIntStateOf(0) }
    var page by rememberSaveable { mutableIntStateOf(5) }
    var labGroup by rememberSaveable { mutableIntStateOf(0) }
    var specimen by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var openedFromSearch by rememberSaveable { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val catalogScroll = remember(page, specimen, if (page == 4) labGroup else 0) { ScrollState(0) }
    fun closeSearch() {
        focusManager.clearFocus()
        search = false
    }
    fun back() {
        closeSearch()
        if (page in 0..2 && specimen.isNotEmpty() && !openedFromSearch) specimen = ""
        else { page = 5; specimen = "" }
    }
    BackHandler(enabled = page != 5 || query.isNotBlank() || search) {
        if (page == 5) query = ""
        else handleCatalogBack(search, ::closeSearch, ::back)
    }
    val labActions = mapOf(
        "theme" to onThemeLab, "feedback-colors" to onFeedbackLab,
        "selection-colors" to onSelectionLab, "material" to onMaterialLab,
        "text-action" to onTextActionLab, "export" to onExportLab,
        "invalidation" to onInvalidationLab, "resolution" to onResolutionLab,
        "lens-resolution" to onLensResolutionLab, "dispersion" to onDispersionLab,
        "tabs" to onTabsLab, "deadline" to onDeadlineLab, "morph" to onMorphLab,
        "reduced-morph" to onReducedMorphLab, "motion-feedback" to onMotionFeedbackLab,
    )
    fun open(item: CatalogDestination) {
        focusManager.clearFocus()
        val lab = labActions[item.id]
        if (lab != null) { lab(); return }
        openedFromSearch = page == 5 && query.isNotBlank() && item !in catalogFamilies
        page = item.page
        specimen = if (item in catalogFamilies) "" else item.id
        if (page == 4) labGroup = 0
    }
    fun visible(id: String) = specimen == "all" || specimen == id
    val familyIndex = page in 0..2 && specimen.isEmpty()
    var sheet by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }
    var text by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf<Rect?>(null) }
    var angle by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf(listOf(ChecklistItem("one", "Explore glass", false), ChecklistItem("two", "Try the motion", true))) }
    val context = LocalContext.current
    val actions = remember { listOf(
        ToolbarAction("edit", "Edit", LucideIcons.SquarePen),
        ToolbarAction("search", "Find", LucideIcons.Search),
        ToolbarAction("share", "Share", LucideIcons.Share2),
        ToolbarAction("folder", "Folder", LucideIcons.FolderOpen),
        ToolbarAction("bookmark", "Bookmark", LucideIcons.Bookmark),
        ToolbarAction("check", "Check", LucideIcons.Check)
    ) }
    CatalogTheme {
        val palette = catalogEditorialPalette()
        // Reserve luminance headroom for optical highlights behind white action labels.
        val actionFill = if (clear.dark) Color(0xFF4C707E) else Color(0xFF2B4D5F)
        LabSystemBars(clear.dark)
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
        ) else if (page == 1) NousThemeConfig(
            typography = NousTypography(body = ClearType.Body, actionLabel = ClearType.BodyStrong),
            shapes = NousShapes(card = RoundedCornerShape(22.dp)),
        ) else NousThemeConfig()
        val paperTone = CardTone(palette.panel, if (clear.dark) Color(0xFF303A40) else Color(0xFFF8F5ED), palette.ink, palette.ink)
        val editorialEdge = if (clear.dark) Color(0xFF57666D) else Color(0xFFB9C4C7)
        val neutralWash = if (clear.dark) Color(0xFF34424B) else Color(0xFFE1E6E6)
        val shortcutFill = if (clear.dark) Color(0xFFD4E1E4) else Color(0xFFFAF9F6)
        val shortcutInk = Color(0xFF233039)
        val checklistTone = if (clear.dark) CardTone(Color(0xFF2D403D), Color(0xFF263532), palette.ink, Color(0xFFB0D0C0))
            else CardTone(Color(0xFFF2F5EF), Color(0xFFE2EAE3), palette.ink, Color(0xFF365E50))
        val voiceTone = if (clear.dark) CardTone(Color(0xFF303C46), Color(0xFF222E36), palette.ink, palette.accent)
            else CardTone(Color(0xFFF0F5F6), Color(0xFFDDE7EA), palette.ink, palette.accent)
        val sliderAppearance = if (clear.dark) NousSliderAppearance(
            inactiveTrack = Color(0xFF82949B), thumbFill = Color(0xFFEAF0EE), thumbOutline = Color(0xFFB8D1D6),
        ) else NousSliderAppearance(
            inactiveTrack = Color(0xFF758185), thumbFill = Color(0xFFFDFCF8), thumbOutline = Color(0xFF426572),
        )
        val overlayMaterial = OverlayMaterial(
            wash = palette.panel.copy(alpha = .96f), ink = palette.ink, accent = actionFill,
            selected = actionFill, edge = palette.line, radius = 22.dp, blur = 18.dp,
            highlight = .32f, destructive = if (clear.dark) Color(0xFFFFAFA7) else Color(0xFF9A3832),
            dialogRadius = 26.dp, sheetRadius = 26.dp,
        )
        CompositionLocalProvider(
            LocalNousSliderAppearance provides if (page == 0) sliderAppearance else NousSliderAppearance(),
            LocalOverlayMaterial provides overlayMaterial,
            LocalNousBarAppearance provides if (page == 2) NousBarAppearance(
                adaptiveTitle = true, selectionFill = actionFill,
                shortcutFill = shortcutFill, shortcutInk = shortcutInk,
            ) else NousBarAppearance(),
            LocalGlassComponentAppearance provides appearance,
            LocalNousThemeConfig provides specimenConfig,
            LocalNousEditorialTypography provides if (page == 1) NousEditorialTypography(
                title = ClearType.Title.copy(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
                label = ClearType.Caption,
            ) else NousEditorialTypography(),
            LocalNousCardAppearance provides if (page == 1) NousCardAppearance(
                checklist = checklistTone, note = paperTone, voice = voiceTone,
                edge = editorialEdge, lightStrength = .4f, useToneInClean = true,
            ) else NousCardAppearance(),
            LocalNousSelectionColors provides if (page == 0)
                NousSelectionColors(actionFill, actionFill, palette.accent) else NousSelectionColors(),
            LocalNousFeedbackColors provides if (page == 0)
                NousFeedbackColors(rowIcon = palette.accent, focusRing = palette.accent) else NousFeedbackColors(),
        ) {
        GlassStage(
            wallpaper = { CatalogEditorialBackdrop() },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(catalogScroll).padding(bottom = if (page == 2 && visible("dock")) 116.dp else 32.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (page == 5) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DESIGN SYSTEM", style = ClearType.Eyebrow, color = palette.accent)
                            Text("NOUS", style = ClearType.Display.copy(fontSize = 46.sp, lineHeight = 49.sp,
                                fontWeight = FontWeight.Medium), color = palette.ink)
                            Text("Component catalogue", style = ClearType.Title, color = palette.ink)
                            Text("Extensions of the mind", style = ClearType.Body, color = palette.secondary)
                            CatalogRefinementMark()
                            Text("Visual refinement reviewed in both themes. Full accessibility and hardware validation may remain.",
                                style = ClearType.Caption, color = palette.secondary)
                            GlassTextField(query, { query = it }, "Find components or labs", accent = palette.accent)
                            if (query.isNotBlank()) GlassTextAction("Clear search", { query = "" })
                        }
                        if (query.isBlank()) {
                            CatalogLabGroup("Browse by family", LucideIcons.Layers, catalogFamilies.map {
                                CatalogLabEntry(it.title, it.detail, refined = catalogRefined(it.id)) { open(it) }
                            })
                        } else {
                            val matches = catalogSearch(query)
                            if (matches.isEmpty()) Text("No matching components", style = ClearType.Body,
                                color = palette.secondary, modifier = Modifier.padding(horizontal = 20.dp))
                            else CatalogLabGroup("Search results", LucideIcons.Search, matches.map {
                                CatalogLabEntry(it.title, "${catalogFamilies.first { f -> f.page == it.page }.title} · ${it.detail}", refined = catalogRefined(it.id)) { open(it) }
                            })
                        }
                    } else {
                        val family = catalogFamilies.first { it.page == page }
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                GlassBackButton({ back() }, label = "Back to catalogue", immediate = true)
                                Text("NOUS / " + family.title.uppercase(java.util.Locale.ROOT), style = ClearType.Eyebrow, color = palette.accent)
                            }
                            Text(if (specimen.isNotEmpty() && specimen != "all")
                                catalogSpecimens.first { it.id == specimen }.title else family.title,
                                style = ClearType.Display.copy(fontSize = 34.sp, lineHeight = 39.sp),
                                color = palette.ink)
                            Text(if (specimen.isNotEmpty() && specimen != "all") catalogSpecimens.first { it.id == specimen }.detail else family.detail, style = ClearType.Body, color = palette.secondary)
                            if (catalogRefined(specimen)) CatalogRefinementMark()
                        }
                        if (familyIndex) {
                            CatalogLabGroup("Components", LucideIcons.Layers,
                                catalogSpecimens.filter { it.page == page }.map {
                                    CatalogLabEntry(it.title, it.detail, refined = catalogRefined(it.id)) { open(it) }
                                } + CatalogLabEntry("All specimens", "Explore this family together") { specimen = "all" },
                                count = catalogSpecimens.count { it.page == page })
                        }
                        if (page == 4) {
                            GlassTabs(listOf("Foundation", "Optics", "Motion").map {
                                GlassTab(it, accent = palette.tabAccent)
                            }, labGroup, { labGroup = it }, modifier = Modifier.padding(horizontal = 20.dp))
                        }
                    }
                    if (!familyIndex) {
                    when (page) {
                        0 -> Column(Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            if (visible("buttons")) CatalogSpecimen("01", "Buttons", "Actions with optical depth", solid = false, refined = specimen == "all" && catalogRefined("buttons")) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    GlassPill(onClick = { toast = "Pill" }, surface = neutralWash, modifier = Modifier.border(1.dp, editorialEdge, RoundedCornerShape(16.dp))) {
                                        Text("Neutral", color = LocalGlassInk.current, style = ClearType.BodyStrong)
                                    }
                                    GlassPill(onClick = { toast = "Primary" }, tint = actionFill) {
                                        Text("Primary", color = Color.White, style = ClearType.BodyStrong)
                                    }
                                    GlassCircle(onClick = { toast = "Circle" }, label = "Circle", surface = neutralWash, modifier = Modifier.border(1.dp, editorialEdge, androidx.compose.foundation.shape.CircleShape)) {
                                        GlassIcon(LucideIcons.Check, null)
                                    }
                                }
                                GlassChip(onClick = { checked = !checked }, height = 48.dp, surface = neutralWash, modifier = Modifier.border(1.dp, editorialEdge, androidx.compose.foundation.shape.CircleShape)) {
                                    Text("Filter", color = palette.ink, style = ClearType.Label)
                                }
                            }
                            if (visible("selection")) CatalogSpecimen("02", "Selection", "Independent control materials", refined = specimen == "all" && catalogRefined("selection")) {
                                GlassRow("Toggle", {}, trailing = { GlassToggle(checked, { checked = it }) })
                                Text("Slider", style = ClearType.Label, color = palette.secondary, modifier = Modifier.padding(horizontal = 16.dp))
                                GlassSlider(value, { value = it }, modifier = Modifier.padding(horizontal = 16.dp), accent = palette.accent)
                                GlassRow("Consumer appearance override", { customAppearance = !customAppearance },
                                    trailing = { GlassToggle(customAppearance, { customAppearance = it }) })
                                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    GlassRadio(checked, { checked = !checked })
                                    GlassTick(checked)
                                }
                            }
                            if (visible("input")) CatalogSpecimen("03", "Input", "A quiet surface for text", solid = false, refined = specimen == "all" && catalogRefined("input")) {
                                GlassTextField(text, { text = it }, "Type something",
                                    modifier = Modifier.fillMaxWidth())
                            }
                            if (visible("feedback")) CatalogSpecimen("04", "Feedback", "Contextual motion and responses", solid = false, refined = specimen == "all" && catalogRefined("feedback")) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    GlassLoader(size = 40.dp, color = actionFill)
                                    Text("Loading indicator", color = palette.secondary, style = ClearType.Label)
                                }
                                GlassTextAction("Open sheet", { sheet = true }, Modifier.fillMaxWidth(), primary = true)
                                GlassTextAction("Open dialog", { dialog = true }, Modifier.fillMaxWidth())
                                GlassTextAction("Toast", { toast = "Glass notification" }, Modifier.fillMaxWidth())
                            }
                            if (visible("rows")) CatalogSpecimen("05", "Rows", "Structured content", refined = specimen == "all" && catalogRefined("rows")) {
                                GlassRow("List row", { toast = "Row" }, icon = LucideIcons.Check, value = "Value")
                            }
                            if (visible("instruments")) CatalogSpecimen("06", "Instruments", "Precision and tactile adjustment", refined = specimen == "all" && catalogRefined("instruments")) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Editor controls", color = palette.ink, style = ClearType.BodyStrong)
                                    FeltSlider(value, 0f..1f, palette.ink, Modifier.fillMaxWidth(), "felt") { value = it }
                                    StraightenDial(angle, palette.ink, Modifier.fillMaxWidth().height(64.dp)) { angle = it }
                                    Row { ToolTab(LucideIcons.SquarePen, "Edit", checked) { checked = !checked }; Chip("Chip", checked) { checked = !checked } }
                                }
                            }
                        }
                        1 -> Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (specimen == "all") CatalogAllSpecimenHeading("checklist")
                            if (visible("checklist")) ListCard(ChecklistCardData("Checklist", items), {}, {}, { item -> items = items.map { if (it.id == item.id) it.copy(done = !it.done) else it } }, modifier = Modifier.fillMaxWidth(), emptyLabel = "Empty", moreLabel = { "+$it more" })
                            if (specimen == "all") CatalogAllSpecimenHeading("note")
                            if (visible("note")) NoteCard("Paper card", "This is a reusable note surface.", "14 Dec 2026", onOpen = {}, onLong = {}, modifier = Modifier.fillMaxWidth())
                            if (specimen == "all") CatalogAllSpecimenHeading("collection")
                            if (visible("collection")) CollectionCard("Files", paperTone, {}, Modifier.fillMaxWidth(), count = 5)
                            if (specimen == "all") CatalogAllSpecimenHeading("stack")
                            if (visible("stack")) StackCard("Layered card", "Photo glass", listOf(voiceTone, checklistTone), {}, Modifier.fillMaxWidth(), chips = { PhotoChip("Open", {}, Modifier.align(Alignment.BottomEnd).padding(12.dp)) }) {
                                Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF496670), Color(0xFF283E48)))))
                            }
                            if (specimen == "all") CatalogAllSpecimenHeading("voice")
                            if (visible("voice")) VoiceCard("Recording", "0:24", listOf(.2f,.6f,.8f,.5f), playing, { value }, { playing = !playing }, {}, Modifier.fillMaxWidth())
                            if (specimen == "all") CatalogAllSpecimenHeading("empty")
                            if (visible("empty")) EmptyHero("Nothing here", "An illustrated empty state.", "Create", accent = actionFill, onAction = { sheet = true })
                            if (specimen == "all") CatalogAllSpecimenHeading("mascot")
                            if (visible("mascot")) Mascot("bot", MascotMood.Happy, 100.dp, label = "Mascot")
                        }
                        2 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (specimen == "all") CatalogAllSpecimenHeading("topbar")
                            if (visible("topbar")) GlassTopBar(title = "Sample", subtitle = "1 of 2", toolTitle = null, toolActive = false, doneIsCheck = false, canUndo = true, canRedo = true, onBack = { handleCatalogBack(search, ::closeSearch, ::back) }, onUndo = { toast = "Undo" }, onRedo = { toast = "Redo" }, onTitle = { menu = it }, onSearch = { if (search) closeSearch() else search = true }, onShare = { toast = "Share" }, onMore = { menu = it }, tabCount = 2, onTabs = { sheet = true })
                            if ((visible("topbar") || visible("dock")) && search) SearchBar({ 1f }, text, { text = it }, true, { closeSearch() }, { text = "" }, {}, {})
                            if (specimen == "all") CatalogAllSpecimenHeading("quick")
                            if (visible("quick")) QuickToolbar(actions, { toast = it.label })
                            if (specimen == "all") CatalogAllSpecimenHeading("sub")
                            if (visible("sub")) SubToolbar {
                                SubTool(LucideIcons.SquarePen, "Edit", selected == 0, { selected = 0 })
                                SubTextField("Text", selected == 1, { selected = 1 })
                                SubDot("Dot", selected == 2, { selected = 2 })
                                SubDivider()
                                ColorDot(Candy.Tomato, selected == 3) { selected = 3 }
                            }
                            if (specimen == "all") CatalogAllSpecimenHeading("dock")
                            if (visible("dock")) Text("The create dock below uses the original cascading fan.", modifier = Modifier.padding(20.dp), style = ClearType.Body, color = clear.ink)
                        }
                        3 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            CatalogStyleChoices(catalogAppearance, onThemeChange, onCleanChange, onBackdropChange)
                            SettingsSection("Optical settings")
                            SettingsPanel {
                                ToggleRow(LucideIcons.Check, actionFill, "Adaptive luminance", "React to backdrop", GlassSettings.adaptive, first = true) { GlassSettings.updateAdaptive(context, it) }
                                ToggleRow(LucideIcons.Check, actionFill, "Reduce transparency", "Opaque controls", GlassSettings.reduceTransparency) { GlassSettings.updateReduceTransparency(context, it) }
                                SettingRow(LucideIcons.FolderOpen, actionFill, "Lab wallpaper", { showLabWallpaper = !showLabWallpaper }, value = if (showLabWallpaper) "Hide diagnostic options" else "Wallpaper-based labs", chevron = true)
                            }
                            if (showLabWallpaper) {
                                Text("These wallpapers are used by labs with the original Aurora source, not by the editorial backdrop.",
                                    style = ClearType.Caption, color = palette.secondary, modifier = Modifier.padding(horizontal = 20.dp))
                                WallpaperPicker(context)
                            }
                            SettingsSection("Settings specimen")
                            SettingsPanel {
                                SettingRow(LucideIcons.FolderOpen, actionFill, "Settings row", { sheet = true }, chevron = true, first = true)
                            }
                            SettingsSection("About")
                            SettingsPanel {
                                SettingRow(LucideIcons.FolderOpen, actionFill, "Licences and credits", { showCredits = true }, chevron = true, first = true)
                            }
                        }
                        4 -> CatalogLabGroup(
                            listOf("Foundation", "Optical engineering", "Motion & interaction")[labGroup],
                            listOf(LucideIcons.Palette, LucideIcons.Layers, LucideIcons.Ellipsis)[labGroup],
                            catalogSpecimens.filter { it.group == labGroup }.map {
                                CatalogLabEntry(it.title, it.detail, refined = catalogRefined(it.id)) { open(it) }
                            }
                        )
                    }
                    }
                    if (showCredits) CatalogCreditsSheet { showCredits = false }
                    if (sheet) GlassSheet(onDismiss = { sheet = false }, title = "Sheet") { GlassRow("Sheet action", { sheet = false }, icon = LucideIcons.Check) }
                    if (dialog) GlassDialog(onDismiss = { dialog = false }, title = "Glass dialog", confirm = "Done", onConfirm = { dialog = false }, accent = actionFill) {
                        Text("A contextual surface with a clear primary action.", style = ClearType.Body, color = palette.ink)
                    }
                    menu?.let { GlassMenu(it, { menu = null }, listOf(GlassMenuItem("Open") { sheet = true }, GlassMenuItem("Close", destructive = true) { menu = null })) }
                }
            },
            chrome = {
                if (page == 2 && visible("dock")) CreateDock(listOf(CreateAction(LucideIcons.SquarePen, "New note", actionFill) { sheet = true }, CreateAction(LucideIcons.FolderOpen, "Open file", Color(0xFF42675F)) { toast = "File" }), "Create", CreateAction(LucideIcons.Search, "Find", Candy.Grape) { if (search) closeSearch() else search = true })
                toast?.let { GlassToast(it, "Dismiss", { toast = null }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp)) }
            },
        )
        }
    }
}
