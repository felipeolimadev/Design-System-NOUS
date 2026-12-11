import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.patterns.*

@Composable
private fun Panel(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().background(NousColors.Muted,NousShapes.card).padding(16.dp),
            contentAlignment=Alignment.Center) { content() }
        Text(label,color=NousColors.Secondary,style=MaterialTheme.typography.labelMedium,textAlign=TextAlign.Center)
    }
}

@Composable
internal fun AdvancedSpecimen(component: String) {
    var query by remember { mutableStateOf("") }
    var exampleText by remember { mutableStateOf("Exemplo") }
    var selected by remember { mutableStateOf("home") }
    var message by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    var interval by remember { mutableStateOf(0.25f..0.75f) }
    val options=listOf("home" to "Início", "library" to "Coleção", "search" to "Busca")
    val destinations=listOf(NousDestination("home","Início",NousSymbols.Home),
        NousDestination("library","Coleção",NousSymbols.Bookmark),NousDestination("search","Busca",NousSymbols.Search))
    val actions=listOf(NousAction("search","Buscar",NousSymbols.Search),
        NousAction("save","Salvar",NousSymbols.Bookmark),NousAction("add","Adicionar",NousSymbols.Add),
        NousAction("close","Fechar",NousSymbols.Close,false))
    val onAction: (String)->Unit={id->message=actions.firstOrNull{it.id==id}?.label?:id}
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp),
        horizontalAlignment=Alignment.CenterHorizontally) {
        when(component) {
            "NousActionToolbar" -> Panel("Ações e menu de overflow") {
                NousActionToolbar(actions,onAction,"Mais opções",Modifier.widthIn(max=260.dp),maxVisible=2)
            }
            "NousFloatingTopBar" -> Panel("Cabeçalho flutuante") {
                NousFloatingTopBar("Coleção",leading={NousIconButton(NousSymbols.Home,"Início",{onAction("Início")})},
                    trailing={NousIconButton(NousSymbols.Search,"Buscar",{onAction("search")})})
            }
            "NousSplitToolbar" -> Panel("Ação principal separada") {
                NousSplitToolbar(Modifier.fillMaxWidth(),primary={NousFloatingButton(NousSymbols.Add,"Adicionar",{onAction("add")})},
                    secondary={NousIconButton(NousSymbols.Search,"Buscar",{onAction("search")}); NousIconButton(NousSymbols.Bookmark,"Salvar",{onAction("save")})})
            }
            "NousSegmentedControl" -> Panel("Seleção adaptativa") {
                NousSegmentedControl(options,selected,{selected=it},Modifier.fillMaxWidth())
            }
            "NousAdaptiveNavigation" -> {
                Panel("Navegação compacta") { NousAdaptiveNavigation(destinations,selected,{selected=it},Modifier.fillMaxWidth()) }
                Panel("Rail vertical") { NousAdaptiveNavigation(destinations,selected,{selected=it},vertical=true) }
            }
            "NousCommandPalette" -> Panel("Filtre e execute comandos") {
                NousCommandPalette(query,{query=it},actions,onAction,"Buscar comando","Limpar",Modifier.fillMaxWidth())
            }
            "NousContextualToolbar" -> Panel("Ações para uma seleção") {
                NousContextualToolbar(if(message=="Limpo")"0 selecionados" else "2 selecionados","Limpar seleção",{message="Limpo"},actions,onAction,"Mais opções",Modifier.fillMaxWidth())
            }
            "NousSelectField" -> Panel("Escolha uma opção") {
                Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    NousSelectField("Destino",options,selected,{selected=it},Modifier.fillMaxWidth())
                    NousSelectField("Indisponível",options,null,{},Modifier.fillMaxWidth(),enabled=false)
                }
            }
            "NousPasswordField" -> Panel("Texto de exemplo · alternar visibilidade") {
                NousPasswordField(exampleText,{exampleText=it},"Senha","Mostrar","Ocultar",Modifier.fillMaxWidth())
            }
            "NousTextField" -> {
                Panel("Entrada de texto") { NousTextField(query,{query=it},"Título",Modifier.fillMaxWidth()) }
                Panel("Erro e ajuda") { NousTextField("Texto inválido",{},"Título",Modifier.fillMaxWidth(),isError=true,supportingText="Revise o valor") }
                Panel("Desabilitado") { NousTextField("Indisponível",{},"Título",Modifier.fillMaxWidth(),enabled=false) }
            }
            "NousSearchBar" -> Panel("Pesquisa com limpeza") {
                NousSearchBar(query,{query=it},"Buscar na coleção","Limpar",Modifier.fillMaxWidth())
            }
            "NousRangeSlider" -> Panel("Intervalo · "+(interval.start*100).toInt()+"–"+(interval.endInclusive*100).toInt()+"%") {
                NousRangeSlider(interval,{interval=it},Modifier.fillMaxWidth())
            }
            "NousSearchField" -> Panel("Busca com sugestões") {
                NousSearchField(query,{query=it},"Buscar","Limpar",options.filter{it.second.contains(query,ignoreCase=true)},
                    {id->message=options.first{it.first==id}.second},Modifier.fillMaxWidth(),emptyLabel="Nenhum resultado")
            }
            "NousTooltip" -> Panel("Passe o ponteiro ou mantenha pressionado") {
                NousTooltip("Salvar na coleção"){NousIconButton(NousSymbols.Bookmark,"Salvar",{onAction("save")})}
            }
            "NousDialog" -> Panel("Diálogo de confirmação") {
                NousButton({open=true}){Text("Abrir diálogo")}
                if(open) NousDialog("Remover item?","O item será removido da coleção.","Remover","Cancelar",
                    {open=false;message="Removido"},{open=false;message="Cancelado"})
            }
            "NousPermissionRationale" -> Panel("Justificativa · exemplo sem solicitar acesso real") {
                NousButton({open=true}){Text("Ver justificativa")}
                if(open) NousPermissionRationale("Acesso à câmera","Permita o uso para capturar uma imagem.","Continuar","Cancelar",
                    {open=false;message="Continuar"},{open=false;message="Cancelado"})
            }
            "NousDropdownMenu" -> Panel("Menu ancorado") {
                Box {
                    NousButton({open=true},style=NousButtonStyle.Secondary){Text("Opções")}
                    NousDropdownMenu(open,{open=false}) {
                        options.forEach{(id,label)->DropdownMenuItem(text={Text(label)},onClick={selected=id;message=label;open=false})}
                    }
                }
            }
            "NousSheet" -> Panel("Painel inferior modal") {
                NousButton({open=true}){Text("Abrir painel")}
                if(open) NousSheet({open=false}) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        Text("Opções de coleção",style=MaterialTheme.typography.titleLarge)
                        NousButton({open=false;message="Concluído"}){Text("Concluir")}
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
            "NousAdaptiveScaffold" -> Panel("Conteúdo com espaçamento medido") {
                Box(Modifier.fillMaxWidth().height(260.dp)) {
                    NousAdaptiveScaffold(top={NousFloatingTopBar("Coleção")},bottom={
                        NousNavigationBar(destinations,selected,{selected=it},Modifier.fillMaxWidth())
                    },content={padding->Box(Modifier.fillMaxSize().padding(padding),contentAlignment=Alignment.Center){
                        Text("Conteúdo",color=NousColors.Ink)
                    }})
                }
            }
            else -> error("Missing advanced specimen: "+component)
        }
        if(message.isNotEmpty())Text(message,color=NousColors.Secondary,style=MaterialTheme.typography.bodySmall)
    }
}
