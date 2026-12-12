package com.felipeserver.nous.spatial.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.patterns.*
import com.felipeserver.nous.designsystem.spatial.*

/** Recorder-first launcher. Legacy MainActivity remains available for existing instrumentation. */
class ContinuousCatalogueActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecordingCatalogue { dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
}

internal data class CatalogueEntry(val family: String, val component: String, val id: String, val axes: Map<String,String>) {
    val dark: Boolean get() = axes["Theme"] == "Dark"
    val state: String get() = axes["State"].orEmpty()
    val label: String get() = axes.filterKeys { it != "Theme" }.values.joinToString(" · ").ifBlank { "Default" }
}

internal fun parseCatalogue(lines: List<String>): List<CatalogueEntry> = lines.filter { it.isNotBlank() }.map { line ->
    val parts = line.split('\t', limit = 4)
    require(parts.size == 4)
    val axes = parts[3].split(", ").associate { axis ->
        val pair = axis.split("=", limit = 2)
        require(pair.size == 2)
        pair[0] to pair[1]
    }
    CatalogueEntry(parts[0],parts[1],parts[2],axes)
}.also { result ->
    require(result.size == 342 && result.map { it.id }.distinct().size == 342)
    require(result.map { it.component }.distinct().size == 71)
    require(result.map { it.family }.distinct().size == 19)
    require(result.count { it.dark } == 171)
}

@Composable
private fun RecordingCatalogue(updateBars: (Boolean) -> Unit) {
    val context = LocalContext.current
    val entries = remember(context) { context.assets.open("figma-catalogue.tsv").bufferedReader().use { parseCatalogue(it.readLines()) } }
    val scroll = rememberLazyListState()
    val activeIndex = (scroll.firstVisibleItemIndex - 1).coerceIn(entries.indices)
    val dark = entries[activeIndex].dark
    SideEffect { updateBars(dark) }
    OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark) {
        Column(Modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NOUS / CATÁLOGO", color = NousColors.Ink, fontFamily = NousFonts.Interface,
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(entries[activeIndex].family, color = NousColors.Secondary, fontSize = 11.sp)
                }
                Text((activeIndex+1).toString() + " / " + entries.size + " · " + if(dark) "Escuro" else "Claro",
                    color = NousColors.Secondary, fontSize = 11.sp)
            }
            HorizontalDivider(color = NousColors.Border)
            LazyColumn(state = scroll, modifier = Modifier.weight(1f).fillMaxWidth().testTag("recording-catalogue")) {
                item(key = "intro") {
                    Column(Modifier.fillMaxWidth().background(NousLightPalette.canvas).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Biblioteca viva.", fontFamily = NousFonts.Editorial, color = NousLightPalette.ink, fontSize = 32.sp)
                        Text("71 componentes · 342 referências · 19 famílias · dois temas",
                            color = NousLightPalette.ink, fontSize = 13.sp)
                        Text("Grave e role de cima para baixo. Os estados selecionados, desativados e acabamentos já aparecem na sequência. Prévia inline identifica janelas modais; toque apenas se quiser testar o comportamento real.",
                            color = NousLightPalette.secondary, fontSize = 12.sp)
                    }
                }
                itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
                    OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = entry.dark) {
                        val previous = entries.getOrNull(index-1)
                        val familyStart = previous?.family != entry.family || previous?.dark != entry.dark
                        val componentStart = familyStart || previous?.component != entry.component
                        val following=entries.getOrNull(index+1)
                        val componentEnd=following?.component!=entry.component || following?.dark!=entry.dark
                        val visible by remember(scroll,entry.id){derivedStateOf{scroll.layoutInfo.visibleItemsInfo.any{it.key==entry.id}}}
                        Column(Modifier.fillMaxWidth().background(NousColors.Canvas).padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (familyStart) {
                                Spacer(Modifier.height(12.dp))
                                Text(if(entry.dark) "TEMA ESCURO" else "TEMA CLARO", color = NousColors.Olive, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(entry.family, fontFamily = NousFonts.Editorial, color = NousColors.Ink, fontSize = 24.sp)
                                HorizontalDivider(color = NousColors.Border)
                            }
                            if (componentStart) Text(entry.component, fontFamily = NousFonts.Interface, color = NousColors.Ink,
                                fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.label, color = NousColors.Secondary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text(entry.id, color = NousColors.Secondary, fontSize = 11.sp, fontFamily = NousFonts.Technical)
                            }
                            Box(Modifier.fillMaxWidth().testTag("figma-master-" + entry.id)) {
                                CompositionLocalProvider(LocalNousSpecimenState provides entry.state.ifBlank { null }) {
                                    CatalogueSpecimen(entry)
                                }
                            }
                            if(componentEnd && entry.component in MotionComponents) CatalogueMotionPreview(entry.component,visible)
                        }
                    }
                }
                item(key="end") {
                    Column(Modifier.fillMaxWidth().background(NousDarkPalette.canvas).padding(24.dp)) {
                        Text("Fim do catálogo", color = NousDarkPalette.ink, fontFamily = NousFonts.Editorial, fontSize = 24.sp)
                        Text("342 referências percorridas. Obrigado pelo feedback.", color = NousDarkPalette.secondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CatalogueSpecimen(e: CatalogueEntry) {
    val state = e.state
    val enabled = state != "Disabled"
    val options = listOf("first" to "Um", "second" to "Dois", "third" to "Três")
    val selection = e.axes["Selection"]?.lowercase()
    var selected by rememberSaveable(e.id) { mutableStateOf(if (selection == null || selection == "none") "" else selection) }
    var checked by rememberSaveable(e.id) { mutableStateOf(state in listOf("On","Checked","Selected")) }
    var text by rememberSaveable(e.id) { mutableStateOf(when(state) { "Filled","Filtered" -> "NOUS"; "Error" -> "Texto inválido"; else -> "" }) }
    var number by rememberSaveable(e.id) { mutableIntStateOf(when(state) { "Minimum" -> 0; "Maximum" -> 5; else -> 2 }) }
    var value by rememberSaveable(e.id) { mutableFloatStateOf(when(state) { "Minimum" -> 0f; "Maximum" -> 1f; else -> if (e.component == "NousSlider") .62f else .45f }) }
    var range by remember { mutableStateOf(.21f.. .67f) }
    var expanded by rememberSaveable(e.id) { mutableStateOf(state == "Expanded") }
    var popup by remember { mutableStateOf(false) }
    var message by rememberSaveable(e.id) { mutableStateOf("") }
    val act: (String) -> Unit = { message = it }
    val actions = listOf(NousAction("search","Buscar",NousSymbols.Search,enabled),
        NousAction("save","Salvar",NousSymbols.Bookmark,enabled),NousAction("add","Criar",NousSymbols.Add,enabled))
    val destinations = listOf(NousDestination("first","Início",NousSymbols.Home),
        NousDestination("second","Coleção",NousSymbols.Bookmark),NousDestination("third","Busca",NousSymbols.Search))
    val active = selected.ifBlank { "first" }
    val index = options.indexOfFirst { it.first == active }.coerceAtLeast(0)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when (e.component) {
            "NousButton" -> NousButton({ act("Ação executada") }, modifier=Modifier.widthIn(min=144.dp), enabled = enabled,
                style = NousButtonStyle.valueOf(e.axes.getValue("Style"))) { Text("Continuar") }
            "NousIconButton" -> NousIconButton(NousSymbols.Bookmark,"Salvar",{act("Salvo")},enabled=enabled)
            "NousFloatingButton" -> NousFloatingButton(NousSymbols.Add,"Criar",{act("Criado")})
            "NousFloatingActionGroup" -> NousFloatingActionGroup { NousIconButton(NousSymbols.Search,"Buscar",{act("Buscar")}); NousFloatingButton(NousSymbols.Add,"Criar",{act("Criar")}) }
            "NousSettingsRow" -> NousSettingsRow("Preferência",description="Configuração de exemplo",trailing={Text("Valor",color=NousColors.Secondary)})
            "NousRadioGroup" -> NousRadioGroup(options,selected.ifBlank { null },{selected=it})
            "NousActionToolbar" -> NousActionToolbar(actions,act,"Mais",maxVisible=3)
            "NousFloatingTopBar" -> NousFloatingTopBar("Coleção",trailing={NousIconButton(NousSymbols.Search,"Buscar",{act("Buscar")})})
            "NousSplitToolbar" -> NousSplitToolbar(primary={NousFloatingButton(NousSymbols.Add,"Criar",{act("Criar")})},
                secondary={NousIconButton(NousSymbols.Search,"Buscar",{act("Buscar")})})
            "NousSegmentedControl" -> NousSegmentedControl(options,active,{selected=it})
            "NousAdaptiveNavigation" -> NousAdaptiveNavigation(destinations,active,{selected=it},vertical=e.axes["Layout"]=="Vertical")
            "NousCommandPalette" -> NousCommandPalette(text,{text=it},actions,act,"Comandos","Limpar")
            "NousContextualToolbar" -> NousContextualToolbar("2 selecionados","Limpar",{act("Limpo")},actions,act,"Mais")
            "NousChip" -> NousChip("Filtro",checked,{checked=!checked},enabled=enabled)
            "NousSelectField" -> {
                NousSelectField("Escolher",options,selected.ifBlank { null },{selected=it},enabled=enabled)
                if(state=="Open") InlinePanel("Prévia inline de opções") {
                    options.forEach { (id,label) -> NousButton({selected=id},Modifier.fillMaxWidth(),style=NousButtonStyle.Text){Text(label)} }
                }
            }
            "NousStepper" -> NousStepper(number,0..5,{number=it},"Menos","Mais")
            "NousPasswordField" -> {
                var secret by rememberSaveable(e.id){mutableStateOf("exemplo")}
                NousPasswordField(secret,{secret=it},"Senha","Mostrar","Ocultar")
            }
            "NousDialog" -> {
                val title = "Confirmar alteração"
                val detail = "Esta ação atualizará a preferência selecionada."
                InlinePanel(title) {
                    Text(detail)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NousButton({act("Cancelado")},style=NousButtonStyle.Text){Text("Cancelar")}
                        NousButton({act("Confirmado")}){Text("Confirmar")}
                    }
                }
                NousButton({popup=true},Modifier.fillMaxWidth(),style=NousButtonStyle.Secondary){Text("Abrir diálogo")}
                if(popup) NousDialog(title,detail,"Confirmar","Cancelar",
                    {act("Confirmado");popup=false},{act("Cancelado");popup=false})
            }
            "NousSnackbar" -> {
                val data = remember { object : SnackbarData {
                    override val visuals: SnackbarVisuals = object : SnackbarVisuals {
                        override val message = "Alteração salva"
                        override val actionLabel = "Desfazer"
                        override val withDismissAction = false
                        override val duration = SnackbarDuration.Indefinite
                    }
                    override fun performAction() { act("Desfeito") }
                    override fun dismiss() { act("Dispensado") }
                } }
                NousSnackbar(data)
            }
            "NousProgress" -> NousProgress()
            "NousTextField" -> NousTextField(text,{text=it},"Título",Modifier.fillMaxWidth(),enabled=enabled,isError=state=="Error",
                supportingText=if(state=="Error") "Confira o valor" else null)
            "NousSearchBar" -> NousSearchBar(text,{text=it},"Buscar","Limpar")
            "NousSwitch" -> Row(verticalAlignment=Alignment.CenterVertically){NousSwitch(checked,{checked=it},enabled=enabled); Text("Preferência")}
            "NousCheckbox" -> Row(verticalAlignment=Alignment.CenterVertically){NousCheckbox(checked,{checked=it},enabled=enabled); Text("Selecionar")}
            "NousSlider" -> NousSlider(value,{value=it},Modifier.fillMaxWidth(),enabled=enabled)
            "NousRangeSlider" -> NousRangeSlider(range,{range=it},Modifier.fillMaxWidth(),enabled=enabled)
            "NousSearchField" -> NousSearchField(text,{text=it},"Buscar","Limpar",if(state=="Empty") emptyList() else options,{selected=it},
                loading=state=="Loading",emptyLabel="Sem resultados")
            "NousListItem" -> NousListItem("Documento",subtitle="Detalhe do item",leading={Icon(NousSymbols.Bookmark,null)},onClick={act("Aberto")},enabled=enabled)
            "NousMediaCard" -> NousMediaCard("Imagem",description="Conteúdo editorial",media={Box(Modifier.fillMaxWidth().height(90.dp).background(NousColors.OliveSoft,NousShapes.card))})
            "NousTooltip" -> {
                InlinePanel("Prévia inline do tooltip"){Text("Salvar item",color=NousColors.Secondary)}
                NousTooltip("Salvar item"){NousIconButton(NousSymbols.Bookmark,"Salvar",{act("Salvo")})}
            }
            "NousPermissionRationale" -> {
                InlinePanel("Permissão") { Text("Permitir acesso para continuar."); NousButton({popup=true}){Text("Continuar")} }
                if(popup) NousPermissionRationale("Permissão","Permitir acesso para continuar.","Continuar","Cancelar",{popup=false},{popup=false})
            }
            "NousCollapsingHeader" -> NousCollapsingHeader("Coleção","Conteúdo editorial",if(state=="Collapsed")1f else 0f)
            "NousActionButton" -> NousActionButton("Continuar",{act("Ação")},Modifier.widthIn(min=184.dp),variant=NousActionVariant.valueOf(e.axes.getValue("Style")),enabled=enabled,loading=state=="Loading")
            "NousNavigationBar" -> NousNavigationBar(destinations,active,{selected=it},Modifier.fillMaxWidth())
            "NousToolbar" -> NousToolbar(listOf(NousToolbarAction("Buscar",NousSymbols.Search),NousToolbarAction("Salvar",NousSymbols.Bookmark)),{act(it.toString())})
            "NousTabBar" -> NousTabBar(options.map{it.second},index,{selected=options[it].first})
            "NousStatusBadge" -> NousStatusBadge(e.axes.getValue("Status"),NousStatus.valueOf(e.axes.getValue("Status")))
            "NousBanner" -> NousBanner("Status","Mensagem de exemplo",NousStatus.valueOf(e.axes.getValue("Status")))
            "NousErrorState" -> NousErrorState(NousSymbols.Close,"Não foi possível carregar","Tente novamente.","Repetir",{act("Tentativa")})
            "NousSkeleton" -> NousSkeleton(Modifier.fillMaxWidth().height(28.dp))
            "NousExpandableCard" -> NousExpandableCard("Detalhes",expanded,{expanded=it}){Text("Conteúdo expandido")}
            "NousBottomActionBar" -> NousBottomActionBar{NousButton({act("Continuar")}){Text("Continuar")}}
            "NousCard" -> NousCard{Text("Cartão",style=MaterialTheme.typography.titleLarge);Text("Descrição editorial")}
            "NousOptionSurface" -> NousOptionSurface(checked,{checked=!checked},enabled=enabled){Text("Opção")}
            "NousDropdownMenu" -> {
                InlinePanel("Prévia inline de menu"){options.forEach { (_,label)->Text(label,Modifier.padding(8.dp)) }}
                Box { NousIconButton(NousSymbols.More,"Abrir menu",{popup=true}); NousDropdownMenu(popup,{popup=false}) {
                    options.forEach { (id,label)->DropdownMenuItem(text={Text(label)},onClick={act(id);popup=false}) }
                } }
            }
            "NousSheet" -> {
                InlinePanel("Prévia inline do painel"){Text("Conteúdo da sheet");NousButton({popup=true}){Text("Abrir sheet")}}
                if(popup) NousSheet({popup=false}){Text("Conteúdo da sheet",Modifier.padding(16.dp));NousButton({popup=false}){Text("Fechar")}}
            }
            "SpatialPrecisionDial" -> SpatialPrecisionDial(value,{value=it},0f..1f,.05f,"ISO","Menos","Mais",display={(it*400).toInt().toString()})
            "SpatialComposer" -> SpatialComposer(text,{text=it},"Pesquisar ou perguntar","Enviar",{act(text)},actions=actions,onAction=act,moreLabel="Mais")
            "SpatialCompactComposer" -> SpatialCompactComposer(text,{text=it},"Pesquisar","Enviar",{act(text)},actions=actions.take(2),onAction=act,moreLabel="Mais")
            "SpatialPrecisionSlider" -> SpatialPrecisionSlider(value,{value=it},"ISO",enabled=enabled,range=0f..1f,display={(it*400).toInt().toString()})
            "SpatialSurface" -> ContinuousMaterialSpecimen(e.axes.getValue("Material"),e.axes.getValue("Finish"))
            "SpatialEditorialHeader" -> SpatialEditorialHeader("COLEÇÃO / 01","A arte de ler.","Uma pausa no ruído.")
            "SpatialMetadata" -> SpatialMetadata("CAPTURA","ISO 100")
            "SpatialSplitBar" -> OpticalStage { SpatialSplitBar(actions,act,"Mais",leading=NousAction("home","Início",NousSymbols.Home),contextLabel="NOUS") }
            "SpatialDock" -> OpticalStage(height=if(e.axes["Layout"]=="Vertical")250 else 110) {
                SpatialDock(destinations,active,{selected=it},"Mais",compact=e.axes["Layout"]=="Compact",vertical=e.axes["Layout"]=="Vertical")
            }
            "SpatialMorphMenu" -> SpatialMorphMenu(expanded,{expanded=it},"Criar","Fechar",actions,act)
            "SpatialContextCapsule" -> OpticalStage { SpatialContextCapsule("Selecionado","Limpar",{act("Limpo")},actions.take(2),act,"Mais") }
            "SpatialScaffold" -> Box(Modifier.fillMaxWidth().height(300.dp)){
                SpatialScaffold(top={SpatialSplitBar(actions.take(1),act,"Mais",contextLabel="NOUS")},bottom={SpatialDock(destinations,active,{selected=it},"Mais")},content={p->Box(Modifier.fillMaxSize().padding(p),contentAlignment=Alignment.Center){Text("Conteúdo")}})
            }
            "SpatialDetentSheet" -> {
                val startsExpanded = e.axes["Detent"] == "Expanded"
                val labels = listOf("Primeira opção", "Segunda opção", "Terceira opção",
                    "Quarta opção", "Quinta opção", "Sexta opção", "Sétima opção", "Oitava opção")
                val heading: @Composable ColumnScope.() -> Unit = {
                    Text("Explorar opções",style=MaterialTheme.typography.headlineMedium)
                    Text("Escolha o que deseja fazer.",color=NousColors.Secondary)
                }
                InlinePanel("Prévia inline · "+e.axes.getValue("Detent")){
                    heading()
                    labels.take(if(startsExpanded) 2 else 1).forEach { label ->
                        NousListItem(label,subtitle="Detalhe",leading={Icon(NousSymbols.Bookmark,null)},
                            onClick={act(label)})
                    }
                }
                NousButton({popup=true},Modifier.fillMaxWidth(),style=NousButtonStyle.Secondary){Text("Abrir painel")}
                if(popup) SpatialDetentSheet({popup=false},initiallyExpanded=startsExpanded) {
                    heading()
                    // Long content intentionally exercises both native anchors.
                    labels.forEach { label ->
                        NousListItem(label,modifier=Modifier.heightIn(min=68.dp),subtitle="Detalhe",
                            leading={Icon(NousSymbols.Bookmark,null)},onClick={act(label);popup=false})
                    }
                }
            }
            "SpatialActionSheet" -> {
                val choices = listOf("default" to "Padrão", "alternate" to "Alternativo")
                val choice = selected.ifBlank { "default" }
                val confirm = { act("Confirmado: " + choices.first { it.first == choice }.second); popup=false }
                val body: @Composable ColumnScope.() -> Unit = {
                    Text("Escolha uma ação",style=MaterialTheme.typography.headlineMedium)
                    Text("Escolha o que deseja fazer.",color=NousColors.Secondary)
                    NousSegmentedControl(choices,choice,{selected=it},Modifier.fillMaxWidth())
                }
                InlinePanel("Prévia inline · ação"){
                    body()
                    NousButton(confirm,Modifier.fillMaxWidth()){Text("Confirmar")}
                }
                NousButton({popup=true},Modifier.fillMaxWidth(),style=NousButtonStyle.Secondary){Text("Abrir painel")}
                if(popup) SpatialActionSheet({popup=false},footer={NousButton(confirm,Modifier.fillMaxWidth()){Text("Confirmar")}},content=body)
            }
            "SpatialEditorialGrid" -> SpatialEditorialGrid(
                modifier=if(e.axes["Layout"]=="Stacked")Modifier.widthIn(max=300.dp) else Modifier,
                feature={NousCard{Text("Destaque");Text("01")}},secondary={NousCard{Text("Secundário");Text("02")}})
            "SpatialTactileSwitch" -> SpatialTactileSwitch("Controle tátil","Preferência",checked,{checked=it},enabled=enabled)
            "NousGlassHost" -> CompositionLocalProvider(LocalReduceTransparency provides (e.axes["Quality"]=="Opaque")){
                OpticalStage{NousGlassSurface(Modifier.fillMaxWidth(),NousMaterial.Regular){Text("Host óptico",Modifier.padding(16.dp),color=NousColors.Ink)}}
            }
            "NousGlassSurface" -> OpticalStage{NousGlassSurface(Modifier.fillMaxWidth(),NousMaterial.valueOf(e.axes.getValue("Material"))){Text(e.axes.getValue("Material"),Modifier.padding(16.dp),color=NousColors.Ink)}}
            "NousOpticalSurface" -> OpticalStage{NousOpticalSurface(NousOpticalProfile.valueOf(e.axes.getValue("Profile")),Modifier.fillMaxWidth(),NousOpticalQuality.Full,estimatedBackdrop=NousColors.Canvas){Text(e.axes.getValue("Profile"),Modifier.padding(16.dp))}}
            "NousScreenHeader" -> NousScreenHeader("Biblioteca","Itens salvos")
            "NousSettingsGroup" -> NousSettingsGroup("Aparência"){NousSettingsSwitch("Preferência",null,checked,{checked=it})}
            "NousSettingsSwitch" -> NousSettingsSwitch("Preferência","Descrição",checked,{checked=it},enabled=enabled)
            "NousEmptyState" -> NousEmptyState(NousSymbols.Bookmark,"Nada salvo","Adicione um item.",actionLabel="Adicionar",onAction={act("Adicionar")})
            "NousScaffold" -> Box(Modifier.fillMaxWidth().height(220.dp)){NousScaffold(content={Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Conteúdo")}},floatingControls={NousFloatingButton(NousSymbols.Add,"Adicionar",{act("Adicionar")},Modifier.align(Alignment.BottomEnd).padding(8.dp))})}
            "NousAdaptiveScaffold" -> Box(Modifier.fillMaxWidth().height(260.dp)){NousAdaptiveScaffold(top={NousFloatingTopBar("Biblioteca")},bottom={NousNavigationBar(destinations,active,{selected=it},compact=e.axes["Layout"]=="Compact")},content={p->Box(Modifier.fillMaxSize().padding(p),contentAlignment=Alignment.Center){Text("Conteúdo")}})}
            else -> error("Unmapped component: "+e.component)
        }
        val note = when {
            state=="Pressed" || state=="Focused" -> "Estado visual de referência; não injeta toques nem abre o teclado."
            e.component=="NousPasswordField" && state!="Hidden" -> "Estado visual inicial do catálogo."
            e.component=="NousSettingsRow" && state=="Disabled" -> "Prévia visual desativada."
            
            e.component=="SpatialEditorialGrid" && e.axes["Layout"]=="SideBySide" -> "Layout responsivo: empilha em telas estreitas."
            e.component=="SpatialDetentSheet" || e.component=="SpatialActionSheet" || e.component=="NousSheet" || e.component=="NousDialog" || e.component=="NousPermissionRationale" || e.component=="NousDropdownMenu" || e.component=="NousTooltip" -> "Prévia inline; janela real pode ser aberta separadamente."
            else -> ""
        }
        if(note.isNotEmpty()) Text(note,color=NousColors.Secondary,fontSize=11.sp)
        if(message.isNotEmpty()) Text(message,color=NousColors.Secondary,fontSize=11.sp)
    }
}

@Composable
private fun InlinePanel(title:String, content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxWidth().background(NousColors.Surface,NousShapes.panel)
        .border(1.dp,NousColors.Border,NousShapes.panel).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text(title,style=MaterialTheme.typography.titleMedium,color=NousColors.Ink)
        content()
    }
}

@Composable
private fun OpticalStage(height:Int=116, content:@Composable BoxScope.()->Unit){
    val colors=listOf(NousColors.Ink,NousColors.Clay,NousColors.OliveSoft,NousColors.Surface)
    NousGlassHost(Modifier.fillMaxWidth().height(height.dp),background={
        Row(Modifier.fillMaxSize()){colors.forEach{c->Box(Modifier.weight(1f).fillMaxHeight().background(c))}}
    },content={Box(Modifier.align(Alignment.Center).padding(8.dp),content=content)})
}


private val MotionComponents=setOf("NousButton","NousIconButton","NousActionButton","NousSwitch",
    "NousCheckbox","NousSlider","SpatialPrecisionSlider","SpatialTactileSwitch","SpatialDock","SpatialMorphMenu","NousExpandableCard","NousTabBar")

/** Motion runs only while the row is visible, then stops. No programmatic scrolling,
 * simulated user events, or automatic modal popups. */
@Composable
private fun CatalogueMotionPreview(component:String, visible:Boolean) {
    val reduced=LocalReduceMotion.current
    var phase by remember(component){mutableIntStateOf(0)}
    LaunchedEffect(visible,reduced,component){
        phase=0
        if(visible && !reduced)repeat(3){
            delay(650);phase=1
            delay(950);phase=2
            delay(850);phase=0
        }
    }
    val fraction by animateFloatAsState(if(phase==1).82f else if(phase==2).22f else .45f,
        animationSpec=tween(if(reduced)0 else 420),label="Catalogue instrument motion")
    val expanded=phase==1
    val selected=when(phase){1->"second";2->"third";else->"first"}
    val preview=when(phase){1->"Pressed";2->"Focused";else->"Default"}
    val options=listOf("first" to "Um","second" to "Dois","third" to "Três")
    val destinations=listOf(NousDestination("first","Início",NousSymbols.Home),
        NousDestination("second","Coleção",NousSymbols.Bookmark),NousDestination("third","Busca",NousSymbols.Search))
    val actions=listOf(NousAction("search","Buscar",NousSymbols.Search),NousAction("save","Salvar",NousSymbols.Bookmark))
    Column(Modifier.fillMaxWidth().background(NousColors.Surface,NousShapes.card)
        .border(1.dp,NousColors.Border,NousShapes.card).padding(12.dp),
        verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text("MOVIMENTO · demonstração automática",color=NousColors.Secondary,fontSize=11.sp)
        when(component){
            "NousButton" -> CompositionLocalProvider(LocalNousSpecimenState provides preview){
                NousButton({},Modifier.widthIn(min=144.dp)){Text("Continuar")}
            }
            "NousIconButton" -> CompositionLocalProvider(LocalNousSpecimenState provides preview){
                NousIconButton(NousSymbols.Bookmark,"Salvar",{})
            }
            "NousActionButton" -> NousActionButton("Continuar",{},Modifier.widthIn(min=184.dp),loading=expanded)
            "NousSwitch" -> NousSwitch(expanded,{})
            "NousCheckbox" -> NousCheckbox(expanded,{})
            "NousSlider" -> NousSlider(fraction,{},Modifier.fillMaxWidth())
            "SpatialPrecisionSlider" -> SpatialPrecisionSlider(fraction,{},"ISO",display={(it*400).toInt().toString()})
            "SpatialTactileSwitch" -> SpatialTactileSwitch("Controle tátil","Movimento",expanded,{})
            "SpatialDock" -> OpticalStage { SpatialDock(destinations,selected,{},"Mais") }
            "SpatialMorphMenu" -> SpatialMorphMenu(expanded,{},"Criar","Fechar",actions,{})
            "NousExpandableCard" -> NousExpandableCard("Detalhes",expanded,{}){Text("Conteúdo expandido")}
            "NousTabBar" -> NousTabBar(options.map{it.second},phase,{})
        }
    }
}
