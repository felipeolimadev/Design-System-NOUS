package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.*
import com.felipeserver.nous.designsystem.motion.*
import com.felipeserver.nous.designsystem.spatial.*

/** Private P0 studies: retain Compose interaction primitives; test original NOUS visual grammar.
 * Not a second shared component library. Promote approved general patterns through contribution review.
 * All data and actions are synthetic. */
@Composable private fun TaskHeading(kicker: String, title: String, description: String? = null, editorial: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(kicker, style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text(title, style = MaterialTheme.typography.headlineLarge.copy(
            fontFamily = if (editorial) NousFonts.Editorial else NousFonts.Interface,
            fontWeight = if (editorial) FontWeight.Normal else FontWeight.SemiBold))
        description?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary) }
    }
}

/** Ink plate for a single primary action; no default Material pill or elevation. */
@Composable private fun StudyAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, primary: Boolean = true) {
    val fill = if (!enabled) NousColors.Muted else if (primary) NousColors.Ink else NousColors.Surface
    val ink = if (!enabled) NousColors.Secondary else if (primary) NousColors.Canvas else NousColors.Ink
    Surface(onClick = onClick, enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp).semantics { role = Role.Button },
        shape = SpatialGeometry.content, color = fill, contentColor = ink,
        border = if (primary && enabled) null else BorderStroke(1.dp, NousColors.Secondary)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Selection is expressed by text, a rule and a check, never by color alone. */
@Composable private fun StudyChoice(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.selectable(selected = active, onClick = onClick, role = Role.RadioButton)
        .heightIn(min = 48.dp), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) NousColors.Ink else NousColors.Secondary)
            if (active) Icon(NousSymbols.Check, null, Modifier.size(16.dp), tint = NousColors.Olive)
        }
        Box(Modifier.fillMaxWidth().height(if (active) 2.dp else 1.dp)
            .background(if (active) NousColors.Olive else NousColors.Border))
    }
}

@Composable private fun StudyChoices(options: List<Pair<String, String>>, value: String, onChange: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 320.dp || LocalDensity.current.fontScale > 1.3f) {
            Column(Modifier.fillMaxWidth().selectableGroup()) {
                options.forEach { (id, label) -> StudyChoice(label, value == id, { onChange(id) }, Modifier.fillMaxWidth().testTag("study-choice-$id")) }
            }
        } else Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (id, label) -> StudyChoice(label, value == id, { onChange(id) }, Modifier.weight(1f).testTag("study-choice-$id")) }
        }
    }
}

@Composable private fun StudyListRow(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .semantics { role = Role.Button }, color = NousColors.Canvas, contentColor = NousColors.Ink) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(NousSymbols.Bookmark, null, Modifier.size(20.dp), tint = NousColors.Secondary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
            }
        }
    }
}

@Composable internal fun P0Hub(note: String, onSelect: (String) -> Unit) {
    TaskHeading("WORKSPACE / 01", "Seus modelos.", "Inteligência no seu dispositivo.", editorial = true)
    HorizontalDivider(color = NousColors.Secondary)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("MODELO ATIVO", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text("Qwen 3", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).background(NousColors.Offline, CircleShape))
            Text("Local · Pronto", style = MaterialTheme.typography.bodyMedium, color = NousColors.Offline)
        }
        Text("ONNX   /   4,2 GB", style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
        StudyAction("Abrir modelo", { onSelect("Selecionado: Qwen 3") }, Modifier.fillMaxWidth().testTag("p0-primary"))
    }
    Text("08 modelos · 12 GB de armazenamento", style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    HorizontalDivider(color = NousColors.Border)
    Text("MODELOS RECENTES", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
    Column {
        listOf("Gemma", "Llama", "Qwen").forEach { model ->
            StudyListRow(model, "Amostra · modelo local") { onSelect("Selecionado: $model") }
        }
    }
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
}

@Composable internal fun P0Orbit(query: String, onQuery: (String) -> Unit, note: String, onNote: (String) -> Unit) {
    var destination by rememberSaveable { mutableStateOf("ask") }
    var mode by rememberSaveable { mutableStateOf("adaptive") }
    var sheet by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val valid = remember(query) { runCatching {
        val uri = java.net.URI(query.trim())
        uri.scheme?.lowercase(java.util.Locale.ROOT) in listOf("http", "https") && !uri.host.isNullOrBlank()
    }.getOrDefault(false) }
    TaskHeading("ORBIT / ROTEAMENTO", "Abra um link.", "Escolha como encaminhar o endereço. Apenas uma simulação local.")
    // The input retains native editing/keyboard semantics. The route decision is contextual, not a permanent form.
    NousTextField(query, onQuery, "Endereço HTTP(S)", Modifier.fillMaxWidth())
    if (query.isNotBlank() && !valid) Text("Informe um endereço HTTP ou HTTPS.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    StudyAction("Escolher destino", { focus.clearFocus(); keyboard?.hide(); sheet = true },
        Modifier.fillMaxWidth().testTag("p0-primary"), enabled = valid)
    HorizontalDivider(color = NousColors.Border)
    Text(note, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    if (sheet) SpatialActionSheet({ sheet = false }, footer = {
        StudyAction("Simular abertura", {
            onNote("Encaminhamento simulado · " + (if (destination == "ask") "Perguntar sempre" else "Navegador padrão") +
                " · " + (if (mode == "adaptive") "Adaptativa" else "Tela cheia"))
            sheet = false
        }, Modifier.fillMaxWidth().testTag("p0-route-confirm"), enabled = valid)
    }) {
        Text("ORBIT / LINK SHEET", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text("Encaminhar link", style = MaterialTheme.typography.headlineMedium)
        Text(query.trim(), style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
        HorizontalDivider(color = NousColors.Border)
        Text("DESTINO", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
        Column(Modifier.selectableGroup()) {
            StudyChoice("Perguntar sempre", destination == "ask", { destination = "ask" }, Modifier.fillMaxWidth().testTag("study-choice-ask"))
            StudyChoice("Navegador padrão", destination == "browser", { destination = "browser" }, Modifier.fillMaxWidth().testTag("study-choice-browser"))
        }
        Text("APRESENTAÇÃO SOLICITADA", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
        StudyChoices(listOf("adaptive" to "Adaptativa", "full" to "Tela cheia"), mode, { mode = it })
        Text("O navegador decide se aceita a apresentação.", style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    }
}

@Composable internal fun P0Folio(reading: Boolean, onRead: () -> Unit, onSelect: () -> Unit) {
    if (reading) {
        TaskHeading("LEITURA / ENSAIO", "A arte de prestar atenção.", "Uma pausa em meio ao ruído.", editorial = true)
        HorizontalDivider(color = NousColors.Clay)
        listOf("A atenção é uma maneira de habitar o mundo. Quando reduzimos o ruído, percebemos detalhes que antes passavam despercebidos.",
            "As ideias não precisam competir por espaço. Uma página pode respirar, e cada palavra pode encontrar seu lugar.",
            "O design também é uma escolha sobre o que merece nossa atenção. A tecnologia mais agradável permite que a tarefa venha primeiro.").forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NousFonts.Editorial))
        }
        StudyAction("Demonstrar seleção de texto", onSelect, Modifier.fillMaxWidth(), primary = false)
    } else {
        TaskHeading("BIBLIOTECA / 01", "Ideias reunidas.", "Um espaço pessoal para leitura.", editorial = true)
        // Editorial folio: a ruled feature with a continuous paper plane rather than a colored hero card.
        Box(Modifier.fillMaxWidth().background(NousColors.Surface, SpatialGeometry.editorial)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(40.dp).height(2.dp).background(NousColors.Clay))
                Text("CONTINUE LENDO", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
                Text("A arte de prestar atenção", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NousFonts.Editorial))
                Row(Modifier.fillMaxWidth().height(3.dp).background(NousColors.Border)) {
                    Box(Modifier.weight(.62f).fillMaxHeight().background(NousColors.Olive))
                    Spacer(Modifier.weight(.38f))
                }
                Text("Ensaio · 62% concluído", style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
                StudyAction("Ler", onRead, Modifier.fillMaxWidth().testTag("p0-primary"))
            }
        }
        var filter by rememberSaveable { mutableStateOf("all") }
        StudyChoices(listOf("all" to "Tudo", "unread" to "Não lidos", "notes" to "Notas"), filter, { filter = it })
        Text("SUA COLEÇÃO", style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
        val items = listOf("Design para a calma", "Um livro de pequenas coisas", "Notas sobre a luz")
        val visible = when(filter) { "notes" -> listOf(2); "unread" -> listOf(0, 1); else -> items.indices.toList() }
        Column {
            visible.forEach { i -> StudyListRow(items[i], "${6+i*3} min · amostra", onRead) }
        }
    }
}

@Composable internal fun P0Lens(iso: Float, note: String, scene: @Composable (Modifier, Float) -> Unit) {
    var zoom by rememberSaveable { mutableStateOf("1") }
    // Keep the scene free of palette-dependent tinted overlays; marks are neutral.
    Text("Precisão.", style = MaterialTheme.typography.headlineSmall.copy(fontFamily = NousFonts.Interface, fontWeight = FontWeight.SemiBold))
    Text("Visor sintético · sem acesso à câmera.", style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val shape = RoundedCornerShape(4.dp)
        Box(Modifier.fillMaxWidth().height((maxWidth * .93f).coerceIn(180.dp, 340.dp)).clip(shape)) {
            scene(Modifier.matchParentSize(), zoom.toFloat())
            Canvas(Modifier.matchParentSize()) {
                val inset = 12.dp.toPx()
                val arm = 16.dp.toPx()
                val corners = listOf(Triple(inset, inset, Pair(1f, 1f)), Triple(size.width-inset, inset, Pair(-1f, 1f)),
                    Triple(inset, size.height-inset, Pair(1f, -1f)), Triple(size.width-inset, size.height-inset, Pair(-1f, -1f)))
                for ((x,y,sign) in corners) {
                    val start = Offset(x,y)
                    val endH = Offset(x+arm*sign.first,y)
                    val endV = Offset(x,y+arm*sign.second)
                    drawLine(Color.Black.copy(alpha=.6f),start,endH,3.dp.toPx())
                    drawLine(Color.Black.copy(alpha=.6f),start,endV,3.dp.toPx())
                    drawLine(Color.White,start,endH,1.dp.toPx())
                    drawLine(Color.White,start,endV,1.dp.toPx())
                }
            }
        }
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
    StudyChoices(listOf("0.6" to "0,6×", "1" to "1×", "2" to "2×"), zoom, { zoom = it })
    Text(note, color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
}

@Composable internal fun P0CaptureBar(iso: Float, onAdjust: () -> Unit, onCapture: () -> Unit) {
    val haptic = rememberNousHaptics()
    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        StudyAction("ISO ${iso.toInt()} · Ajustar", onAdjust, Modifier.weight(1f), primary = false)
        // Concentric instrument shutter, not a Material filled icon button. Native Surface handles focus/press.
        Surface(onClick = { haptic(NousHaptic.Confirm); onCapture() },
            modifier = Modifier.size(64.dp).testTag("p0-primary").semantics {
                role = Role.Button
                contentDescription = "Capturar amostra"
            }, shape = CircleShape, color = NousColors.Canvas, border = BorderStroke(2.dp, NousColors.Ink)) {
            Box(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxSize().background(NousColors.Ink, CircleShape))
            }
        }
    }
}
