import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.patterns.*

@Composable
private fun Example(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().background(NousColors.Muted,NousShapes.card).padding(16.dp),
            contentAlignment=Alignment.Center) { content() }
        Text(label,color=NousColors.Secondary,style=MaterialTheme.typography.labelMedium,textAlign=TextAlign.Center)
    }
}
@Composable
internal fun StandardSpecimen(component: String) {
    var selected by remember { mutableStateOf("first") }
    var checked by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(true) }
    var number by remember { mutableStateOf(2) }
    var message by remember { mutableStateOf("") }
    val action: (String)->Unit = { message=it }
    val options=listOf("first" to "Um","second" to "Dois","third" to "Três")
    val destinations=listOf(NousDestination("first","Início",NousSymbols.Home),
        NousDestination("second","Coleção",NousSymbols.Bookmark),NousDestination("third","Busca",NousSymbols.Search))
    Column(Modifier.widthIn(max=460.dp).fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        when(component) {
            "NousFloatingActionGroup" -> Example("Grupo de ações flutuantes") {
                NousFloatingActionGroup {
                    NousIconButton(NousSymbols.Search,"Buscar",{action("Buscar")})
                    NousFloatingButton(NousSymbols.Add,"Adicionar",{action("Adicionar")})
                }
            }
            "NousSettingsRow" -> {
                Example("Preferência com detalhe") {
                    NousSettingsRow("Aparência",description="Tema da interface",trailing={Text("Sistema",color=NousColors.Secondary)})
                }
                Example("Referência desabilitada") {
                    CompositionLocalProvider(LocalNousSpecimenState provides "Disabled") {
                        NousSettingsRow("Sincronização",description="Indisponível",trailing={Text("Desativada",color=NousColors.Secondary)})
                    }
                }
            }
            "NousRadioGroup" -> Example("Seleção exclusiva") { NousRadioGroup(options,selected,{selected=it}) }
            "NousStatusBadge" -> Example("Estados semânticos") {
                Column(verticalArrangement=Arrangement.spacedBy(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NousStatusBadge("Sucesso",NousStatus.Success); NousStatusBadge("Atenção",NousStatus.Warning)
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NousStatusBadge("Erro",NousStatus.Error); NousStatusBadge("Informação",NousStatus.Info)
                    }
                }
            }
            "NousBanner" -> {
                Example("Informação") { NousBanner("Atualização disponível","Confira os novos recursos.",NousStatus.Info) }
                Example("Atenção") { NousBanner("Sincronização pendente","Verifique sua conexão.",NousStatus.Warning) }
            }
            "NousErrorState" -> Example("Recuperação de erro") {
                NousErrorState(NousSymbols.Close,"Não foi possível carregar","Tente novamente.","Repetir",{action("Nova tentativa")})
            }
            "NousSkeleton" -> Example("Estrutura de carregamento") {
                Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    NousSkeleton(Modifier.fillMaxWidth().height(80.dp))
                    NousSkeleton(Modifier.fillMaxWidth(.72f).height(18.dp))
                    NousSkeleton(Modifier.fillMaxWidth(.48f).height(14.dp))
                }
            }
            "NousExpandableCard" -> Example(if(expanded)"Expandido" else "Recolhido") {
                NousExpandableCard("Detalhes",expanded,{expanded=it}) { Text("Conteúdo adicional",color=NousColors.Ink) }
            }
            "NousBottomActionBar" -> Example("Ações ancoradas") {
                NousBottomActionBar {
                    NousButton({action("Continuar")}){Text("Continuar")}
                    NousIconButton(NousSymbols.Close,"Cancelar",{action("Cancelar")})
                }
            }
            "NousCard" -> Example("Superfície de conteúdo") {
                NousCard {
                    Text("Coleção",style=MaterialTheme.typography.titleLarge)
                    Text("Uma superfície sólida para conteúdo editorial.",color=NousColors.Secondary)
                }
            }
            "NousOptionSurface", "NousChip" -> Example("Seleção disponível e desabilitada") {
                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    if(component=="NousChip") {
                        NousChip("Filtro",checked,{checked=!checked})
                        NousChip("Indisponível",false,{},enabled=false)
                    } else {
                        NousOptionSurface(checked,{checked=!checked}) { Text("Selecionar") }
                        NousOptionSurface(false,{},enabled=false) { Text("Indisponível") }
                    }
                }
            }
            "NousSnackbar" -> Example("Mensagem com ação") {
                if(expanded) {
                    val data=remember {
                        object : SnackbarData {
                            override val visuals: SnackbarVisuals = object : SnackbarVisuals {
                                override val message="Alteração salva"
                                override val actionLabel="Desfazer"
                                override val withDismissAction=false
                                override val duration=SnackbarDuration.Indefinite
                            }
                            override fun performAction(){ action("Desfeito"); expanded=false }
                            override fun dismiss(){ expanded=false }
                        }
                    }
                    NousSnackbar(data)
                } else NousButton({expanded=true}){Text("Mostrar mensagem")}
            }
            "NousProgress" -> Example("Progresso indeterminado") { NousProgress(Modifier.size(44.dp)) }
            "NousScreenHeader" -> Example("Cabeçalho editorial") {
                NousScreenHeader("Biblioteca","Itens salvos",actions={NousIconButton(NousSymbols.Search,"Buscar",{action("Buscar")})})
            }
            "NousSettingsGroup" -> Example("Grupo de preferências") {
                NousSettingsGroup("Aparência") {
                    NousSettingsSwitch("Tema escuro","Preferência visual",checked,{checked=it})
                    NousSettingsRow("Densidade",trailing={Text("Padrão")})
                }
            }
            "NousSettingsSwitch" -> Example("Preferência binária") {
                Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    NousSettingsSwitch("Notificações","Receber avisos",checked,{checked=it})
                    NousSettingsSwitch("Indisponível",null,true,{},enabled=false)
                }
            }
            "NousEmptyState" -> Example("Biblioteca vazia") {
                NousEmptyState(NousSymbols.Bookmark,"Nada salvo","Adicione um item à sua coleção.",actionLabel="Adicionar",onAction={action("Adicionar")})
            }
            "NousScaffold" -> Example("Estrutura de tela e controle flutuante") {
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    NousScaffold(content={Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Conteúdo")}},
                        floatingControls={NousFloatingButton(NousSymbols.Add,"Adicionar",{action("Adicionar")},Modifier.align(Alignment.BottomEnd).padding(8.dp))})
                }
            }
            "NousNavigationBar" -> Example("Destinos principais") {
                NousNavigationBar(destinations,selected,{selected=it},Modifier.fillMaxWidth())
            }
            "NousToolbar" -> Example("Barra contextual") {
                NousToolbar(listOf(NousToolbarAction("Buscar",NousSymbols.Search),NousToolbarAction("Salvar",NousSymbols.Bookmark),
                    NousToolbarAction("Fechar",NousSymbols.Close,false)),{action(listOf("Buscar","Salvar","Fechar")[it])})
            }
            "NousTabBar" -> Example("Alternância de abas") {
                NousTabBar(options.map{it.second},options.indexOfFirst{it.first==selected}.coerceAtLeast(0),{selected=options[it].first})
            }
            "NousListItem" -> {
                Example("Item interativo") { NousListItem("Documento",subtitle="Detalhe do item",leading={Icon(NousSymbols.Bookmark,null)},onClick={action("Aberto")}) }
                Example("Desabilitado") { NousListItem("Indisponível",subtitle="Sem acesso",onClick={},enabled=false) }
            }
            "NousMediaCard" -> Example("Conteúdo editorial com mídia") {
                NousMediaCard("Coleção",description="Composição editorial",media={
                    Box(Modifier.fillMaxWidth().height(106.dp).background(Brush.linearGradient(listOf(NousColors.OliveSoft,NousColors.Clay)),NousShapes.card))
                },actions={NousButton({action("Aberto")},style=NousButtonStyle.Text){Text("Abrir")}})
            }
            "NousCollapsingHeader" -> {
                Example("Expandido") { NousCollapsingHeader("Coleção","Conteúdo editorial",0f) }
                Example("Recolhido") { NousCollapsingHeader("Coleção","Conteúdo editorial",1f) }
            }
            "NousActionButton" -> Example("Variantes e execução") {
                Column(verticalArrangement=Arrangement.spacedBy(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    NousActionVariant.entries.forEach { variant -> NousActionButton(variant.name,{action(variant.name)},variant=variant) }
                    NousActionButton("Carregando",{},loading=true)
                }
            }
            "NousStepper" -> Example("Ajuste discreto · 0–5") { NousStepper(number,0..5,{number=it},"−","+") }
            else -> error("Missing web specimen: "+component)
        }
        if(message.isNotEmpty()) Text(message,color=NousColors.Secondary,style=MaterialTheme.typography.bodySmall)
    }
}
