package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

/** Candidate entrance. Do not move MAIN/LAUNCHER before device/journey review. */
class LibraryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SampleLibrary { dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
}

private fun JSONArray.strings() = List(length()) { getString(it) }
private fun JSONArray.objects() = List(length()) { getJSONObject(it) }
private val diacritics = Regex("\\p{M}+")
private val searchSpacing = Regex("\\s+")
internal fun librarySearchKey(value: String): String =
    Normalizer.normalize(value, Normalizer.Form.NFD).replace(diacritics, "")
        .lowercase(Locale.ROOT).trim().replace(searchSpacing, " ")

// These families have dedicated editors in the APK. The canonical index
// also includes planned families; only these four are discoverable here.
private val liveEditorVariants = mapOf(
    "G25" to listOf("NousDivider", "NousVerticalDivider"),
    "G27" to listOf("NousDropdownMenu"),
    "G30" to listOf("NousSlider", "NousRangeSlider", "SpatialPrecisionSlider"),
    "G32" to listOf("NousSwitch", "NousSettingsSwitch", "SpatialTactileSwitch"),
)

private data class LibraryGroup(val id: String, val name: String)
private data class LibraryEntry(
    val id: String, val group: String, val name: String, val english: String,
    val purpose: String, val aliases: List<String>, val variants: List<String>,
    val labels: Map<String, String>,
) {
    val example = variants.first()
    val searchName = librarySearchKey(name)
    val searchTerms = (listOf(name, english, purpose, id) + aliases + variants +
        labels.values).map(::librarySearchKey)

    fun searchRank(query: String): Int? = when {
        query.isEmpty() || query == searchName -> 0
        query in searchTerms -> 1
        searchName.startsWith(query) -> 2
        searchTerms.any { it.startsWith(query) } -> 3
        query.split(' ').all { word -> searchTerms.any { word in it } } -> 4
        else -> null
    }
    val summary = when (id) {
        "G25" -> "Separe partes de uma lista."
        "G27" -> "Mostre ações junto ao item."
        "G30" -> "Ajuste um valor ou intervalo."
        "G32" -> "Ative uma preferência."
        else -> purpose
    }
}
private data class LibraryCatalogue(val groups: List<LibraryGroup>, val entries: List<LibraryEntry>)
private fun readLibrary(raw: String): LibraryCatalogue {
    val data = JSONObject(raw)
    require(data.getInt("schema") == 1)
    val groups = data.getJSONArray("groups").objects().map {
        LibraryGroup(it.getString("id"), it.getString("name"))
    }
    val entries = data.getJSONArray("destinations").objects().mapNotNull {
        val id = it.getString("id")
        val variants = liveEditorVariants[id] ?: return@mapNotNull null
        val labels = it.getJSONObject("variant_labels")
        LibraryEntry(id, it.getString("group"), it.getString("name"), it.getString("english"),
            it.getString("purpose"), it.getJSONArray("aliases").strings() +
                it.getJSONArray("legacy").strings(), variants, variants.associateWith(labels::getString))
    }
    require(entries.size == liveEditorVariants.size && entries.map { it.id }.toSet() == liveEditorVariants.keys)
    require(entries.all { entry -> groups.any { it.id == entry.group } })
    return LibraryCatalogue(groups.filter { group -> entries.any { it.group == group.id } }, entries)
}

/** Editor data follows the destination and variant, independent of layout and transient menus. */
private data class LibraryDetailState(
    val variant: String,
    val editors: Map<String, LibraryVariantState> = emptyMap(),
)

private data class LibraryVariantState(
    val enabled: Boolean = true,
    val checked: Boolean = false,
    val menuAction: String? = null,
    val sliderValue: Float = 40f,
    val sliderLow: Float = 25f,
    val sliderHigh: Float = 75f,
    val sliderMax: Float = 100f,
    val sliderSteps: Int = 0,
)

private fun LibraryVariantState.toBundle() = Bundle().apply {
    putBoolean("enabled", enabled)
    putBoolean("checked", checked)
    putString("menuAction", menuAction)
    putFloat("sliderValue", sliderValue)
    putFloat("sliderLow", sliderLow)
    putFloat("sliderHigh", sliderHigh)
    putFloat("sliderMax", sliderMax)
    putInt("sliderSteps", sliderSteps)
}

private fun Bundle.toVariantState() = LibraryVariantState(
    enabled = getBoolean("enabled", true),
    checked = getBoolean("checked", false),
    menuAction = getString("menuAction"),
    sliderValue = getFloat("sliderValue", 40f),
    sliderLow = getFloat("sliderLow", 25f),
    sliderHigh = getFloat("sliderHigh", 75f),
    sliderMax = getFloat("sliderMax", 100f),
    sliderSteps = getInt("sliderSteps"),
)

private val LibraryDetailStatesSaver = Saver<SnapshotStateMap<String, LibraryDetailState>, Bundle>(
    save = { states ->
        Bundle().apply {
            states.forEach { (id, state) ->
                putBundle(id, Bundle().apply {
                    putString("variant", state.variant)
                    putBundle("editors", Bundle().apply {
                        state.editors.forEach { (variant, editor) -> putBundle(variant, editor.toBundle()) }
                    })
                })
            }
        }
    },
    restore = { saved ->
        mutableStateMapOf<String, LibraryDetailState>().apply {
            saved.keySet().forEach { id ->
                saved.getBundle(id)?.let { state ->
                    val variant = state.getString("variant") ?: return@let
                    val editors = state.getBundle("editors")
                    val values = if (editors != null) editors.keySet().mapNotNull { key ->
                        editors.getBundle(key)?.let { key to it.toVariantState() }
                    }.toMap() else {
                        // Preserve the old shared values when splitting an existing destination into editors.
                        val legacy = state.toVariantState()
                        liveEditorVariants[id].orEmpty().associateWith { key ->
                            legacy.copy(sliderValue = snapSlider(legacy.sliderValue, legacy.sliderMax, legacy.sliderSteps, key))
                        }
                    }
                    put(id, LibraryDetailState(variant, values))
                }
            }
        }
    }
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SampleLibrary(updateBars: (Boolean) -> Unit) {
    val context = LocalContext.current
    val catalogue = remember(context) {
        context.assets.open("component-destinations.json").bufferedReader().use { readLibrary(it.readText()) }
    }
    var destination by rememberSaveable { mutableStateOf("library") }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var keyboardReturnId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingRowFocus by remember { mutableStateOf<String?>(null) }
    val inputMode = LocalInputModeManager.current
    var sceneId by rememberSaveable { mutableStateOf<String?>(null) }
    var labId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var settings by rememberSaveable { mutableStateOf(false) }
    var theme by rememberSaveable { mutableStateOf("system") }
    var scale by rememberSaveable { mutableStateOf("system") }
    var direction by rememberSaveable { mutableStateOf("system") }
    var reduceMotion by rememberSaveable { mutableStateOf(false) }
    var reduceTransparency by rememberSaveable { mutableStateOf(false) }
    val dark = when (theme) { "light" -> false; "dark" -> true; else -> isSystemInDarkTheme() }
    val systemDensity = LocalDensity.current
    val systemDirection = LocalLayoutDirection.current
    val listState = rememberLazyListState()
    val holder = rememberSaveableStateHolder()
    val detailStates = rememberSaveable(saver = LibraryDetailStatesSaver) {
        mutableStateMapOf<String, LibraryDetailState>()
    }
    val scope = rememberCoroutineScope()
    fun updateQuery(value: String) { query = value; scope.launch { listState.scrollToItem(0) } }
    val selected = catalogue.entries.firstOrNull { destination == "library" && it.id == detailId }
    var condensedDetail by remember(selected?.id) { mutableStateOf(false) }
    val activeScene = sceneId.takeIf { destination == "examples" }
    val activeLab = labId.takeIf { destination == "lab" }
    val destinations = listOf(
        NousDestination("library", "Biblioteca", NousSymbols.BookOpen),
        NousDestination("examples", "Exemplos", NousSymbols.Pages),
        NousDestination("lab", "Laboratório", NousSymbols.Dial)
    )
    fun closeDetail() {
        pendingRowFocus = keyboardReturnId.takeIf { inputMode.inputMode == InputMode.Keyboard }
        keyboardReturnId = null
        detailId = null
    }
    SideEffect { updateBars(dark) }
    fun backWithinDestination() {
        when {
            selected != null -> closeDetail()
            activeScene != null -> sceneId = null
            activeLab != null -> labId = null
            else -> destination = "library"
        }
    }
    val atDestinationDetail = selected != null || activeScene != null || activeLab != null
    BackHandler(!settings && (atDestinationDetail || destination != "library"), onBack = ::backWithinDestination)
    OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark,
        reduceTransparency = reduceTransparency, reduceMotion = reduceMotion) {
        CompositionLocalProvider(
            LocalDensity provides if (scale == "system") systemDensity else Density(systemDensity.density, scale.toFloat()),
            LocalLayoutDirection provides when (direction) {
                "rtl" -> LayoutDirection.Rtl
                "ltr" -> LayoutDirection.Ltr
                else -> systemDirection
            }
        ) {
            BoxWithConstraints(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding().imePadding().testTag("sample-library-root").semantics { testTagsAsResourceId = true }) {
                val compactHeight = maxHeight < 360.dp
                val availableWidth = maxWidth
                val rail = availableWidth >= 600.dp
                val split = maxWidth >= 840.dp && LocalDensity.current.fontScale <= 1.3f
                val margin = if (maxWidth < 360.dp) 16.dp else 20.dp
                val visible = remember(catalogue, query) {
                    val normalized = librarySearchKey(query)
                    catalogue.entries.mapNotNull { entry -> entry.searchRank(normalized)?.let { it to entry } }
                        .sortedBy { it.first }.map { it.second }
                }
                val focusManager = LocalFocusManager.current
                val keyboard = LocalSoftwareKeyboardController.current
                fun leaveSearch() {
                    keyboard?.hide()
                    focusManager.clearFocus(force = true)
                }
                val library: @Composable () -> Unit = {
                    Column(Modifier.fillMaxSize()) {
                        if (!compactHeight) Text("Biblioteca", style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink,
                            modifier = Modifier.padding(horizontal = margin, vertical = 8.dp))
                        NousSearchBar(query, { updateQuery(it) }, "Buscar componentes", "Limpar busca",
                            Modifier.fillMaxWidth().padding(horizontal = margin).testTag("library-search"))
                        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth().testTag("library-list"),
                            contentPadding = PaddingValues(horizontal = margin, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (visible.isEmpty()) item(key = "empty") {
                                Column(Modifier.padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Nenhum componente encontrado", style = MaterialTheme.typography.titleMedium)
                                    NousButton({ updateQuery("") }, style = NousButtonStyle.Secondary) { Text("Limpar pesquisa") }
                                }
                            }
                            // The four live specimens fit a single editorial column.
                            // Larger catalogues can reuse the canonical groups in browse mode.
                            val byGroup = catalogue.entries.size > 4 && query.isBlank()
                            val sections = if (byGroup) catalogue.groups.map { group ->
                                group to visible.filter { it.group == group.id }
                            } else listOf(null to visible)
                            sections.forEach { (category, rows) ->
                                if (category != null && rows.isNotEmpty()) item(key = "group-" + category.id) {
                                    Text(category.name, style = MaterialTheme.typography.titleMedium,
                                        color = NousColors.Secondary, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                                }
                                items(rows, key = { it.id }) { entry ->
                                    val rowFocus = remember { FocusRequester() }
                                    LaunchedEffect(pendingRowFocus, selected == null) {
                                        if (selected == null && pendingRowFocus == entry.id) {
                                            // Wait for the reattached focus target; do not focus the search field.
                                            withFrameNanos { }
                                            if (inputMode.inputMode == InputMode.Keyboard && rowFocus.requestFocus()) {
                                                pendingRowFocus = null
                                            } else if (inputMode.inputMode != InputMode.Keyboard) pendingRowFocus = null
                                        }
                                    }
                                    val contact = remember { MutableInteractionSource() }
                                    Box(Modifier.fillMaxWidth().heightIn(min = 64.dp).focusRequester(rowFocus)
                                        .clickable(interactionSource = contact, indication = null, role = Role.Button) {
                                            keyboardReturnId = entry.id.takeIf { inputMode.inputMode == InputMode.Keyboard }
                                            pendingRowFocus = null
                                            leaveSearch(); detailId = entry.id
                                        }
                                        .testTag("library-entry-" + entry.id), contentAlignment = Alignment.Center) {
                                        Box(Modifier.matchParentSize().padding(vertical = 3.dp)
                                            .sampleContactFace(contact, NousShapes.control))
                                        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top) {
                                            LibraryThumbnail(entry.id)
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(entry.name, style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                                                Text(entry.summary, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
                                            }
                                        }
                                    }
                                    if (entry.id != rows.last().id) {
                                        val rule = with(LocalDensity.current) { 1f.toDp() }
                                        HorizontalDivider(Modifier.padding(start = 60.dp),
                                            thickness = rule, color = NousColors.Border)
                                    }
                                }
                            }
                        }
                    }
                }
                fun selectDestination(id: String) {
                    if (id != destination) {
                        leaveSearch()
                        destination = id
                    }
                }
                val nav: @Composable () -> Unit = {
                    val plane = NousColors.Surface
                    val density = LocalDensity.current
                    val measurer = rememberTextMeasurer()
                    val labelStyle = MaterialTheme.typography.labelLarge
                    val widths = destinations.map { destination ->
                        val pixels = measurer.measure(destination.label, style = labelStyle, maxLines = 1).size.width
                        with(density) { (pixels + 2).toDp() } + 8.dp
                    }
                    if (rail) {
                        val width = maxOf(132.dp, widths.max() + 16.dp)
                        Column(Modifier.width(width).fillMaxHeight().background(plane)
                            .testTag("library-navigation-rail").verticalScroll(rememberScrollState()).selectableGroup().padding(8.dp)) {
                            destinations.forEach { item ->
                                SampleNavItem(item, destination == item.id, Modifier.fillMaxWidth()) { selectDestination(item.id) }
                            }
                        }
                    } else {
                        val usable = availableWidth - 8.dp
                        val needsRoom = widths.any { it > usable / destinations.size }
                        val scrolls = widths.reduce { total, width -> total + width } > usable
                        val viewport = Modifier.fillMaxWidth().background(plane)
                            .testTag("library-navigation-bottom").selectableGroup()
                        val scrolling = if (scrolls) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                        Row(viewport.then(scrolling).padding(horizontal = 4.dp)) {
                            destinations.forEachIndexed { index, item ->
                                val slot = when {
                                    scrolls -> Modifier.width(widths[index].coerceAtLeast(48.dp))
                                    needsRoom -> Modifier.weight(widths[index].value)
                                    else -> Modifier.weight(1f)
                                }
                                SampleNavItem(item, destination == item.id, slot) { selectDestination(item.id) }
                            }
                        }
                    }
                }
                val page: @Composable () -> Unit = {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = margin, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (atDestinationDetail) NousButton(::backWithinDestination,
                                style = NousButtonStyle.Text) { Text("Voltar") }
                            val detailInToolbar = selected != null && condensedDetail
                            val toolbarTitle = when {
                                detailInToolbar -> checkNotNull(selected).name
                                selected != null -> "Componentes"
                                activeScene != null -> "Exemplos"
                                activeLab != null -> "Laboratório"
                                destination == "library" && compactHeight -> "Biblioteca"
                                else -> "NOUS"
                            }
                            Text(toolbarTitle,
                                Modifier.weight(1f).testTag("library-toolbar-title")
                                    .then(if (detailInToolbar) Modifier.semantics { heading() } else Modifier),
                                color = NousColors.Ink, style = MaterialTheme.typography.titleMedium,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            NousIconButton(NousSymbols.Adjust, "Tema e acessibilidade", { settings = true }, Modifier.testTag("library-settings"))
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            when (destination) {
                                "library" -> if (selected == null) library() else {
                                    val detail: @Composable () -> Unit = {
                                        holder.SaveableStateProvider(selected.id) {
                                            val fallback = LibraryDetailState(selected.example)
                                            fun current() = detailStates[selected.id]
                                                ?.takeIf { it.variant in selected.variants } ?: fallback
                                            LibraryDetail(selected, margin, current(),
                                                onCondensedTitle = { condensedDetail = it }) { update ->
                                                detailStates[selected.id] = current().update()
                                            }
                                        }
                                    }
                                    if (split) Row(Modifier.fillMaxSize().testTag("library-split")) {
                                        Box(Modifier.weight(1f)) { library() }
                                        Box(Modifier.weight(1f)) { detail() }
                                    } else detail()
                                }
                                "examples" -> if (sceneId == null) {
                                    SampleSceneIndex(margin) { sceneId = it }
                                } else {
                                    holder.SaveableStateProvider("scene-" + sceneId) {
                                        SampleScene(requireNotNull(sceneId), margin)
                                    }
                                }
                                else -> if (labId == null) {
                                    SampleLabIndex(margin, { labId = it }, { settings = true })
                                } else {
                                    holder.SaveableStateProvider("lab-" + labId) {
                                        SampleLaboratory(requireNotNull(labId), margin, { settings = true })
                                    }
                                }
                            }
                        }
                        if (!rail) {
                            HorizontalDivider(thickness = with(LocalDensity.current) { 1f.toDp() }, color = NousColors.Border)
                            nav()
                        }
                    }
                }
                if (rail) Row(Modifier.fillMaxSize()) {
                    nav()
                    VerticalDivider(thickness = with(LocalDensity.current) { 1f.toDp() }, color = NousColors.Border)
                    Box(Modifier.weight(1f)) { page() }
                } else page()
                if (settings) SpatialActionSheet({ settings = false }, footer = {
                    NousButton({ settings = false }, Modifier.fillMaxWidth()) { Text("Concluir") }
                }) {
                    Text("Tema e acessibilidade", style = MaterialTheme.typography.headlineSmall)
                    Text("Tema", style = MaterialTheme.typography.titleMedium)
                    NousRadioGroup(listOf("system" to "Sistema", "light" to "Claro", "dark" to "Escuro"), theme, { theme = it })
                    Text("Escala de fonte (prévia)", style = MaterialTheme.typography.titleMedium)
                    NousSelectField("Escala", listOf("system" to "Sistema", "1.0" to "100%", "1.3" to "130%", "2.0" to "200%"), scale, { scale = it })
                    Text("Direção", style = MaterialTheme.typography.titleMedium)
                    NousSelectField("Direção", listOf("system" to "Sistema", "ltr" to "LTR", "rtl" to "RTL"), direction, { direction = it }, Modifier.testTag("library-direction"))
                    SpatialTactileSwitch("Reduzir movimento", null, reduceMotion, { reduceMotion = it })
                    SpatialTactileSwitch("Reduzir transparência", null, reduceTransparency, { reduceTransparency = it })
                    NousButton({ theme = "system"; scale = "system"; direction = "system"; reduceMotion = false; reduceTransparency = false },
                        Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Restaurar ajustes") }
                }
            }
        }
    }
}

@Composable
private fun SampleNavItem(item: NousDestination, selected: Boolean, modifier: Modifier, onSelect: () -> Unit) {
    val contact = remember { MutableInteractionSource() }
    Column(modifier.heightIn(min = 64.dp).testTag("library-nav-" + item.id)
        .selectable(selected = selected, interactionSource = contact, indication = null,
            role = Role.Tab, onClick = onSelect)
        .padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val shape = NousShapes.control
        val pigment = NousColors.Muted
        val ink = NousColors.Ink
        val seat = remember(pigment, ink) {
            Brush.verticalGradient(listOf(
                ink.copy(alpha = .09f).compositeOver(pigment),
                pigment,
                Color.White.copy(alpha = .045f).compositeOver(pigment),
            ))
        }
        Box(if (selected) Modifier.background(seat, shape) else Modifier) {
            Box(Modifier.matchParentSize().sampleContactFace(contact, shape))
            Icon(item.icon, null, Modifier.padding(horizontal = 14.dp, vertical = 6.dp).size(24.dp),
                tint = if (selected) ink else NousColors.Secondary)
        }
        Text(item.label, style = if (selected) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
            color = if (selected) NousColors.Ink else NousColors.Secondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1, softWrap = false)
    }
}

private fun snapSlider(value: Float, max: Float, steps: Int, variant: String): Float {
    val bounded = value.coerceIn(0f, max)
    if (variant != "SpatialPrecisionSlider" || steps == 0) return bounded
    val intervals = steps + 1
    return (bounded / max * intervals).roundToInt() * max / intervals
}

@Composable
private fun LibraryDetail(entry: LibraryEntry,
    margin: androidx.compose.ui.unit.Dp, state: LibraryDetailState,
    onCondensedTitle: (Boolean) -> Unit, onChange: (LibraryDetailState.() -> LibraryDetailState) -> Unit) {
    val variant = state.variant
    val initial = LibraryVariantState()
    val current = state.editors[variant] ?: initial
    val (enabled, checked, menuAction) = current
    fun edit(update: LibraryVariantState.() -> LibraryVariantState) =
        onChange { copy(editors = editors + (variant to (editors[variant] ?: initial).update())) }
    val inputMode = LocalInputModeManager.current
    val detailsFocus = remember { FocusRequester() }
    var menuOpen by remember(variant) { mutableStateOf(false) }
    var detailsOpen by rememberSaveable(entry.id) { mutableStateOf(false) }
    val edgeMenu = entry.id == "G27" && variant == "NousDropdownMenu"
    val liveSlider = entry.id == "G30"
    val liveDivider = entry.id == "G25"
    val variants = entry.variants
    val scroll = rememberScrollState()
    val titleInset = with(LocalDensity.current) { margin.roundToPx() }
    var titleHeight by remember { mutableIntStateOf(0) }
    val condensed by remember(scroll, titleInset) {
        derivedStateOf { titleHeight > 0 && scroll.value >= titleHeight + titleInset }
    }
    LaunchedEffect(condensed) { onCondensedTitle(condensed) }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(margin).testTag("library-detail-" + entry.id),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(entry.name,
            Modifier.onSizeChanged { titleHeight = it.height }
                .then(if (condensed) Modifier.clearAndSetSemantics { } else Modifier.semantics { heading() }),
            style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
        Text(entry.purpose, style = MaterialTheme.typography.bodyLarge, color = NousColors.Secondary)
        Column(Modifier.fillMaxWidth().background(NousColors.Surface, NousShapes.card).padding(16.dp).testTag("library-specimen"),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entry.id == "G32") when (variant) {
                "NousSwitch" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NousSwitch(checked, { value -> edit { copy(checked = value) } }, Modifier.testTag("library-switch").semantics { contentDescription = "Preferência" }, enabled = enabled)
                    Text("Preferência", Modifier.clearAndSetSemantics { })
                }
                "NousSettingsSwitch" -> NousSettingsSwitch("Preferência", "Alternância em lista", checked, { value -> edit { copy(checked = value) } }, enabled = enabled)
                else -> SpatialTactileSwitch("Preferência", "Resposta tátil", checked, { value -> edit { copy(checked = value) } }, enabled = enabled)
            } else if (liveSlider) {
                val range = 0f..current.sliderMax
                when (variant) {
                    "NousRangeSlider" -> NousRangeSlider(current.sliderLow..current.sliderHigh,
                        { value -> edit { copy(sliderLow = value.start, sliderHigh = value.endInclusive) } },
                        Modifier.fillMaxWidth().testTag("library-range-slider"), valueRange = range, enabled = enabled)
                    "SpatialPrecisionSlider" -> SpatialPrecisionSlider(current.sliderValue,
                        { value -> edit { copy(sliderValue = value) } }, "Valor", enabled = enabled,
                        readingVisible = false, modifier = Modifier.fillMaxWidth().testTag("library-precision-slider"),
                        range = range, steps = current.sliderSteps, display = { it.roundToInt().toString() })
                    else -> NousSlider(current.sliderValue, { value -> edit { copy(sliderValue = value) } },
                        Modifier.fillMaxWidth().testTag("library-slider").semantics {
                            contentDescription = "Valor"
                            stateDescription = current.sliderValue.roundToInt().toString()
                        },
                        valueRange = range, enabled = enabled)
                }
                val interval = variant == "NousRangeSlider"
                Text(if (interval) "Intervalo: " + current.sliderLow.roundToInt() + "–" + current.sliderHigh.roundToInt()
                    else "Valor atual: " + current.sliderValue.roundToInt(),
                    color = NousColors.Secondary, modifier = Modifier.testTag("library-slider-reading")
                        .then(if (interval) Modifier else Modifier.semantics { hideFromAccessibility() }))
            } else if (liveDivider) {
                if (variant == "NousVerticalDivider") {
                    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Leitura", Modifier.weight(1f))
                        NousVerticalDivider(48.dp, Modifier.testTag("divider-vertical"))
                        Text("Notas", Modifier.weight(1f))
                    }
                } else {
                    Text("Leitura")
                    NousDivider(Modifier.testTag("divider-full"))
                    Text("Notas", Modifier.padding(start = 24.dp))
                    NousDivider(Modifier.testTag("divider-start"), startInset = 24.dp)
                    Text("Referências", Modifier.padding(start = 24.dp))
                    NousDivider(Modifier.testTag("divider-inner"), startInset = 24.dp, endInset = 24.dp)
                    Text("Arquivo", Modifier.padding(start = 24.dp))
                }
            } else if (edgeMenu) {
                // A real popup attached to the trailing edge, never an inline
                // picture of a menu. The selected action belongs to the sample.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ações da nota", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                    Box {
                        NousIconButton(NousSymbols.More, "Abrir menu de ações", { menuOpen = true },
                            Modifier.testTag("library-edge-menu-anchor"))
                        NousDropdownMenu(menuOpen, { menuOpen = false }) {
                            listOf("Marcar para ler", "Copiar referência", "Arquivar").forEach { action ->
                                DropdownMenuItem(text = { Text(action) }, onClick = { edit { copy(menuAction = action) }; menuOpen = false })
                            }
                        }
                    }
                }
                Text(menuAction?.let { "Última ação: " + it } ?: "Nenhuma ação selecionada",
                    color = NousColors.Secondary, modifier = Modifier.testTag("library-menu-feedback"))
            }
        }
        if (variants.size > 1) {
            val options = variants.map { it to entry.labels.getValue(it) }
            val select: (String) -> Unit = { value ->
                onChange { copy(variant = value) }
            }
            BoxWithConstraints(Modifier.fillMaxWidth().testTag("library-variant")) {
                if (maxWidth >= 88.dp * options.size && LocalDensity.current.fontScale <= 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Variante", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
                        NousSegmentedControl(options, variant, select)
                    }
                } else {
                    NousSelectField("Variante", options, variant, select, Modifier.fillMaxWidth())
                }
            }
        }
        if (entry.id == "G32") {
            NousSettingsSwitch("Habilitado", null, enabled, { value -> edit { copy(enabled = value) } },
                Modifier.testTag("library-switch-editor-enabled"))
        } else if (liveSlider) {
            NousSettingsSwitch("Habilitado", null, enabled, { value -> edit { copy(enabled = value) } })
            NousSelectField("Faixa", listOf("100" to "0–100", "200" to "0–200"),
                current.sliderMax.roundToInt().toString(), { key ->
                    val max = key.toFloat()
                    edit {
                        copy(sliderMax = max, sliderValue = snapSlider(sliderValue.coerceIn(0f, max), max, sliderSteps, variant),
                            sliderLow = sliderLow.coerceIn(0f, max), sliderHigh = sliderHigh.coerceIn(0f, max))
                    }
                }, Modifier.fillMaxWidth().testTag("library-slider-range"))
            if (variant == "SpatialPrecisionSlider") {
                NousSelectField("Passos", listOf("0" to "Contínuo", "9" to "10 intervalos", "19" to "20 intervalos"),
                    current.sliderSteps.toString(), { key ->
                        val steps = key.toInt()
                        edit { copy(sliderSteps = steps, sliderValue = snapSlider(sliderValue, sliderMax, steps, variant)) }
                    }, Modifier.fillMaxWidth().testTag("library-slider-steps"))
            } else Text("Ajuste contínuo; passos discretos disponíveis na variante de precisão.",
                color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
        }
        if (!liveDivider) {
            NousButton({
                menuOpen = false
                if (inputMode.inputMode == InputMode.Keyboard) detailsFocus.requestFocus()
                onChange { copy(editors = editors - variant) }
            }, enabled = current != initial, style = NousButtonStyle.Text) { Text("Restaurar") }
        }
        NousButton({ detailsOpen = !detailsOpen },
            Modifier.focusRequester(detailsFocus).testTag("library-technical-details"),
            style = NousButtonStyle.Text) {
            Text(if (detailsOpen) "Recolher detalhes técnicos" else "Detalhes técnicos")
        }
        if (detailsOpen) {
            Text(variant, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
            if (liveDivider) Text("Espessura de 1 dp", style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
        }
    }
}
