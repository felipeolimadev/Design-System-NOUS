import androidx.compose.foundation.background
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
import kotlinx.browser.document
import kotlinx.browser.window

private val supported = listOf("NousButton","NousIconButton","NousFloatingButton","NousSwitch","NousCheckbox","NousSlider","NousGlassHost","NousGlassSurface")
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun main() {
    val query = window.location.search.removePrefix("?").split("&").associate { it.substringBefore("=") to it.substringAfter("=", "") }
    val component = query["component"]
    ComposeViewport(document.getElementById("app")!!) {
        if (component != null && component in supported) Preview(component, query["theme"] == "dark")
        else Catalogue(query["theme"] == "dark")
        SideEffect { document.getElementById("fallback")?.remove() }
    }
}
@Composable
private fun Preview(component: String, dark: Boolean, modifier: Modifier = Modifier.fillMaxSize()) {
    var optical by remember { mutableStateOf(false) }
    NousTheme(darkTheme = dark, reduceTransparency = !optical) {
        CompositionLocalProvider(LocalWebOpticalExperiment provides optical) {
            Column(modifier.background(NousColors.Canvas).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Specimen(component, optical, { optical = it })
            }
        }
    }
}
@Composable
private fun Catalogue(initialDark: Boolean) {
    var dark by remember { mutableStateOf(initialDark) }
    var component by remember { mutableStateOf(supported.first()) }
    NousTheme(darkTheme = dark) {
        Column(Modifier.fillMaxSize().background(NousColors.Canvas).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("NOUS · laboratório", style=MaterialTheme.typography.headlineMedium)
            NousButton({ dark = !dark }) { Text(if(dark) "Tema claro" else "Tema escuro") }
            NousButton({ component = supported[(supported.indexOf(component)+1)%supported.size] },style=NousButtonStyle.Secondary) { Text("Componente: $component") }
            key(component,dark) { Preview(component,dark,Modifier.weight(1f).fillMaxWidth()) }
        }
    }
}
@Composable
private fun Specimen(component: String, optical: Boolean, setOptical: (Boolean)->Unit) {
    var count by remember { mutableStateOf(0) }
    var checked by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf(.62f) }
    when(component) {
        "NousButton" -> {
            NousButtonStyle.entries.forEach { style ->
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
                    Text(style.name, style=MaterialTheme.typography.labelMedium)
                    NousButton({count++},style=style) { Text("Continuar") }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
                Text("Desabilitado",style=MaterialTheme.typography.labelMedium)
                NousButton({},enabled=false) { Text("Continuar") }
            }
            Text("Ações realizadas: $count",style=MaterialTheme.typography.bodySmall)
        }
        "NousIconButton" -> {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                NousIconButton(NousSymbols.Search,"Buscar",{count++})
                NousIconButton(NousSymbols.Add,"Adicionar",{count++})
                NousIconButton(NousSymbols.Close,"Fechar",{},enabled=false)
            }
            Text("Ações realizadas: $count")
        }
        "NousFloatingButton" -> {
            NousFloatingButton(NousSymbols.Add,"Adicionar",{count++})
            Text("Ações realizadas: $count")
        }
        "NousSwitch" -> {
            Text("Interativo")
            NousSwitch(checked,{checked=it})
            Text(if(checked) "Ligado" else "Desligado")
            Text("Desabilitado")
            Row { NousSwitch(false,{},enabled=false); NousSwitch(true,{},enabled=false) }
        }
        "NousCheckbox" -> {
            Text("Interativo")
            NousCheckbox(checked,{checked=it})
            Text(if(checked) "Marcado" else "Desmarcado")
            Text("Desabilitado")
            Row { NousCheckbox(false,{},enabled=false); NousCheckbox(true,{},enabled=false) }
        }
        "NousSlider" -> {
            Text("Valor: ${(value*100).toInt()}%")
            NousSlider(value,{value=it},Modifier.widthIn(max=360.dp).fillMaxWidth())
            Text("Desabilitado")
            NousSlider(.62f,{},Modifier.widthIn(max=360.dp).fillMaxWidth(),enabled=false)
        }
        "NousGlassHost", "NousGlassSurface" -> {
            NousButton({setOptical(!optical)},style=NousButtonStyle.Secondary) { Text(if(optical) "Usar fallback opaco" else "Testar efeito óptico") }
            NousGlassHost(Modifier.widthIn(max=360.dp).fillMaxWidth().height(220.dp),
                background={Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(NousColors.OliveSoft,NousColors.Clay,NousColors.Olive))))},
                content={NousGlassSurface(Modifier.align(Alignment.Center).size(170.dp,64.dp)) {
                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("NOUS Glass",color=NousColors.Ink)}
                }})
            Text(if(optical) "Óptica experimental; pode usar fallback do renderer." else "Fallback sólido",style=MaterialTheme.typography.bodySmall)
        }
    }
}
