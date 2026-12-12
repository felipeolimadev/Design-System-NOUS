package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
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
    Scene("reading", "Leitura", "Leia uma nota, amplie o texto e marque a página."),
    Scene("choice", "Escolha", "Ajuste os avisos e veja qual modo está em uso."),
    Scene("precision", "Precisão", "Ajuste a mesma medida no mostrador e no trilho.")
)

@Composable
internal fun SampleSceneIndex(margin: Dp, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Exemplos", style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Text("O tempo das coisas", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    if (saved) Icon(NousSymbols.Bookmark, null, tint = NousColors.Olive)
                }
            }
            Text("Uma página aberta muda a relação com o tempo. O olhar encontra espaço para seguir uma ideia, retornar a uma frase e descobrir o que havia passado despercebido.",
                style = if (larger) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
            Text("A leitura ganha ritmo quando as ações ficam próximas, mas não disputam a atenção com o texto.",
                style = if (larger) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge)
            NousButton({ saved = !saved }, Modifier.testTag("scene-reading-save"), style = NousButtonStyle.Text) {
                Text(if (saved) "Desfazer marcação" else "Marcar para ler")
            }
        }
    }
    NousSettingsSwitch("Texto maior", null, larger, { larger = it }, Modifier.testTag("scene-reading-scale"))
}

private val noticeModes = listOf(
    Triple("quiet", "Silencioso", "Apenas avisos essenciais."),
    Triple("balanced", "Equilibrado", "Avisos importantes e resumos."),
    Triple("complete", "Completo", "Todos os avisos disponíveis."),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceScene() {
    var selected by rememberSaveable { mutableStateOf("balanced") }
    var applied by rememberSaveable { mutableStateOf("balanced") }
    var previous by rememberSaveable { mutableStateOf<String?>(null) }
    Text("Modo de avisos", style = MaterialTheme.typography.titleLarge, color = NousColors.Ink)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        noticeModes.forEach { (key, label, description) ->
            val source = remember(key) { MutableInteractionSource() }
            val chosen = selected == key
            val shape = NousShapes.control
            Box(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
                .testTag("scene-choice-" + key)
                .selectable(selected = chosen, interactionSource = source, indication = null, role = Role.RadioButton,
                    onClick = { selected = key }), contentAlignment = Alignment.Center) {
                if (chosen) Box(Modifier.matchParentSize().background(NousColors.OliveSoft, shape))
                Box(Modifier.matchParentSize().sampleContactFace(source, shape))
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                        if (chosen) Box(Modifier.size(7.dp, 16.dp).background(NousColors.Olive, CircleShape))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(label, style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
                    }
                    Box(Modifier.width(54.dp)) {
                        if (applied == key) Text("Em uso", style = MaterialTheme.typography.labelLarge,
                            color = NousColors.Ink, modifier = Modifier.testTag("scene-choice-applied"))
                    }
                }
            }
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NousButton({
            previous = applied
            applied = selected
        }, Modifier.testTag("scene-choice-apply"), enabled = selected != applied) { Text("Aplicar escolha") }
        previous?.let { prior ->
            NousButton({ applied = prior; selected = prior; previous = null },
                Modifier.testTag("scene-choice-undo"), style = NousButtonStyle.Text) { Text("Desfazer") }
        }
    }
}

@Composable
private fun PrecisionScene() {
    var value by rememberSaveable { mutableFloatStateOf(50f) }
    val range = 0f..100f
    val step = 5f
    val format: (Float) -> String = { it.toInt().toString() + " %" }
    SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SpatialPrecisionDial(value, { value = it }, range, step, "Intensidade",
                "Diminuir 5 pontos", "Aumentar 5 pontos",
                Modifier.fillMaxWidth().testTag("scene-precision-dial"), display = format)
        }
    }
    SpatialPrecisionSlider(value, { value = it }, "Ajuste linear", enabled = true, readingVisible = false,
        modifier = Modifier.fillMaxWidth().testTag("scene-precision-slider"),
        range = range, steps = 19, display = format)
    NousButton({ value = 50f }, Modifier.testTag("scene-precision-reset"),
        style = NousButtonStyle.Text, enabled = value != 50f) { Text("Restaurar intensidade") }
}
