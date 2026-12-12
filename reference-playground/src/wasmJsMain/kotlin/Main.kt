import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.spatial.*
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun main() {
    val query = window.location.search.removePrefix("?").split("&").associate { it.substringBefore("=") to it.substringAfter("=", "") }
    val component = query["component"]
    ComposeViewport(document.getElementById("app")!!) {
        val systemReducedMotion = rememberBrowserReducedMotion()
        if (query["lab"] == "g32" && component != null && component in switchLabVariants) SwitchLab(component, query["theme"] == "dark", systemReducedMotion)
        else if (component != null && component in supported) Preview(component, query["theme"] == "dark", procedural = query["procedural"] != "off", systemReducedMotion = systemReducedMotion)
        else Catalogue(query["theme"] == "dark", systemReducedMotion)
        SideEffect { document.getElementById("fallback")?.remove() }
    }
}
/** Browser preference is resolved by matchMedia in the HTML shell. Listen only
 * to change events, without a polling loop or modifying Compose state from JS. */
@Composable
private fun rememberBrowserReducedMotion(): Boolean {
    fun read() = document.documentElement?.getAttribute("data-nous-system-reduced-motion") == "true"
    var reduced by remember { mutableStateOf(read()) }
    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = { reduced = read() }
        window.addEventListener("nous-motion-preference", listener)
        onDispose { window.removeEventListener("nous-motion-preference", listener) }
    }
    return reduced
}
@Composable
private fun Preview(component: String, dark: Boolean, modifier: Modifier = Modifier.fillMaxSize(), procedural: Boolean = true, systemReducedMotion: Boolean = false) {
    var optical by remember { mutableStateOf(false) }
    val body: @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalWebOpticalExperiment provides optical,
            LocalWebProceduralEnabled provides procedural,
            LocalContentColor provides NousColors.Ink
        ) {
            Column(modifier.background(NousColors.Surface).verticalScroll(rememberScrollState()).padding(horizontal=16.dp, vertical=24.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if(component.startsWith("Spatial") || component=="NousOpticalSurface")
                    SpatialSpecimen(component,optical,{optical=it})
                else Specimen(component, optical, { optical = it })
            }
        }
    }
    if(component.startsWith("Spatial") || component=="NousOpticalSurface")
        OrganicSpatialTheme(NousProductProfile.Editorial,SpatialDirection.Spatial,darkTheme=dark,reduceTransparency=!optical,reduceMotion=systemReducedMotion,content=body)
    else NousTheme(darkTheme=dark,reduceTransparency=!optical,reduceMotion=systemReducedMotion,content=body)
}

@Composable
private fun Catalogue(initialDark: Boolean, systemReducedMotion: Boolean) {
    var dark by remember { mutableStateOf(initialDark) }
    var component by remember { mutableStateOf(supported.first()) }
    NousTheme(darkTheme = dark, reduceMotion = systemReducedMotion) {
        Column(Modifier.fillMaxSize().background(NousColors.Canvas).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("NOUS · laboratório", style=MaterialTheme.typography.headlineMedium)
            NousButton({ dark = !dark }) { Text(if(dark) "Tema claro" else "Tema escuro") }
            NousButton({ component = supported[(supported.indexOf(component)+1)%supported.size] },style=NousButtonStyle.Secondary) { Text("Componente: $component") }
            key(component,dark) { Preview(component,dark,Modifier.weight(1f).fillMaxWidth(), systemReducedMotion = systemReducedMotion) }
        }
    }
}
/**
 * Editorial specimens are a reference-only layout. No changes to the Android
 * composables or their density, geometry, interactions or accessibility APIs.
 */
@Composable
private fun Caption(label: String) {
    Text(label, color=NousColors.Ink, style=MaterialTheme.typography.labelMedium,
        textAlign=TextAlign.Center)
}
@Composable
private fun Feedback(label: String) {
    Spacer(Modifier.height(18.dp))
    Text(label,color=NousColors.Secondary,style=MaterialTheme.typography.bodySmall,textAlign=TextAlign.Center)
}
@Composable
private fun SpecimenGrid(labels: List<String>, maxColumns: Int=4, content: @Composable (Int)->Unit) {
    BoxWithConstraints(Modifier.widthIn(max=680.dp).fillMaxWidth()) {
        val columns = minOf(maxColumns, if(maxWidth < 420.dp) 2 else if(maxWidth < 560.dp) 3 else 4, labels.size)
        Column(Modifier.fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            labels.indices.chunked(columns).forEach { indices ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp),
                    verticalAlignment=Alignment.Top) {
                    indices.forEach { index ->
                        Column(Modifier.weight(1f), horizontalAlignment=Alignment.CenterHorizontally,
                            verticalArrangement=Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.fillMaxWidth().height(84.dp)
                                .background(NousColors.Muted,NousShapes.card),
                                contentAlignment=Alignment.Center) { content(index) }
                            Caption(labels[index])
                        }
                    }
                    repeat(columns-indices.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
@Composable
private fun Specimen(component: String, optical: Boolean, setOptical: (Boolean)->Unit) {
    var count by remember { mutableStateOf(0) }
    var first by remember { mutableStateOf(false) }
    var second by remember { mutableStateOf(true) }
    var value by remember { mutableStateOf(.62f) }
    when(component) {
        "NousButton" -> {
            SpecimenGrid(listOf("Principal","Secundário","Textual","Desabilitado","Foco · referência","Pressão · referência"),maxColumns=3) { i ->
                val style=when(i){1->NousButtonStyle.Secondary;2->NousButtonStyle.Text;else->NousButtonStyle.Primary}
                CompositionLocalProvider(LocalNousSpecimenState provides when(i){4->"Focused";5->"Pressed";else->null}) {
                    NousButton({count++},enabled=i!=3,style=style) { Text("Continuar") }
                }
            }
            Feedback(if(count==0) "Experimente as ações. Os dois últimos exemplos demonstram estados visuais." else "Ações realizadas: $count")
        }
        "NousIconButton" -> {
            SpecimenGrid(listOf("Buscar","Adicionar","Fechar","Desabilitado")) { i ->
                val icon=when(i){0->NousSymbols.Search;1->NousSymbols.Add;else->NousSymbols.Close}
                val label=listOf("Buscar","Adicionar","Fechar","Fechar")[i]
                NousIconButton(icon,label,{count++},enabled=i!=3)
            }
            Feedback(if(count==0) "Selecione um ícone para experimentar a interação." else "Ações realizadas: $count")
        }
        "NousFloatingButton" -> {
            SpecimenGrid(listOf("Adicionar","Buscar"),maxColumns=2) { i ->
                NousFloatingButton(if(i==0)NousSymbols.Add else NousSymbols.Search,
                    if(i==0)"Adicionar" else "Buscar",{count++})
            }
            Feedback(if(count==0) "Ações principais em uma superfície flutuante." else "Ações realizadas: $count")
        }
        "NousSwitch" -> {
            SpecimenGrid(listOf(if(first)"Ligado" else "Desligado",if(second)"Ligado" else "Desligado",
                "Inativo · desligado","Inativo · ligado")) { i ->
                when(i){0->NousSwitch(first,{first=it});1->NousSwitch(second,{second=it});
                    2->NousSwitch(false,{},enabled=false);else->NousSwitch(true,{},enabled=false)}
            }
            Feedback("Alterne os dois primeiros controles para comparar os estados.")
        }
        "NousCheckbox" -> {
            SpecimenGrid(listOf(if(first)"Marcado" else "Desmarcado",if(second)"Marcado" else "Desmarcado",
                "Inativo · vazio","Inativo · marcado")) { i ->
                when(i){0->NousCheckbox(first,{first=it});1->NousCheckbox(second,{second=it});
                    2->NousCheckbox(false,{},enabled=false);else->NousCheckbox(true,{},enabled=false)}
            }
            Feedback("Seleção independente; os dois últimos exemplos estão desabilitados.")
        }
        "NousSlider" -> {
            Column(Modifier.widthIn(max=440.dp).fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Caption("Valor · ${(value*100).toInt()}%")
                Box(Modifier.fillMaxWidth().background(NousColors.Muted,NousShapes.card).padding(horizontal=24.dp,vertical=8.dp)) {
                    NousSlider(value,{value=it},Modifier.fillMaxWidth())
                }
                Caption("Desabilitado")
                Box(Modifier.fillMaxWidth().background(NousColors.Muted,NousShapes.card).padding(horizontal=24.dp,vertical=8.dp)) {
                    NousSlider(.62f,{},Modifier.fillMaxWidth(),enabled=false)
                }
            }
            Feedback("Arraste o polegar para ajustar o valor.")
        }
        "NousGlassHost", "NousGlassSurface" -> {
            val palette=NousColors.current
            NousGlassHost(Modifier.widthIn(max=600.dp).fillMaxWidth().height(214.dp).clip(NousShapes.card),
                background={
                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(palette.oliveSoft,palette.clay,palette.olive))))
                    Box(Modifier.align(Alignment.TopStart).offset(x=24.dp,y=12.dp).size(124.dp).background(palette.surface.copy(alpha=.72f),CircleShape))
                    Box(Modifier.align(Alignment.BottomEnd).offset(x=(-20).dp,y=(-10).dp).size(146.dp,98.dp).background(palette.ink.copy(alpha=.28f),RoundedCornerShape(22.dp)))
                },
                content={
                    Column(Modifier.align(Alignment.Center),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        listOf(NousMaterial.Regular,NousMaterial.Thin,NousMaterial.Dense).forEach { material ->
                            NousGlassSurface(Modifier.size(154.dp,48.dp),material=material) {
                                Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                                    Text(material.name,color=NousColors.Ink,style=MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                })
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Caption("Efeito óptico")
                NousSwitch(optical,setOptical)
            }
            Feedback(if(optical) "Óptica experimental; Dense permanece opaco." else "Fallback sólido · ative para testar a refração.")
        }
        else -> StandardSpecimen(component)
    }
}
