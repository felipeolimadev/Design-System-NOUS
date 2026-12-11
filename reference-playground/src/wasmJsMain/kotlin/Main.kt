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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*
import kotlinx.browser.document

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.getElementById("app")!!) {
        Playground()
        SideEffect { document.getElementById("fallback")?.remove() }
    }
}
@Composable
private fun Playground() {
    var dark by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    var reduced by remember { mutableStateOf(false) }
    var rtl by remember { mutableStateOf(false) }
    var optical by remember { mutableStateOf(false) }
    var style by remember { mutableStateOf(NousButtonStyle.Primary) }
    var clicks by remember { mutableStateOf(0) }
    var value by remember { mutableStateOf(.62f) }
    NousTheme(darkTheme = dark, reduceTransparency = !optical, reduceMotion = reduced) {
        CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalWebOpticalExperiment provides optical) {
            Column(Modifier.fillMaxSize().background(NousColors.Canvas).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("NOUS Reference · laboratório web", style = MaterialTheme.typography.headlineMedium)
                Text("Código canônico Android. Candidato experimental, não paridade certificada.")
                NousButton({ dark = !dark }) { Text(if (dark) "Claro" else "Escuro") }
                NousButton({ enabled = !enabled }, style = NousButtonStyle.Secondary) { Text(if (enabled) "Desabilitar" else "Habilitar") }
                NousButton({ reduced = !reduced }, style = NousButtonStyle.Text) { Text(if (reduced) "Movimento reduzido" else "Movimento padrão") }
                NousButton({ rtl = !rtl }, style = NousButtonStyle.Text) { Text(if (rtl) "RTL" else "LTR") }
                Text("NousButton", style = MaterialTheme.typography.titleLarge)
                NousButton({ style = NousButtonStyle.entries[(style.ordinal + 1) % NousButtonStyle.entries.size] },
                    style = NousButtonStyle.Secondary) { Text("Variante: " + style.name) }
                NousButton({ clicks++ }, enabled = enabled, style = style) { Text("Ação · " + clicks) }
                Text("NousSlider · " + (value * 100).toInt() + "%", style = MaterialTheme.typography.titleLarge)
                NousSlider(value, { value = it }, Modifier.widthIn(max = 360.dp).fillMaxWidth(), enabled = enabled)
                Text("NousGlassSurface", style = MaterialTheme.typography.titleLarge)
                NousButton({ optical = !optical }, style = NousButtonStyle.Secondary) { Text(if (optical) "Usar fallback opaco" else "Testar efeito óptico") }
                NousGlassHost(Modifier.widthIn(max = 360.dp).fillMaxWidth().height(180.dp),
                    background = { Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(NousColors.OliveSoft, NousColors.Clay, NousColors.Olive)))) },
                    content = {
                        NousGlassSurface(Modifier.align(Alignment.Center).size(170.dp, 64.dp)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("NOUS Glass", color = NousColors.Ink) }
                        }
                    })
                Text("Sem prova de paridade visual, desempenho ou acessibilidade. Consulte a documentação Android.")
            }
        }
    }
}
