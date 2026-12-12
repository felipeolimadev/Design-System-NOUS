package com.felipeserver.nous.spatial.sample

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.ExperimentalComposeUiApi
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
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
internal fun librarySearchKey(value: String): String =
    Normalizer.normalize(value, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

private data class LibraryGroup(val id: String, val name: String)
private data class LibraryEntry(
    val id: String, val group: String, val name: String, val english: String,
    val purpose: String, val aliases: List<String>, val legacy: List<String>, val legacyExample: String?,
    val candidates: List<String> = emptyList()
) {
    val example = legacyExample ?: candidates.firstOrNull()
    val terms = listOf(name, english, purpose, id) + aliases + legacy + candidates
    fun matches(query: String) = librarySearchKey(query).split(Regex("\\s+")).all { word ->
        terms.any { librarySearchKey(it).contains(word) }
    }
}
private data class LibraryCatalogue(val groups: List<LibraryGroup>, val entries: List<LibraryEntry>)
private fun readLibrary(raw: String): LibraryCatalogue {
    val data = JSONObject(raw)
    require(data.getInt("schema") == 1)
    val groups = data.getJSONArray("groups").objects().map {
        LibraryGroup(it.getString("id"), it.getString("name"))
    }
    val entries = data.getJSONArray("destinations").objects().map {
        LibraryEntry(it.getString("id"), it.getString("group"), it.getString("name"), it.getString("english"),
            it.getString("purpose"), it.getJSONArray("aliases").strings(), it.getJSONArray("legacy").strings(),
            if (it.isNull("example")) null else it.getString("example"),
            it.optJSONArray("candidate_apis")?.strings().orEmpty())
    }
    require(groups.size == 6 && groups.map { it.id }.distinct().size == 6)
    require(entries.size == 37 && entries.map { it.id }.distinct().size == 37)
    require(entries.all { entry -> groups.any { it.id == entry.group } })
    return LibraryCatalogue(groups, entries)
}

/** Caller-owned editor state, keyed by the functional destination rather
 * than the responsive composition path. Popup windows are deliberately transient. */
private data class LibraryDetailState(
    val variant: String,
    val enabled: Boolean = true,
    val checked: Boolean = false,
    val reset: Int = 0,
    val axisIndex: Int = 0,
    val menuAction: String? = null,
    val sliderValue: Float = 40f,
    val sliderLow: Float = 25f,
    val sliderHigh: Float = 75f,
    val sliderMax: Float = 100f,
    val sliderSteps: Int = 0
)

private val LibraryDetailStatesSaver = Saver<SnapshotStateMap<String, LibraryDetailState>, Bundle>(
    save = { states ->
        Bundle().apply {
            states.forEach { (id, state) ->
                putBundle(id, Bundle().apply {
                    putString("variant", state.variant)
                    putBoolean("enabled", state.enabled)
                    putBoolean("checked", state.checked)
                    putInt("reset", state.reset)
                    putInt("axisIndex", state.axisIndex)
                    putString("menuAction", state.menuAction)
                    putFloat("sliderValue", state.sliderValue)
                    putFloat("sliderLow", state.sliderLow)
                    putFloat("sliderHigh", state.sliderHigh)
                    putFloat("sliderMax", state.sliderMax)
                    putInt("sliderSteps", state.sliderSteps)
                })
            }
        }
    },
    restore = { saved ->
        mutableStateMapOf<String, LibraryDetailState>().apply {
            saved.keySet().forEach { id ->
                saved.getBundle(id)?.let { state ->
                    put(id, LibraryDetailState(
                        variant = state.getString("variant").orEmpty(),
                        enabled = state.getBoolean("enabled", true),
                        checked = state.getBoolean("checked", false),
                        reset = state.getInt("reset"),
                        axisIndex = state.getInt("axisIndex"),
                        menuAction = state.getString("menuAction"),
                        sliderValue = state.getFloat("sliderValue", 40f),
                        sliderLow = state.getFloat("sliderLow", 25f),
                        sliderHigh = state.getFloat("sliderHigh", 75f),
                        sliderMax = state.getFloat("sliderMax", 100f),
                        sliderSteps = state.getInt("sliderSteps")
                    ))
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
    val appContext = context.applicationContext
    // The list and modern live editors do not need the 342 legacy variants.
    // Cache only successful parses and perform the first read off the UI thread.
    val specimens = remember(appContext) {
        lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            appContext.assets.open("figma-catalogue.tsv").bufferedReader().use { parseCatalogue(it.readLines()) }
        }
    }
    var destination by rememberSaveable { mutableStateOf("library") }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var keyboardReturnId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingRowFocus by remember { mutableStateOf<String?>(null) }
    val inputMode = LocalInputModeManager.current
    var sceneId by rememberSaveable { mutableStateOf<String?>(null) }
    var labId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("all") }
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
    fun updateGroup(value: String) { group = value; scope.launch { listState.scrollToItem(0) } }
    val selected = catalogue.entries.firstOrNull { it.id == detailId }
    val filters = remember(catalogue) { listOf("all" to "Todas as categorias") + catalogue.groups.map { it.id to it.name } }
    val destinations = listOf(
        NousDestination("library", "Biblioteca", NousSymbols.Bookmark),
        NousDestination("examples", "Exemplos", NousSymbols.Home),
        NousDestination("lab", "Laboratório", NousSymbols.Adjust)
    )
    fun closeDetail() {
        pendingRowFocus = keyboardReturnId.takeIf { inputMode.inputMode == InputMode.Keyboard }
        keyboardReturnId = null
        detailId = null
    }
    SideEffect { updateBars(dark) }
    BackHandler(!settings && (selected != null || sceneId != null || labId != null || destination != "library")) {
        when { selected != null -> closeDetail(); sceneId != null -> sceneId = null; labId != null -> labId = null; else -> destination = "library" }
    }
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
                val rail = maxWidth >= 600.dp
                val split = maxWidth >= 840.dp && LocalDensity.current.fontScale <= 1.3f
                val margin = if (maxWidth < 360.dp) 16.dp else 20.dp
                val visible = remember(catalogue, query, group) {
                    catalogue.entries.filter { (group == "all" || it.group == group) && it.matches(query) }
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
                            item(key = "filters") {
                                NousSelectField("Categoria", filters, group, { updateGroup(it) },
                                    Modifier.fillMaxWidth().testTag("library-filter"))
                            }
                            if (visible.isEmpty()) item(key = "empty") {
                                Column(Modifier.padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Nenhum componente encontrado", style = MaterialTheme.typography.titleMedium)
                                    NousButton({ updateQuery(""); updateGroup("all") }, style = NousButtonStyle.Secondary) { Text("Restaurar filtros") }
                                }
                            }
                            catalogue.groups.forEach { category ->
                                val rows = visible.filter { it.group == category.id }
                                if (rows.isNotEmpty()) {
                                    item(key = "group-" + category.id) {
                                        Text(category.name, style = MaterialTheme.typography.titleMedium,
                                            color = NousColors.Secondary, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                                    }
                                    items(rows, key = { it.id }) { entry ->
                                        val alias = entry.terms.firstOrNull {
                                            query.isNotBlank() && librarySearchKey(it).contains(librarySearchKey(query))
                                        }?.takeUnless { it == entry.name || it == entry.purpose }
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
                                        Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).focusRequester(rowFocus)
                                            .clickable(role = Role.Button) {
                                                keyboardReturnId = entry.id.takeIf { inputMode.inputMode == InputMode.Keyboard }
                                                pendingRowFocus = null
                                                leaveSearch(); detailId = entry.id
                                            }
                                            .testTag("library-entry-" + entry.id).padding(vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(when (entry.group) {
                                                "actions" -> NousSymbols.Add
                                                "navigation" -> NousSymbols.Home
                                                "selection" -> NousSymbols.Check
                                                "text" -> NousSymbols.Search
                                                "communication" -> NousSymbols.More
                                                else -> NousSymbols.Bookmark
                                            }, null, Modifier.size(28.dp), tint = NousColors.Olive)
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(entry.name, style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                                                Text(entry.purpose, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
                                                if (alias != null) Text(alias, style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
                                                if (entry.example == null) Text("Em preparação", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
                                                else if (entry.candidates.isNotEmpty()) Text("Candidato", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
                                            }
                                        }
                                        HorizontalDivider(color = NousColors.Border)
                                    }
                                }
                            }
                        }
                    }
                }
                val nav: @Composable () -> Unit = {
                    if (rail) {
                        Column(Modifier.width(132.dp).fillMaxHeight().testTag("library-navigation-rail").verticalScroll(rememberScrollState()).selectableGroup().padding(8.dp)) {
                            destinations.forEach { item ->
                                SampleNavItem(item, destination == item.id, Modifier.fillMaxWidth()) {
                                    leaveSearch(); destination = item.id; detailId = null; sceneId = null; labId = null
                                    keyboardReturnId = null; pendingRowFocus = null
                                }
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth().testTag("library-navigation-bottom").selectableGroup().padding(horizontal = 4.dp)) {
                            destinations.forEach { item ->
                                SampleNavItem(item, destination == item.id, Modifier.weight(1f)) {
                                    leaveSearch(); destination = item.id; detailId = null; sceneId = null; labId = null
                                    keyboardReturnId = null; pendingRowFocus = null
                                }
                            }
                        }
                    }
                }
                val page: @Composable () -> Unit = {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = margin, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (selected != null || sceneId != null || labId != null) NousButton({ if (selected != null) closeDetail() else { sceneId = null; labId = null } }, style = NousButtonStyle.Text) { Text("Voltar") }
                            Text(if (selected != null) "Componentes" else if (sceneId != null) "Exemplos" else if (labId != null) "Laboratório" else if (destination == "library" && compactHeight) "Biblioteca" else "NOUS", Modifier.weight(1f),
                                color = NousColors.Ink, style = MaterialTheme.typography.titleMedium)
                            NousIconButton(NousSymbols.Adjust, "Tema e acessibilidade", { settings = true }, Modifier.testTag("library-settings"))
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            when (destination) {
                                "library" -> if (selected == null) library() else {
                                    val detail: @Composable () -> Unit = {
                                        holder.SaveableStateProvider(selected.id) {
                                            val fallback = LibraryDetailState(selected.example.orEmpty())
                                            LibraryDetail(selected, specimens, dark, margin,
                                                detailStates[selected.id] ?: fallback) { update ->
                                                detailStates[selected.id] = (detailStates[selected.id] ?: fallback).update()
                                            }
                                        }
                                    }
                                    if (split) Row(Modifier.fillMaxSize().testTag("library-split")) {
                                        Box(Modifier.weight(1f)) { library() }
                                        Box(Modifier.weight(1f)) { detail() }
                                    } else detail()
                                }
                                "examples" -> if (sceneId == null) {
                                    SampleSceneIndex(margin, { sceneId = it }) {
                                        context.startActivity(Intent(context, MainActivity::class.java))
                                    }
                                } else {
                                    holder.SaveableStateProvider("scene-" + sceneId) {
                                        SampleScene(requireNotNull(sceneId), margin)
                                    }
                                }
                                else -> if (labId == null) {
                                    SampleLabIndex(margin, { labId = it }, { settings = true }) {
                                        context.startActivity(Intent(context, ContinuousCatalogueActivity::class.java))
                                    }
                                } else {
                                    holder.SaveableStateProvider("lab-" + labId) {
                                        SampleLaboratory(requireNotNull(labId), margin, { settings = true })
                                    }
                                }
                            }
                        }
                        if (!rail) { HorizontalDivider(color = NousColors.Border); nav() }
                    }
                }
                if (rail) Row(Modifier.fillMaxSize()) {
                    nav()
                    VerticalDivider(color = NousColors.Border)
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
    Column(modifier.heightIn(min = 64.dp).testTag("library-nav-" + item.id).selectable(selected, role = Role.Tab, onClick = onSelect)
        .padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.background(if (selected) NousColors.OliveSoft else NousColors.Canvas, NousShapes.control)
            .padding(horizontal = 14.dp, vertical = 6.dp)) {
            Icon(item.icon, null, Modifier.size(24.dp), tint = if (selected) NousColors.Olive else NousColors.Secondary)
        }
        Text(item.label, style = MaterialTheme.typography.labelMedium,
            color = if (selected) NousColors.Ink else NousColors.Secondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

private fun snapSlider(value: Float, max: Float, steps: Int, variant: String): Float {
    val bounded = value.coerceIn(0f, max)
    if (variant != "SpatialPrecisionSlider" || steps == 0) return bounded
    val intervals = steps + 1
    return (bounded / max * intervals).roundToInt() * max / intervals
}

@Composable
private fun LibraryDetail(entry: LibraryEntry, specimens: Lazy<List<CatalogueEntry>>, dark: Boolean,
    margin: androidx.compose.ui.unit.Dp, state: LibraryDetailState, onChange: (LibraryDetailState.() -> LibraryDetailState) -> Unit) {
    val (variant, enabled, checked, reset, axisIndex, menuAction) = state
    var menuOpen by remember(variant, reset) { mutableStateOf(false) }
    val edgeMenu = entry.id == "G27" && variant == "NousDropdownMenu"
    val liveSlider = entry.id == "G30"
    val liveDivider = entry.id == "G25" && entry.candidates.isNotEmpty()
    val variants = if (entry.id == "G32") listOf("NousSwitch", "NousSettingsSwitch", "SpatialTactileSwitch") else entry.legacy + entry.candidates
    val needsLegacy = entry.example != null && entry.id != "G32" && !liveSlider && !edgeMenu && !liveDivider
    var loadAttempt by remember { mutableIntStateOf(0) }
    val legacyResult by produceState<Result<List<CatalogueEntry>>?>(
        initialValue = if (needsLegacy && specimens.isInitialized()) Result.success(specimens.value) else null,
        specimens, needsLegacy, loadAttempt
    ) {
        if (!needsLegacy) {
            value = null
        } else {
            value = null
            value = try {
                Result.success(withContext(Dispatchers.IO) { specimens.value })
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Result.failure(failure)
            }
        }
    }
    val matching = remember(legacyResult, variant, dark, needsLegacy) {
        if (needsLegacy) legacyResult?.getOrNull().orEmpty().filter { it.component == variant && it.dark == dark }
        else emptyList()
    }
    val specimen = matching.getOrNull(axisIndex)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin).testTag("library-detail-" + entry.id),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(entry.name, style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
        Text(entry.purpose, style = MaterialTheme.typography.bodyLarge, color = NousColors.Secondary)
        if (entry.example == null) {
            Text("Componente em preparação. Nenhuma demonstração disponível.", style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        Column(Modifier.fillMaxWidth().background(NousColors.Surface, NousShapes.card).padding(16.dp).testTag("library-specimen"),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entry.id == "G32") when (variant) {
                "NousSwitch" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NousSwitch(checked, { value -> onChange { copy(checked = value) } }, Modifier.testTag("library-switch").semantics { contentDescription = "Preferência" }, enabled = enabled)
                    Text("Preferência")
                }
                "NousSettingsSwitch" -> NousSettingsSwitch("Preferência", "Alternância em lista", checked, { value -> onChange { copy(checked = value) } }, enabled = enabled)
                else -> SpatialTactileSwitch("Preferência", "Resposta tátil", checked, { value -> onChange { copy(checked = value) } }, enabled = enabled)
            } else if (liveSlider) {
                val range = 0f..state.sliderMax
                when (variant) {
                    "NousRangeSlider" -> NousRangeSlider(state.sliderLow..state.sliderHigh,
                        { value -> onChange { copy(sliderLow = value.start, sliderHigh = value.endInclusive) } },
                        Modifier.fillMaxWidth().testTag("library-range-slider"), valueRange = range, enabled = enabled)
                    "SpatialPrecisionSlider" -> SpatialPrecisionSlider(state.sliderValue,
                        { value -> onChange { copy(sliderValue = value) } }, "Valor", enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("library-precision-slider"),
                        range = range, steps = state.sliderSteps, display = { it.roundToInt().toString() })
                    else -> NousSlider(state.sliderValue, { value -> onChange { copy(sliderValue = value) } },
                        Modifier.fillMaxWidth().testTag("library-slider").semantics { contentDescription = "Valor" },
                        valueRange = range, enabled = enabled)
                }
                Text(if (variant == "NousRangeSlider") "Intervalo: " + state.sliderLow.roundToInt() + "–" + state.sliderHigh.roundToInt()
                    else "Valor atual: " + state.sliderValue.roundToInt(),
                    color = NousColors.Secondary, modifier = Modifier.testTag("library-slider-reading"))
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
                Text("Candidato Android · 1 dp · sem interação", color = NousColors.Secondary,
                    style = MaterialTheme.typography.labelSmall)
            } else if (edgeMenu) {
                // A real popup attached to the trailing edge, never an inline
                // picture of a menu. The selected action belongs to the sample.
                Text("Ações da nota", style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                Box(Modifier.fillMaxWidth()) {
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        NousIconButton(NousSymbols.More, "Abrir menu de ações", { menuOpen = true },
                            Modifier.testTag("library-edge-menu-anchor"))
                        NousDropdownMenu(menuOpen, { menuOpen = false }) {
                            listOf("Marcar para ler", "Copiar referência", "Arquivar").forEach { action ->
                                DropdownMenuItem(text = { Text(action) }, onClick = { onChange { copy(menuAction = action) }; menuOpen = false })
                            }
                        }
                    }
                }
                Text(menuAction?.let { "Última ação: " + it } ?: "Nenhuma ação selecionada",
                    color = NousColors.Secondary, modifier = Modifier.testTag("library-menu-feedback"))
            } else if (legacyResult == null) {
                Row(Modifier.fillMaxWidth().testTag("library-legacy-loading"),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NousProgress(Modifier.size(24.dp))
                    Text("Carregando referência…", color = NousColors.Secondary)
                }
            } else if (legacyResult?.isFailure == true) {
                Text("Não foi possível carregar a referência.", modifier = Modifier.testTag("library-legacy-error"))
                NousButton({ loadAttempt++ }, style = NousButtonStyle.Secondary) { Text("Tentar novamente") }
            } else if (specimen != null) {
                Box(Modifier.fillMaxWidth().testTag("library-legacy-ready")) {
                    key(specimen.id, reset) { CatalogueSpecimen(specimen) }
                }
                Text("Espécime legado · não representa a ficha consolidada", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
            } else Text("Espécime indisponível neste tema.")
        }
        Text("Variante", style = MaterialTheme.typography.titleMedium)
        NousSelectField("Variante", variants.map { it to it }, variant, { value -> onChange { copy(variant = value, axisIndex = 0, sliderValue = snapSlider(sliderValue, sliderMax, sliderSteps, value)) } }, Modifier.fillMaxWidth())
        if (entry.id == "G32") {
            NousSettingsSwitch("Ligado", null, checked, { value -> onChange { copy(checked = value) } }, Modifier.testTag("library-switch-editor-value"))
            NousSettingsSwitch("Habilitado", null, enabled, { value -> onChange { copy(enabled = value) } }, Modifier.testTag("library-switch-editor-enabled"))
            Text(if (checked) "Estado atual: ligado" else "Estado atual: desligado", color = NousColors.Secondary)
        } else if (liveSlider) {
            NousSettingsSwitch("Habilitado", null, enabled, { value -> onChange { copy(enabled = value) } })
            NousSelectField("Faixa", listOf("100" to "0–100", "200" to "0–200"),
                state.sliderMax.roundToInt().toString(), { key ->
                    val max = key.toFloat()
                    onChange {
                        copy(sliderMax = max, sliderValue = snapSlider(sliderValue.coerceIn(0f, max), max, sliderSteps, variant),
                            sliderLow = sliderLow.coerceIn(0f, max), sliderHigh = sliderHigh.coerceIn(0f, max))
                    }
                }, Modifier.fillMaxWidth().testTag("library-slider-range"))
            if (variant == "SpatialPrecisionSlider") {
                NousSelectField("Passos", listOf("0" to "Contínuo", "9" to "10 intervalos", "19" to "20 intervalos"),
                    state.sliderSteps.toString(), { key ->
                        val steps = key.toInt()
                        onChange { copy(sliderSteps = steps, sliderValue = snapSlider(sliderValue, sliderMax, steps, variant)) }
                    }, Modifier.fillMaxWidth().testTag("library-slider-steps"))
            } else Text("Ajuste contínuo; passos discretos disponíveis na variante de precisão.",
                color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
        } else if (!edgeMenu && matching.isNotEmpty()) {
            NousSelectField("Estado de referência", matching.mapIndexed { index, item -> index.toString() to item.label },
                axisIndex.toString(), { value -> onChange { copy(axisIndex = value.toInt()) } }, Modifier.fillMaxWidth())
        }
        NousButton({ menuOpen = false; onChange { LibraryDetailState(entry.example.orEmpty(), reset = reset + 1) } },
            Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Restaurar") }
        Text("Uso", style = MaterialTheme.typography.titleMedium)
        Text(entry.purpose)
        Text("Implementação", style = MaterialTheme.typography.titleMedium)
        variants.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary) }
    }
}
