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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols
import com.felipeserver.nous.designsystem.materials.LocalReduceTransparency
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.*

@Composable
internal fun SampleLabIndex(margin: Dp, onOpen: (String) -> Unit, onSettings: () -> Unit, onRecorder: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin).testTag("lab-index"),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Laboratório", style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
        Text("Observe um fator por vez. Os estudos não alteram os componentes em produção.",
            style = MaterialTheme.typography.bodyLarge, color = NousColors.Secondary)
        val entries = listOf(
            Triple("materials", "Materiais e shaders", "Doze acabamentos, qualidade e fundo de referência."),
            Triple("motion", "Movimento e interação", "Compare os estudos A/B/C existentes e suas interrupções."),
            Triple("accessibility", "Acessibilidade", "Verifique escala, direção e estados sem depender da cor.")
        )
        entries.forEach { (id, title, purpose) ->
            Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(role = Role.Button) { onOpen(id) }
                .testTag("lab-entry-" + id).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(when (id) {
                    "materials" -> NousSymbols.Bookmark
                    "motion" -> NousSymbols.Adjust
                    else -> NousSymbols.Check
                }, null, Modifier.size(28.dp), tint = NousColors.Olive)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                    Text(purpose, style = MaterialTheme.typography.bodyMedium, color = NousColors.Secondary)
                }
            }
            HorizontalDivider(color = NousColors.Border)
        }
        Text("Registro de evidência", style = MaterialTheme.typography.titleMedium)
        Text("A gravação preserva os IDs, estados e ordem do catálogo anterior.", color = NousColors.Secondary)
        NousButton(onRecorder, Modifier.fillMaxWidth().testTag("library-recorder")) { Text("Abrir gravação contínua") }
        NousButton(onSettings, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Tema e acessibilidade") }
    }
}

@Composable
internal fun SampleLaboratory(id: String, margin: Dp, onSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margin).testTag("lab-" + id),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (id) {
            "materials" -> {
                Text("Materiais e shaders", style = MaterialTheme.typography.headlineLarge)
                Text("Compare qualidade e fundo mantendo acabamento, escala e geometria do mestre.", color = NousColors.Secondary)
                MaterialReferenceLab()
            }
            "motion" -> {
                Text("Movimento e interação", style = MaterialTheme.typography.headlineLarge)
                Text("A: imediato; B: contínuo; C: resposta tátil candidata. Interrompa e inverta a escolha. Nenhum valor novo está aprovado.", color = NousColors.Secondary)
                P0StudyLab(initialInteractionVariant = 0)
                NousButton(onSettings, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Testar redução de movimento") }
            }
            "accessibility" -> {
                var checked by rememberSaveable { mutableStateOf(false) }
                var disabled by rememberSaveable { mutableStateOf(false) }
                val font = LocalDensity.current.fontScale
                val direction = LocalLayoutDirection.current
                Text("Acessibilidade", style = MaterialTheme.typography.headlineLarge)
                Text("Escala de fonte: " + (font * 100).toInt() + "% · " + if (direction == LayoutDirection.Rtl) "RTL" else "LTR",
                    modifier = Modifier.testTag("lab-accessibility-context"), color = NousColors.Secondary)
                Text(if (LocalReduceTransparency.current) "Transparência reduzida" else "Transparência conforme política", color = NousColors.Secondary)
                NousSettingsSwitch("Preferência de exemplo", "Rótulo longo para conferir a quebra de linha.", checked, { checked = it },
                    Modifier.testTag("lab-accessibility-switch"), enabled = !disabled)
                NousSettingsSwitch("Desabilitar exemplo", null, disabled, { disabled = it }, Modifier.testTag("lab-accessibility-disable"))
                Text("Estado: " + (if (checked) "ligado" else "desligado") + " · " + (if (disabled) "desabilitado" else "habilitado"),
                    modifier = Modifier.testTag("lab-accessibility-state"))
                NousButton(onSettings, Modifier.fillMaxWidth(), style = NousButtonStyle.Secondary) { Text("Ajustar tema, escala e direção") }
                Text("Teste de leitor de tela e dispositivo físico permanece necessário.", color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
            }
            else -> error("Unknown laboratory route: " + id)
        }
    }
}
