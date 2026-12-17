package com.nous.catalog

import java.text.Normalizer
import java.util.Locale

internal data class CatalogDestination(
    val id: String, val page: Int, val title: String, val detail: String,
    val keywords: String = "", val group: Int = -1,
)

internal val catalogFamilies = listOf(
    CatalogDestination("controls", 0, "Controls", "Buttons, selection, inputs and instruments", "controles botões"),
    CatalogDestination("cards", 1, "Cards", "Content, collections and empty states", "cartões conteúdo"),
    CatalogDestination("bars", 2, "Bars", "Navigation and contextual actions", "barras navegação"),
    CatalogDestination("style", 3, "Style", "Theme, appearance and credits", "estilo configurações"),
    CatalogDestination("labs", 4, "Laboratories", "Foundation, optics and motion", "laboratórios testes desempenho"),
)
internal val catalogSpecimens = listOf(
    CatalogDestination("buttons", 0, "Buttons", "Pill, circle and chip", "botão ação GlassPill GlassCircle GlassChip"),
    CatalogDestination("selection", 0, "Selection", "Toggle, slider, radio and tick", "seleção switch checkbox GlassToggle GlassSlider GlassRadio GlassTick"),
    CatalogDestination("input", 0, "Input", "Text field", "campo texto GlassTextField"),
    CatalogDestination("feedback", 0, "Feedback", "Loader, sheet, dialog and toast", "diálogo carregamento GlassLoader GlassSheet GlassDialog GlassToast GlassTextAction"),
    CatalogDestination("rows", 0, "Rows", "Structured list row", "lista GlassRow"),
    CatalogDestination("instruments", 0, "Instruments", "Felt slider, dial and tool tab", "instrumentos FeltSlider StraightenDial ToolTab"),
    CatalogDestination("checklist", 1, "Checklist", "Interactive list card", "ListCard lista tarefas"),
    CatalogDestination("note", 1, "Paper card", "Note surface", "NoteCard nota"),
    CatalogDestination("collection", 1, "Collection card", "Files and count", "CollectionCard arquivos"),
    CatalogDestination("stack", 1, "Layered card", "Stack and photo chip", "StackCard PhotoChip camadas"),
    CatalogDestination("voice", 1, "Recording", "Voice card and playback", "VoiceCard áudio gravação"),
    CatalogDestination("empty", 1, "Empty state", "Illustrated empty hero", "EmptyHero vazio"),
    CatalogDestination("mascot", 1, "Mascot", "Illustrated character", "mascote"),
    CatalogDestination("topbar", 2, "Top bar & search", "GlassTopBar and SearchBar", "barra superior busca"),
    CatalogDestination("quick", 2, "Quick toolbar", "QuickToolbar actions", "ferramentas"),
    CatalogDestination("sub", 2, "Sub toolbar", "SubToolbar and selection", "ferramentas editar"),
    CatalogDestination("dock", 2, "Create dock", "Floating cascading fan", "CreateDock navegação flutuante"),
    CatalogDestination("theme", 4, "Theme foundation lab", "Typography, shape and spacing", "tema tipografia", 0),
    CatalogDestination("feedback-colors", 4, "Feedback colors lab", "Focus, error and action roles", "cores foco erro", 0),
    CatalogDestination("selection-colors", 4, "Selection colors lab", "Independent control colors", "cores seleção", 0),
    CatalogDestination("material", 4, "Material policy lab", "Explicit surface roles", "materiais superfícies", 0),
    CatalogDestination("text-action", 4, "Text action lab", "Activation and disabled semantics", "texto acessibilidade", 0),
    CatalogDestination("export", 4, "Optical export lab", "Shared source recording", "captura", 1),
    CatalogDestination("invalidation", 4, "Effect invalidation lab", "Effect creation and reuse", "cache efeito", 1),
    CatalogDestination("resolution", 4, "Optical resolution lab", "Frosted raster targets", "blur vidro fosco", 1),
    CatalogDestination("lens-resolution", 4, "Lens resolution lab", "Refractive raster targets", "lente refração", 1),
    CatalogDestination("dispersion", 4, "Dispersion resolution lab", "Chromatic sampling", "dispersão shader", 1),
    CatalogDestination("tabs", 4, "Tabs optical lab", "Layer attribution and frame metrics", "abas desempenho", 1),
    CatalogDestination("deadline", 4, "Deadline quality lab", "Adaptive render policy", "qualidade desempenho", 1),
    CatalogDestination("morph", 4, "Morph lifecycle lab", "Open, select and dismiss", "morphing animação", 2),
    CatalogDestination("reduced-morph", 4, "Reduced morph lab", "Reduced motion lifecycle", "movimento reduzido", 2),
    CatalogDestination("motion-feedback", 4, "Motion feedback lab", "Activity beam, waves and transient feedback", "border beam distortion wave onda NousActivityBeam NousDistortionWave NousTransientFeedback", 2),
)
/** Reviewed visual refinement of the sample, not a release/accessibility/performance certification.
 * Update only after inspecting evidence for this specimen in both themes.
 */
internal val catalogRefinementEvidence = mapOf(
    "buttons" to 49916155044L,
    "selection" to 49916155044L,
    "input" to 49916155044L,
    "feedback" to 49916155044L,
    "instruments" to 49916155044L,
    "rows" to 49956463717L,
    "checklist" to 49916155044L,
    "note" to 49916155044L,
    "collection" to 49916155044L,
    "stack" to 49916155044L,
    "voice" to 49916155044L,
    "empty" to 49956463717L,
    "mascot" to 49956463717L,
    "topbar" to 49916155044L,
    "quick" to 49916155044L,
    "sub" to 49916155044L,
    "dock" to 49916155044L,
)
internal fun catalogRefined(id: String): Boolean = id in catalogRefinementEvidence

private fun normalized(value: String) = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)

internal fun catalogSearch(query: String): List<CatalogDestination> {
    val terms = normalized(query).trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (terms.isEmpty()) return emptyList()
    return (catalogFamilies + catalogSpecimens).filter {
        val family = catalogFamilies.first { f -> f.page == it.page }.title
        val searchable = normalized("${it.title} ${it.detail} ${it.keywords} $family")
        terms.all { term -> term in searchable }
    }
}
