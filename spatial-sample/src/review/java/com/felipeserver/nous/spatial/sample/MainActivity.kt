package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.motion.*
import com.felipeserver.nous.designsystem.spatial.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpatialSample { dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
}
private enum class Demo(val label: String, val profile: NousProductProfile, val direction: SpatialDirection) {
    Hub("NOUS Hub", NousProductProfile.Workspace, SpatialDirection.Editorial),
    Orbit("Orbit", NousProductProfile.Utility, SpatialDirection.Spatial),
    Folio("Folio", NousProductProfile.Editorial, SpatialDirection.Editorial),
    Lens("Lens", NousProductProfile.Immersive, SpatialDirection.Tactile),
    Components("Componentes", NousProductProfile.Editorial, SpatialDirection.Editorial)
}

@Composable
private fun SpatialSample(updateBars: (Boolean) -> Unit) {
    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    SideEffect { updateBars(dark) }
    var reduce by rememberSaveable { mutableStateOf(false) }
    var motion by rememberSaveable { mutableStateOf(false) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var scale by rememberSaveable { mutableFloatStateOf(1f) }
    var demoId by rememberSaveable { mutableStateOf(Demo.Components.name) }
    var directionId by rememberSaveable { mutableStateOf(SpatialDirection.Editorial.name) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var switcher by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf("home") }
    var compact by rememberSaveable { mutableStateOf(false) }
    var contextual by rememberSaveable { mutableStateOf(false) }
    var note by rememberSaveable { mutableStateOf("Demonstração local · sem serviços externos") }
    var query by rememberSaveable { mutableStateOf("") }
    var iso by rememberSaveable { mutableFloatStateOf(100f) }
    var reading by rememberSaveable { mutableStateOf(false) }
    var taskComposition by rememberSaveable { mutableStateOf(false) }
    var precision by rememberSaveable { mutableStateOf(false) }
    val demo = Demo.valueOf(demoId)
    val candidate = taskComposition && demo != Demo.Components
    // Separate caller-owned library/reader state from the changing content key.
    var folioFilter by rememberSaveable(demoId) { mutableStateOf("all") }
    val folioLibraryScroll = key(demoId) { rememberScrollState() }
    val folioReaderScroll = key(demoId) { rememberScrollState() }
    val density = LocalDensity.current
    val actions = listOf( NousAction("search","Pesquisar",NousSymbols.Search), NousAction("save","Salvar",NousSymbols.Bookmark), NousAction("settings","Preferências",NousSymbols.Adjust))
    val destinations = listOf(NousDestination("home","Início",NousSymbols.Home),
        NousDestination("library","Coleção",NousSymbols.Bookmark),NousDestination("search","Busca",NousSymbols.Search))
    fun selectDemo(item: Demo) {
        demoId = item.name; directionId = item.direction.name; switcher = false; selected = "home"; reading = false; contextual = false
        note = "Demonstração local · sem serviços externos"
        query = ""; precision = false
    }
    val onAction: (String) -> Unit = { id -> when(id) {
        "menu" -> switcher = true
        "settings" -> settings = true
        "search" -> selected = "search"
        "save" -> { note = "Salvo na demonstração"; contextual = true }
        else -> note = id
    } }
    BackHandler(settings || switcher || precision || reading || contextual || demo != Demo.Components) {
        when { settings -> settings = false; switcher -> switcher = false; precision -> precision = false; contextual -> contextual = false; reading -> reading = false; else -> selectDemo(Demo.Components) }
    }
    OrganicSpatialTheme(demo.profile, SpatialDirection.valueOf(directionId), dark, reduce, motion) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * scale),
            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            SpatialScaffold(modifier = Modifier.testTag(if (NousColors.Canvas.luminance() < .5f) "spatial-theme-dark" else "spatial-theme-light"), top = {
                SpatialSplitBar(if (candidate) actions.filter { it.id == "settings" } else actions, onAction, "Mais ações", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    leading = NousAction("menu","Escolher demonstração",NousSymbols.Home), contextLabel = if (demo == Demo.Components) "nous." else demo.label)
            }, bottom = {
                if (candidate && demo == Demo.Lens) {
                    P0CaptureBar(iso, { precision = true }, { note = "Captura simulada · ISO " + iso.toInt() })
                } else if (candidate && demo == Demo.Folio && reading) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center) {
                        NousButton({ reading = false }, style = NousButtonStyle.Secondary) { Text("Voltar à biblioteca") }
                    }
                } else if (!candidate || demo == Demo.Hub || demo == Demo.Folio) Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (demo == Demo.Hub || (!candidate && (demo == Demo.Orbit || selected == "search"))) {
                        SpatialCompactComposer(query, { query = it }, if (demo == Demo.Orbit) "Pesquisar ou digitar endereço" else "Pesquisar ou perguntar",
                            "Ir", { note = "Comando demonstrado: " + query; query = "" }, actions = actions.take(2),
                            onAction = onAction, moreLabel = "Mais")
                    }
                    if (!candidate || demo == Demo.Folio) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f, fill = false)) {
                            SpatialDock(destinations, selected, { selected = it; note = "Destino: " + it }, "Mais destinos", compact = compact)
                        }
                        NousFloatingButton(NousSymbols.Add, "Trocar demonstração", { switcher = true })
                    }
                }
            }, contextual = {
                if (contextual) SpatialContextCapsule("Selecionado", "Limpar seleção", { contextual = false },
                    actions.take(2), onAction, "Mais", Modifier.padding(12.dp))
            }, content = { padding ->
                key(demoId, selected, reading, candidate) {
                    val scroll = if (candidate && demo == Demo.Folio) {
                        if (reading) folioReaderScroll else folioLibraryScroll
                    } else rememberScrollState()
                    Column(Modifier.fillMaxSize().testTag("spatial-direction-$directionId").padding(padding).verticalScroll(scroll).padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(if (candidate) 12.dp else 16.dp)) {
                        when (demo) {
                            Demo.Components -> ComponentGallery(note, { note = it }, { contextual = !contextual }, compact, { compact = !compact }, { settings = true }, { switcher = true })
                            Demo.Hub -> if (candidate) P0Hub(note, { note = it; contextual = true }) else HubDemo(note, { note = it }, { contextual = true })
                            Demo.Orbit -> if (candidate) P0Orbit(query, { query = it }, note, { note = it }) else OrbitDemo(note, { reading = !reading }, reading)
                            Demo.Folio -> if (candidate) P0Folio(reading, { reading = !reading }, { contextual = true }, folioFilter, { folioFilter = it }) else FolioDemo(reading, { reading = !reading }, { contextual = true })
                            Demo.Lens -> if (candidate) P0Lens(iso, note) { modifier, zoom -> AbstractScene(modifier, zoom) } else LensDemo(iso, { iso = it }, note, { note = it })
                        }
                    }
                }
            })
            if (precision && candidate && demo == Demo.Lens) SpatialActionSheet({ precision = false }, footer = {
                NousButton({ precision = false }, Modifier.fillMaxWidth()) { Text("Concluir ajuste") }
            }) {
                SpatialEditorialHeader("LENS / AJUSTE FINO", "Sensibilidade.")
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SpatialPrecisionDial(iso, { iso = it }, 50f..400f, 10f, "ISO", "Menos", "Mais", display = { it.toInt().toString() })
                }
            }
            if (switcher) SpatialActionSheet({ switcher = false }) {
                SpatialEditorialHeader("NOUS / EXPERIÊNCIAS", "Explore.", "Todas são simulações; nenhum app real será alterado.")
                Demo.entries.forEach { item ->
                    NousListItem(item.label, subtitle = item.direction.name, onClick = { selectDemo(item) })
                }
            }
            if (settings) SpatialActionSheet({ settings = false }, footer = {
                NousButton({ settings = false }, Modifier.fillMaxWidth()) { Text("Concluir") }
            }) {
                SpatialEditorialHeader("NOUS / LAB", "Preferências.")
                SpatialTactileSwitch("Tema escuro", null, dark, { dark = it })
                SpatialTactileSwitch("Reduzir transparência", null, reduce, { reduce = it })
                SpatialTactileSwitch("Reduzir movimento", null, motion, { motion = it })
                SpatialTactileSwitch("Layout RTL", null, rtl, { rtl = it })
                SpatialTactileSwitch("Dock compacto", null, compact, { compact = it })
                SpatialTactileSwitch("Composição por tarefa (P0)", "Comparar com a composição original", taskComposition, { taskComposition = it; precision = false })
                NousSelectField("Direção visual", SpatialDirection.entries.map { it.name to it.name }, directionId, { directionId = it })
                SpatialPrecisionSlider(scale, { scale = it }, "Escala tipográfica", range = 1f..2f, steps = 3, display = { "${(it * 100).toInt()}%" })
            }
        }
    }
}

@Composable
private fun Section(label: String) { Text(label, style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary) }

@Composable
private fun ComponentGallery(note: String, onNote: (String) -> Unit, onContext: () -> Unit,
    compact: Boolean, onCompact: () -> Unit, onSettings: () -> Unit, onProducts: () -> Unit) {
    var menu by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf("") }
    var value by rememberSaveable { mutableFloatStateOf(100f) }
    var toggle by rememberSaveable { mutableStateOf(true) }
    var filter by rememberSaveable { mutableStateOf("all") }
    var range by remember { mutableStateOf(.25f.. .75f) }
    val actions = listOf(NousAction("Nova coleção","Nova coleção",NousSymbols.Add),
        NousAction("Salvar link","Salvar link",NousSymbols.Link), NousAction("Importar","Importar",NousSymbols.Bookmark))
    SpatialEditorialHeader("NOUS / ORGANIC SPATIAL 01", "Interfaces que respiram.", "Toque nos controles, explore os materiais e compare as quatro experiências.")
    SpatialSurface(SpatialMaterial.Mineral, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("A linguagem em ação.", style = MaterialTheme.typography.headlineMedium)
            Text("Editorial · Tátil · Espacial", style = MaterialTheme.typography.bodyMedium)
            Button(onProducts, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary,
                contentColor = MaterialTheme.colorScheme.primary)) { Text("Explorar aplicativos") }
        }
    }
    Section("01 / NAVEGAÇÃO E INTERAÇÃO")
    Text(note, color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
    NousButton(onContext) { Text("Ativar ferramentas contextuais") }
    SpatialTactileSwitch("Dock compacto", "Recolher os destinos", compact, { onCompact() })
    SpatialMorphMenu(menu, { menu = it }, "Criar", "Fechar", actions, onNote, Modifier.fillMaxWidth())
    SpatialComposer(input, { input = it }, "Pesquisar ou executar ação", "Ir", { onNote(input); input = "" }, actions = actions, onAction = onNote, moreLabel = "Mais")
    Section("02 / CONTROLES TÁTEIS")
    SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SpatialPrecisionDial(value, { value = it }, 50f..400f, 10f, "ISO", "Menos", "Mais", display = { it.toInt().toString() })
            SpatialPrecisionSlider(value, { value = it }, "Sensibilidade", range = 50f..400f, display = { it.toInt().toString() })
            SpatialTactileSwitch("Feedback", "Controle de demonstração", toggle, { toggle = it })
            NousRangeSlider(range, { range = it })
        }
    }
    Section("03 / SELEÇÃO E FEEDBACK")
    NousSegmentedControl(listOf("all" to "Tudo", "saved" to "Salvos", "new" to "Novos"), filter, { filter = it })
    NousStatus.entries.forEach { NousStatusBadge(it.name, it) }
    NousBanner("Conexão local", "Exemplo de feedback sem interromper o conteúdo.", NousStatus.Info)
    NousActionButton("Carregando", {}, loading = true)
    NousActionButton("Indisponível", {}, enabled = false)
    Section("04 / MATERIAIS")
    var showFigmaMaterials by rememberSaveable { mutableStateOf(false) }
    NousButton({ showFigmaMaterials = !showFigmaMaterials }, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) {
        Text(if (showFigmaMaterials) "Fechar catálogo Figma de materiais" else "Abrir catálogo Figma de materiais")
    }
    if (showFigmaMaterials) MaterialReferenceLab(historical = true)
    NousGlassHost(Modifier.fillMaxWidth().height(245.dp).testTag("spatial-material-lab"), background = {
        Column(Modifier.fillMaxSize()) {
            // Repeated hard boundaries expose diffusion versus refraction on the
            // same backdrop, including contrast extremes (synthetic colors).
            repeat(2) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    listOf(Color.Black, NousColors.Clay, NousColors.OliveSoft, Color.White).forEach { c ->
                        Box(Modifier.weight(1f).fillMaxHeight().background(c))
                    }
                }
            }
        }
    }, content = {
        Column(Modifier.align(Alignment.Center).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SpatialSurface(SpatialMaterial.Frost, SpatialLayer.Navigation, Modifier.fillMaxWidth(), NousColors.Canvas) { Column(Modifier.padding(16.dp)) {
                Text("Frost · vidro fosco", style = MaterialTheme.typography.titleMedium)
                Text("Difusão · navegação", style = MaterialTheme.typography.labelMedium)
            } }
            SpatialSurface(SpatialMaterial.Optical, SpatialLayer.Contextual, Modifier.fillMaxWidth(), NousColors.Canvas) { Column(Modifier.padding(16.dp)) {
                Text("Optical · vidro claro", style = MaterialTheme.typography.titleMedium)
                Text("Refração · contexto", style = MaterialTheme.typography.labelMedium)
            } }
        }
    })
    SpatialMaterial.entries.filter { it != SpatialMaterial.Optical && it != SpatialMaterial.Frost }.forEach { material ->
        SpatialSurface(material, SpatialLayer.Content, Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(material.name, style = MaterialTheme.typography.titleMedium)
                Text("Material", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Section("05 / PREFERÊNCIAS")
    NousButton(onSettings, Modifier.fillMaxWidth()) { Text("Tema, direção e acessibilidade") }
    var showStudy by rememberSaveable { mutableStateOf(false) }
    NousButton({ showStudy = !showStudy }, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) {
        Text(if (showStudy) "Fechar laboratório P0" else "Abrir laboratório P0")
    }
    if (showStudy) P0StudyLab()
}

@Composable
private fun HubDemo(note: String, onNote: (String) -> Unit, onSelect: () -> Unit) {
    SpatialEditorialHeader("WORKSPACE / 01","Seus modelos.","Inteligência no seu dispositivo.")
    SpatialSurface(SpatialMaterial.Mineral, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("MODELO ATIVO", style = MaterialTheme.typography.labelMedium)
            Text("Qwen 3", style = MaterialTheme.typography.headlineLarge)
            Text("Local · Pronto", style = MaterialTheme.typography.bodyMedium)
            SpatialMetadata("ONNX", "4,2 GB")
        }
    }
    SpatialEditorialGrid(feature = {
        SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
            SpatialMetadata("MODELOS", "08", Modifier.padding(20.dp))
        }
    }, secondary = {
        SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
            SpatialMetadata("ARMAZENAMENTO", "12 GB", Modifier.padding(20.dp))
        }
    })
    Section("MODELOS RECENTES")
    listOf("Gemma","Llama","Qwen").forEach { model ->
        NousListItem(model, subtitle = "Amostra · modelo local", leading = { Icon(NousSymbols.Bookmark, null) },
            onClick = { onNote("Selecionado: " + model); onSelect() })
    }
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
}
@Composable
private fun OrbitDemo(note: String, onRead: () -> Unit, reading: Boolean) {
    SpatialEditorialHeader("EXPLORE / WEB", if (reading) "Arquitetura do cotidiano." else "Descubra.", "Uma maneira mais tranquila de navegar.")
    if (reading) {
        Text("O espaço entre as coisas é tão importante quanto as próprias coisas. Uma composição cuidadosa revela o essencial.", style = MaterialTheme.typography.bodyLarge)
        Text("Este artigo é uma amostra editorial local. A barra inferior demonstra pesquisa e navegação, sem abrir sites.", style = MaterialTheme.typography.bodyLarge)
        NousButton(onRead) { Text("Voltar para explorar") }
    } else {
        SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Section("CONTINUE EXPLORANDO")
                Text("A arquitetura silenciosa do cotidiano", style = MaterialTheme.typography.headlineMedium)
                AbstractScene(Modifier.fillMaxWidth().height(152.dp))
                NousButton(onRead) { Text("Abrir artigo de exemplo") }
            }
        }
        Section("PÁGINAS RECENTES")
        NousListItem("Design Journal", subtitle = "Página de exemplo", onClick = onRead)
        NousListItem("Notas de pesquisa", subtitle = "Salvo", onClick = onRead)
    }
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
}

@Composable
private fun FolioDemo(reading: Boolean, onRead: () -> Unit, onSelect: () -> Unit) {
    if (reading) {
        SpatialEditorialHeader("LEITURA / ENSAIO", "A arte de prestar atenção.", "Uma pausa em meio ao ruído.")
        val copy = listOf("A atenção é uma maneira de habitar o mundo. Quando reduzimos o ruído, percebemos detalhes que antes passavam despercebidos.",
            "As ideias não precisam competir por espaço. Uma página pode respirar, e cada palavra pode encontrar seu lugar.",
            "O design também é uma escolha sobre o que merece nossa atenção. A tecnologia mais agradável permite que a tarefa venha primeiro.")
        copy.forEach { Text(it, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NousFonts.Editorial)) }
        NousButton(onSelect) { Text("Demonstrar seleção de texto") }
        NousButton(onRead, style = NousButtonStyle.Text) { Text("Voltar à biblioteca") }
    } else {
        SpatialEditorialHeader("BIBLIOTECA / 01","Ideias reunidas.","Um espaço pessoal para leitura.")
        SpatialSurface(SpatialMaterial.Mineral, SpatialLayer.Content, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CONTINUE LENDO", style = MaterialTheme.typography.labelSmall)
                Text("A arte de prestar atenção", style = MaterialTheme.typography.headlineLarge)
                Text("Ensaio · 62% concluído")
                Button(onRead, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary, contentColor = MaterialTheme.colorScheme.primary)) { Text("Ler") }
            }
        }
        var filter by rememberSaveable { mutableStateOf("all") }
        NousSegmentedControl(listOf("all" to "Tudo","unread" to "Não lidos","notes" to "Notas"), filter, { filter = it })
        Section("SUA COLEÇÃO")
        listOf("Design para a calma","Um livro de pequenas coisas","Notas sobre a luz").forEachIndexed { i, title ->
            NousListItem(title, subtitle = "${6 + i * 3} min · amostra", leading = { Icon(NousSymbols.Bookmark,null) }, onClick = onRead)
        }
    }
}

@Composable
private fun AbstractScene(modifier: Modifier = Modifier, zoom: Float = 1f) {
    val palette = NousColors.current
    Canvas(modifier.clipToBounds().background(palette.oliveSoft, SpatialGeometry.content)) {
        drawRect(Brush.verticalGradient(listOf(palette.muted, palette.oliveSoft)))
        val r = size.minDimension * .34f * zoom
        drawCircle(palette.olive, r, Offset(size.width * .48f, size.height * .48f))
        drawCircle(palette.surface, r * .72f, Offset(size.width * .58f, size.height * .48f))
        drawCircle(palette.clay, r * .33f, Offset(size.width * .64f, size.height * .64f))
        drawCircle(palette.ink, r * .25f, center, style = Stroke(1.dp.toPx()))
    }
}

@Composable
private fun LensDemo(iso: Float, onIso: (Float) -> Unit, note: String, onNote: (String) -> Unit) {
    var zoom by rememberSaveable { mutableStateOf("1") }
    var precision by rememberSaveable { mutableStateOf(false) }
    val haptic = rememberNousHaptics()
    SpatialEditorialHeader("LENS / INSTRUMENTO","Precisão.", "Visor sintético · sem acesso à câmera.")
    SpatialSurface(SpatialMaterial.Graphite, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                AbstractScene(Modifier.fillMaxWidth().height((maxWidth * .70f).coerceIn(170.dp, 250.dp)), zoom.toFloat())
            }
            Text("RAW · HDR    /    ESTUDO", style = MaterialTheme.typography.labelSmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SpatialMetadata("ISO", iso.toInt().toString())
                SpatialMetadata("OBTURADOR", "1/125")
                SpatialMetadata("EV", "+0.0")
            }
        }
    }
    NousSegmentedControl(listOf("0.6" to "0,6×","1" to "1×","2" to "2×"), zoom, { zoom = it })
    // Capture is a primary action. Fine adjustments are progressively disclosed,
    // rather than requiring the user to scroll past a large permanent dial.
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        NousButton({ precision = true }, Modifier.weight(1f), style = NousButtonStyle.Secondary) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Sensibilidade ISO", style = MaterialTheme.typography.labelSmall)
                Text(iso.toInt().toString(), style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
            }
            Icon(NousSymbols.Adjust, null)
        }
        FilledIconButton({ haptic(NousHaptic.Confirm); onNote("Captura simulada · ISO " + iso.toInt()) }, Modifier.size(64.dp),
            shape = SpatialGeometry.capsule) { Icon(NousSymbols.Lens,"Capturar amostra",Modifier.size(32.dp)) }
    }
    Text(note, color = NousColors.Secondary)
    if (precision) SpatialActionSheet({ precision = false }, footer = {
        NousButton({ precision = false }, Modifier.fillMaxWidth()) { Text("Concluir ajuste") }
    }) {
        SpatialEditorialHeader("LENS / AJUSTE FINO", "Sensibilidade.")
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SpatialPrecisionDial(iso, onIso, 50f..400f, 10f, "ISO","Menos","Mais", display = { it.toInt().toString() })
        }
    }
}
