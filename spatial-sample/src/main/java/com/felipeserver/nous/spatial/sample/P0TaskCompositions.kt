package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.*
import com.felipeserver.nous.designsystem.motion.*
import com.felipeserver.nous.designsystem.spatial.*

/** Sample-only P0 candidates. All data and actions are synthetic. */
@Composable private fun TaskHeading(kicker: String, title: String, description: String? = null, editorial: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(kicker, style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text(title, style = MaterialTheme.typography.headlineLarge.copy(
            fontFamily = if (editorial) NousFonts.Editorial else NousFonts.Interface,
            fontWeight = if (editorial) FontWeight.Normal else FontWeight.SemiBold))
        description?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary) }
    }
}

@Composable private fun QuietPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = NousColors.Surface, contentColor = NousColors.Ink,
        border = androidx.compose.foundation.BorderStroke(1.dp, NousColors.Border)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable internal fun P0Hub(note: String, onSelect: (String) -> Unit) {
    TaskHeading("WORKSPACE / 01", "Seus modelos.", "Inteligência no seu dispositivo.", editorial = true)
    QuietPanel {
        Text("MODELO ATIVO", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text("Qwen 3", style = MaterialTheme.typography.headlineMedium)
        Text("Local · Pronto", style = MaterialTheme.typography.bodyMedium)
        SpatialMetadata("ONNX", "4,2 GB")
        NousButton({ onSelect("Selecionado: Qwen 3") }, Modifier.fillMaxWidth().testTag("p0-primary")) { Text("Abrir modelo") }
    }
    Text("08 modelos · 12 GB de armazenamento", style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
    Text("MODELOS RECENTES", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
    listOf("Gemma", "Llama", "Qwen").forEachIndexed { index, model ->
        if (index != 0) HorizontalDivider(color = NousColors.Border)
        NousListItem(model, subtitle = "Amostra · modelo local", leading = { Icon(NousSymbols.Bookmark, null) }, onClick = { onSelect("Selecionado: $model") })
    }
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
}

@Composable internal fun P0Orbit(query: String, onQuery: (String) -> Unit, note: String, onNote: (String) -> Unit) {
    var destination by rememberSaveable { mutableStateOf("ask") }
    var mode by rememberSaveable { mutableStateOf("adaptive") }
    val focus = LocalFocusManager.current
    TaskHeading("ORBIT / ROTEAMENTO", "Abra um link.", "Escolha como encaminhar o endereço. Apenas uma simulação local.")
    NousTextField(query, onQuery, "Endereço HTTP(S)", Modifier.fillMaxWidth())
    Text("DESTINO", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
    NousSelectField("Destino", listOf("ask" to "Perguntar sempre", "browser" to "Navegador padrão"), destination, { destination = it })
    Text("APRESENTAÇÃO SOLICITADA", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
    NousSegmentedControl(listOf("adaptive" to "Adaptativa", "full" to "Tela cheia"), mode, { mode = it })
    Text("O navegador decide se aceita a apresentação.", style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    val valid = remember(query) { runCatching {
        val uri = java.net.URI(query.trim())
        uri.scheme?.lowercase(java.util.Locale.ROOT) in listOf("http", "https") && !uri.host.isNullOrBlank()
    }.getOrDefault(false) }
    NousButton({
        focus.clearFocus()
        onNote("Encaminhamento simulado · " + (if (destination == "ask") "Perguntar sempre" else "Navegador padrão") +
            " · " + (if (mode == "adaptive") "Adaptativa" else "Tela cheia"))
    }, Modifier.fillMaxWidth().testTag("p0-primary"), enabled = valid) { Text("Simular abertura") }
    if (query.isNotBlank() && !valid) Text("Informe um endereço HTTP ou HTTPS.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    HorizontalDivider(color = NousColors.Border)
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
}

@Composable internal fun P0Folio(reading: Boolean, onRead: () -> Unit, onSelect: () -> Unit) {
    if (reading) {
        TaskHeading("LEITURA / ENSAIO", "A arte de prestar atenção.", "Uma pausa em meio ao ruído.", editorial = true)
        listOf("A atenção é uma maneira de habitar o mundo. Quando reduzimos o ruído, percebemos detalhes que antes passavam despercebidos.",
            "As ideias não precisam competir por espaço. Uma página pode respirar, e cada palavra pode encontrar seu lugar.",
            "O design também é uma escolha sobre o que merece nossa atenção. A tecnologia mais agradável permite que a tarefa venha primeiro.").forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NousFonts.Editorial))
        }
        NousButton(onSelect, Modifier.fillMaxWidth(), style = NousButtonStyle.Text) { Text("Demonstrar seleção de texto") }
    } else {
        TaskHeading("BIBLIOTECA / 01", "Ideias reunidas.", "Um espaço pessoal para leitura.", editorial = true)
        QuietPanel {
            Text("CONTINUE LENDO", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
            Text("A arte de prestar atenção", style = MaterialTheme.typography.headlineMedium)
            LinearProgressIndicator(progress = { .62f }, modifier = Modifier.fillMaxWidth())
            Text("Ensaio · 62% concluído", style = MaterialTheme.typography.bodySmall)
            NousButton(onRead, Modifier.fillMaxWidth().testTag("p0-primary")) { Text("Ler") }
        }
        var filter by rememberSaveable { mutableStateOf("all") }
        NousSegmentedControl(listOf("all" to "Tudo", "unread" to "Não lidos", "notes" to "Notas"), filter, { filter = it })
        Text("SUA COLEÇÃO", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
        val items = listOf("Design para a calma", "Um livro de pequenas coisas", "Notas sobre a luz")
        val visible = when(filter) { "notes" -> listOf(2); "unread" -> listOf(0, 1); else -> items.indices.toList() }
        visible.forEach { i -> NousListItem(items[i], subtitle = "${6+i*3} min · amostra", leading = { Icon(NousSymbols.Bookmark,null) }, onClick = onRead) }
    }
}

@Composable internal fun P0Lens(iso: Float, note: String, scene: @Composable (Modifier, Float) -> Unit) {
    var zoom by rememberSaveable { mutableStateOf("1") }
    TaskHeading("LENS / INSTRUMENTO", "Precisão.", "Visor sintético · sem acesso à câmera.")
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        scene(Modifier.fillMaxWidth().height((maxWidth * .93f).coerceIn(180.dp, 340.dp)).clip(RoundedCornerShape(4.dp)), zoom.toFloat())
    }
    if (LocalDensity.current.fontScale > 1.3f) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SpatialMetadata("ISO", iso.toInt().toString())
        SpatialMetadata("OBTURADOR", "1/125")
        SpatialMetadata("EV", "+0.0")
    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        SpatialMetadata("ISO", iso.toInt().toString())
        SpatialMetadata("OBTURADOR", "1/125")
        SpatialMetadata("EV", "+0.0")
    }
    NousSegmentedControl(listOf("0.6" to "0,6×", "1" to "1×", "2" to "2×"), zoom, { zoom = it })
    Text(note, color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
}

@Composable internal fun P0CaptureBar(iso: Float, onAdjust: () -> Unit, onCapture: () -> Unit) {
    val haptic = rememberNousHaptics()
    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        NousButton(onAdjust, Modifier.weight(1f).heightIn(min = 48.dp), style = NousButtonStyle.Secondary) { Text("ISO ${iso.toInt()} · Ajustar") }
        FilledIconButton({ haptic(NousHaptic.Confirm); onCapture() }, Modifier.size(64.dp).testTag("p0-primary"),
            shape = SpatialGeometry.capsule) { Icon(NousSymbols.Lens, "Capturar amostra", Modifier.size(32.dp)) }
    }
}
