import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.spatial.*
import kotlinx.browser.document

private fun Modifier.materialReviewBounds(role: String) = onGloballyPositioned { coordinates ->
    val bounds = coordinates.boundsInRoot()
    document.documentElement?.setAttribute("data-nous-material-$role",
        "${bounds.left},${bounds.top},${bounds.width},${bounds.height}")
}

@Composable
private fun SpatialExample(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().background(NousColors.Muted,NousShapes.card).padding(12.dp),
            contentAlignment=Alignment.Center) { content() }
        Text(label,color=NousColors.Secondary,style=MaterialTheme.typography.labelMedium,textAlign=TextAlign.Center)
    }
}
@Composable
internal fun SpatialSpecimen(component: String, optical: Boolean=false, setOptical: (Boolean)->Unit={}) {
    var value by remember { mutableStateOf(.55f) }
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("home") }
    var message by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var full by remember { mutableStateOf(false) }
    val destinations=listOf(NousDestination("home","Início",NousSymbols.Home),
        NousDestination("library","Coleção",NousSymbols.Bookmark),NousDestination("search","Busca",NousSymbols.Search))
    val actions=listOf(NousAction("search","Buscar",NousSymbols.Search),NousAction("save","Salvar",NousSymbols.Bookmark),
        NousAction("add","Adicionar",NousSymbols.Add))
    val onAction: (String)->Unit = {id->message=actions.firstOrNull{it.id==id}?.label?:id}
    val submit: ()->Unit={message=input;input=""}
    val percentage: (Float)->String={ (it*100).toInt().toString()+"%" }
    Column(Modifier.widthIn(max=560.dp).fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        when(component) {
            "SpatialPrecisionDial" -> SpatialExample("Ajuste rotativo com passos") {
                SpatialPrecisionDial(value,{value=it},0f..1f,.05f,"Intensidade","−","+",display=percentage)
            }
            "SpatialPrecisionSlider" -> SpatialExample("Instrumento graduado") {
                SpatialPrecisionSlider(value,{value=it},"Intensidade",Modifier.fillMaxWidth(),steps=19,display=percentage)
            }
            "SpatialComposer" -> SpatialExample("Composição editorial") {
                SpatialComposer(input,{input=it},"Escreva uma nota","Enviar",submit,actions=actions,onAction=onAction,moreLabel="Mais")
            }
            "SpatialCompactComposer" -> SpatialExample("Composição compacta") {
                SpatialCompactComposer(input,{input=it},"Escreva uma nota","Enviar",submit,actions=actions,onAction=onAction,moreLabel="Mais")
            }
            "SpatialSurface" -> {
                val initial = LocalWebProceduralEnabled.current
                var procedural by remember(initial) { mutableStateOf(initial) }
                val finishes = listOf(
                    SpatialMaterial.Paper to "Smooth", SpatialMaterial.Paper to "FineGrain",
                    SpatialMaterial.Paper to "Fiber", SpatialMaterial.Paper to "Laid",
                    SpatialMaterial.Paper to "Pressed", SpatialMaterial.Porcelain to "Matte",
                    SpatialMaterial.Porcelain to "Satin", SpatialMaterial.Porcelain to "Glazed",
                    SpatialMaterial.Graphite to "Default", SpatialMaterial.Mineral to "Default")
                CompositionLocalProvider(LocalWebProceduralEnabled provides procedural) {
                    finishes.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            pair.forEach { (material,finish) ->
                                CompositionLocalProvider(LocalWebMaterialFinish provides finish) {
                                    SpatialSurface(material, SpatialLayer.Content, Modifier.weight(1f).height(78.dp)) {
                                        Box(Modifier.fillMaxSize().padding(8.dp),contentAlignment=Alignment.Center) {
                                            Text(material.name+if(finish=="Default")"" else " · "+finish,
                                                textAlign=TextAlign.Center,style=MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("Texturas procedurais")
                    NousSwitch(procedural,{procedural=it})
                }
                NousGlassHost(
                    Modifier.fillMaxWidth().heightIn(min = 136.dp).materialReviewBounds("stage"),
                    background = {
                        Column(Modifier.fillMaxSize().background(NousColors.Canvas)
                            .clearAndSetSemantics { }.padding(8.dp)) {
                            Text("Uma página aberta muda a relação com o tempo. O olhar encontra espaço para seguir uma ideia e retornar a uma frase.",
                                color = NousColors.Ink, style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                    content = {
                        Row(Modifier.fillMaxWidth().align(Alignment.Center).padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for ((material, label) in listOf(SpatialMaterial.Frost to "Vidro difuso",
                                SpatialMaterial.Optical to "Vidro óptico")) {
                                SpatialReferenceOpticalSurface(material, NousOpticalQuality.Full,
                                    Modifier.weight(1f).heightIn(min = 52.dp),
                                    onModeResolved = { mode -> document.documentElement?.setAttribute(
                                        "data-nous-material-${material.name.lowercase()}", mode.name)
                                    }) {
                                    Text(label, Modifier.align(Alignment.Center).padding(8.dp),
                                        color = NousColors.Ink, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val label = "Óptica experimental"
                    Text(label, Modifier.clearAndSetSemantics { })
                    NousSwitch(optical, setOptical, Modifier.materialReviewBounds("toggle")
                        .semantics { contentDescription = label })
                }
            }
            "SpatialEditorialHeader" -> SpatialExample("Hierarquia editorial") {
                SpatialEditorialHeader("01 / COLEÇÃO","Uma nova perspectiva","Conteúdo em primeiro plano",Modifier.fillMaxWidth())
            }
            "SpatialMetadata" -> SpatialExample("Leitura técnica") {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
                    SpatialMetadata("Exposição","1/125 s"); SpatialMetadata("ISO","200")
                }
            }
            "SpatialSplitBar" -> SpatialExample("Grupos separados") {
                SpatialSplitBar(actions,onAction,"Mais",Modifier.fillMaxWidth(),
                    leading=NousAction("home","Início",NousSymbols.Home),contextLabel="Coleção")
            }
            "SpatialDock" -> {
                SpatialExample("Dock adaptativo") { SpatialDock(destinations,selected,{selected=it},"Mais",Modifier.fillMaxWidth()) }
                SpatialExample("Compacto") { SpatialDock(destinations,selected,{selected=it},"Mais",Modifier.fillMaxWidth(),compact=true) }
            }
            "SpatialMorphMenu" -> SpatialExample("Expansão e recolhimento") {
                SpatialMorphMenu(expanded,{expanded=it},"Ações","Fechar",actions,{id->onAction(id);expanded=false},Modifier.fillMaxWidth())
            }
            "SpatialContextCapsule" -> SpatialExample("Seleção contextual") {
                SpatialContextCapsule(if(checked)"2 selecionados" else "0 selecionados","Limpar",{checked=false},actions,onAction,"Mais",Modifier.fillMaxWidth())
            }
            "SpatialScaffold" -> SpatialExample("Camadas e overlays medidos") {
                Box(Modifier.fillMaxWidth().height(280.dp)) {
                    SpatialScaffold(top={NousFloatingTopBar("Coleção")},bottom={
                        SpatialDock(destinations,selected,{selected=it},"Mais",Modifier.fillMaxWidth())
                    },content={padding->Box(Modifier.fillMaxSize().padding(padding),contentAlignment=Alignment.Center){
                        SpatialMetadata("Destino",destinations.first{it.id==selected}.label)
                    }})
                }
            }
            "SpatialDetentSheet" -> SpatialExample("Painel exploratório") {
                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) { Text("Abrir expandido"); NousSwitch(full,{full=it}) }
                    NousButton({expanded=true}){Text("Abrir painel")}
                }
                if(expanded) SpatialDetentSheet({expanded=false},initiallyExpanded=full) {
                    Text("Coleção",style=MaterialTheme.typography.headlineMedium)
                    repeat(6){i->NousListItem("Item "+(i+1),subtitle="Conteúdo exploratório")}
                    NousButton({expanded=false}){Text("Fechar")}
                }
            }
            "SpatialActionSheet" -> SpatialExample("Painel com confirmação") {
                NousButton({expanded=true}){Text("Abrir painel")}
                if(expanded) SpatialActionSheet({expanded=false},footer={
                    NousButton({expanded=false;message="Confirmado"},Modifier.fillMaxWidth()){Text("Confirmar")}
                }) {
                    Text("Organizar coleção",style=MaterialTheme.typography.headlineMedium)
                    NousRadioGroup(listOf("home" to "Recentes","library" to "Favoritos"),selected,{selected=it})
                }
            }
            "SpatialEditorialGrid" -> SpatialExample("Módulos editoriais adaptativos") {
                SpatialEditorialGrid(feature={
                    SpatialSurface(SpatialMaterial.Paper,SpatialLayer.Content,Modifier.fillMaxWidth().height(140.dp)){
                        Box(Modifier.padding(12.dp)){SpatialEditorialHeader("01","Destaque")}
                    }
                },secondary={
                    SpatialSurface(SpatialMaterial.Porcelain,SpatialLayer.Content,Modifier.fillMaxWidth().height(64.dp)){
                        Box(Modifier.padding(12.dp)){SpatialMetadata("Itens","12")}
                    }
                    SpatialSurface(SpatialMaterial.Paper,SpatialLayer.Content,Modifier.fillMaxWidth().height(64.dp)){
                        Box(Modifier.padding(12.dp)){SpatialMetadata("Estado","Ativo")}
                    }
                })
            }
            "SpatialTactileSwitch" -> SpatialExample("Alternância tátil") {
                Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    SpatialTactileSwitch("Notificações","Preferência",checked,{checked=it},Modifier.fillMaxWidth())
                    SpatialTactileSwitch("Indisponível",null,false,{},Modifier.fillMaxWidth(),enabled=false)
                }
            }
            "NousOpticalSurface" -> {
                NousGlassHost(Modifier.fillMaxWidth().height(250.dp),
                    background={Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(NousColors.OliveSoft,NousColors.Clay,NousColors.Surface))))},
                    content={
                        Column(Modifier.align(Alignment.Center),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            listOf(NousOpticalProfile.Frost,NousOpticalProfile.Clear,NousOpticalProfile.Dense).forEach { profile ->
                                NousOpticalSurface(profile,Modifier.size(156.dp,52.dp),quality=NousOpticalQuality.Balanced,estimatedBackdrop=NousColors.Canvas) {
                                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(profile.name)}
                                }
                            }
                        }
                    })
                Row(verticalAlignment=Alignment.CenterVertically) { Text("Óptica experimental"); NousSwitch(optical,setOptical) }
                Text("Haze com fallback canônico de contraste.",color=NousColors.Secondary,style=MaterialTheme.typography.bodySmall)
            }
            else -> error("Missing spatial specimen: "+component)
        }
        if(message.isNotEmpty())Text(message,color=NousColors.Secondary,style=MaterialTheme.typography.bodySmall)
    }
}
