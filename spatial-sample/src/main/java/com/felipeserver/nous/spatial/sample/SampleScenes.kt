package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.*

private data class Scene(val id: String, val name: String, val purpose: String)
private val scenes = listOf(
    Scene("reading", "Leitura", "Hierarquia editorial, papel e preferências de leitura."),
    Scene("choice", "Escolha", "Seleção exclusiva e confirmação sem perder contexto."),
    Scene("precision", "Precisão", "Ajuste fino com valor explícito e duas formas de interação.")
)

@Composable
internal fun SampleSceneIndex(margin: Dp, onOpen: (String) -> Unit, onLegacy: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Exemplos", style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
        Text("Três maneiras de combinar os mesmos fundamentos.", style = MaterialTheme.typography.bodyLarge, color = NousColors.Secondary)
        scenes.forEach { scene ->
            Row(Modifier.fillMaxWidth().heightIn(min = 80.dp).clickable(role = Role.Button) { onOpen(scene.id) }
                .testTag("scene-entry-" + scene.id).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(56.dp).background(NousColors.Surface, NousShapes.card), contentAlignment = Alignment.Center) {
                    when (scene.id) {
                        "reading" -> Text("Aa", style = MaterialTheme.typography.headlineSmall, color = NousColors.Ink)
                        "choice" -> Icon(NousSymbols.Check, null, Modifier.size(26.dp), tint = NousColors.Olive)
                        else -> Icon(NousSymbols.Adjust, null, Modifier.size(26.dp), tint = NousColors.Ink)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(scene.name, style = MaterialTheme.typography.titleLarge, color = NousColors.Ink)
                    Text(scene.purpose, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
                }
            }
            HorizontalDivider(color = NousColors.Border)
        }
        Spacer(Modifier.height(12.dp))
        Text("Estudos anteriores", style = MaterialTheme.typography.titleMedium, color = NousColors.Secondary)
        Text("Hub, Orbit, Folio e Lens permanecem como referências históricas.", color = NousColors.Secondary,
            style = MaterialTheme.typography.bodyMedium)
        NousButton(onLegacy, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Abrir estudos anteriores") }
    }
}

@Composable
internal fun SampleScene(id: String, margin: Dp) {
    val scene = scenes.first { it.id == id }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxHeight().verticalScroll(rememberScrollState())
            .padding(margin).testTag("scene-" + id),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(scene.name, style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
            Text(scene.purpose, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
            when (id) {
                "reading" -> ReadingScene()
                "choice" -> ChoiceScene()
                else -> PrecisionScene()
            }
        }
    }
}

@Composable
private fun ReadingScene() {
    var larger by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    SpatialSurface(SpatialMaterial.Paper, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("NOTA DE CAMPO", style = MaterialTheme.typography.labelMedium)
            Text("O tempo das coisas", style = MaterialTheme.typography.headlineMedium)
            Text("Uma página aberta muda a relação com o tempo. O olhar encontra espaço para seguir uma ideia, retornar a uma frase e descobrir o que havia passado despercebido.",
                style = if (larger) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
            Text("A leitura ganha ritmo quando as ações ficam próximas, mas não disputam a atenção com o texto.",
                style = if (larger) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
        }
    }
    NousSettingsSwitch("Texto maior", "Altera a escala deste exemplo", larger, { larger = it }, Modifier.testTag("scene-reading-scale"))
    NousButton({ saved = !saved }, Modifier.fillMaxWidth().testTag("scene-reading-save"),
        style = if (saved) NousButtonStyle.Secondary else NousButtonStyle.Primary) { Text(if (saved) "Remover marcação" else "Marcar para ler") }
    Text(if (saved) "Página marcada" else "Página não marcada", style = MaterialTheme.typography.bodyMedium,
        color = NousColors.Secondary, modifier = Modifier.testTag("scene-reading-status"))
}

@Composable
private fun ChoiceScene() {
    var selected by rememberSaveable { mutableStateOf("balanced") }
    var applied by rememberSaveable { mutableStateOf("balanced") }
    val options = listOf("quiet" to "Silencioso", "balanced" to "Equilibrado", "complete" to "Completo")
    val descriptions = listOf("Apenas avisos essenciais.", "Avisos importantes e resumos.", "Todos os avisos disponíveis.")
    Text("Modo de avisos", style = MaterialTheme.typography.titleLarge, color = NousColors.Ink)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, (key, label) ->
            NousOptionSurface(selected == key, { selected = key }, Modifier.fillMaxWidth().testTag("scene-choice-" + key)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, style = MaterialTheme.typography.titleMedium)
                    Text(descriptions[i], style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
    NousButton({ applied = selected }, Modifier.fillMaxWidth().testTag("scene-choice-apply"), enabled = selected != applied) { Text("Aplicar escolha") }
    Text("Modo aplicado: " + options.first { it.first == applied }.second,
        color = NousColors.Secondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("scene-choice-status"))
}

@Composable
private fun PrecisionScene() {
    var value by rememberSaveable { mutableFloatStateOf(50f) }
    val format: (Float) -> String = { it.toInt().toString() + " %" }
    SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SpatialMetadata("Intensidade", format(value), Modifier.testTag("scene-precision-value"))
            SpatialPrecisionDial(value, { value = it }, 0f..100f, 5f, "Ajuste fino", "Diminuir", "Aumentar",
                Modifier.fillMaxWidth(), display = format)
        }
    }
    SpatialPrecisionSlider(value, { value = it }, "Ajuste linear", Modifier.fillMaxWidth().testTag("scene-precision-slider"),
        range = 0f..100f, steps = 19, display = format)
    NousButton({ value = 50f }, Modifier.fillMaxWidth().testTag("scene-precision-reset"),
        style = NousButtonStyle.Secondary) { Text("Restaurar intensidade") }
}
