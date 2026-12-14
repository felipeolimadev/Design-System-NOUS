package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.layout.*
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.spatial.SpatialPrecisionDial
import com.felipeserver.nous.designsystem.spatial.SpatialPrecisionSlider
import kotlin.math.roundToInt

internal const val PhysicalReviewAvailable = true

/** Same real component implementation as the device fixtures, with real input and
 * hardware haptics. No forced pressed state, mock renderer or global opt-in. */
@Composable
internal fun ColumnScope.PhysicalReviewPage(onSettings: () -> Unit) {
    var candidate by rememberSaveable { mutableStateOf(true) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    var slider by rememberSaveable { mutableFloatStateOf(.5f) }
    var dial by rememberSaveable { mutableFloatStateOf(.5f) }
    var menuOpen by remember { mutableStateOf(false) }
    var action by rememberSaveable { mutableStateOf("Nenhuma") }

    Text("Teste físico", style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
    Text("Cinco componentes · R121 / R122 / R123 / R124 / R129",
        style = MaterialTheme.typography.labelMedium, color = NousColors.Secondary)
    NousSegmentedControl(listOf("baseline" to "Padrão", "candidate" to "Novo"),
        if (candidate) "candidate" else "baseline", {
            menuOpen = false
            candidate = it == "candidate"
        })
    Text(if (candidate) "Candidatos experimentais ativos" else "Implementações padrão ativas",
        Modifier.testTag("physical-variant"), color = NousColors.Secondary)
    NousButton(onSettings, style = NousButtonStyle.Text) { Text("Tema e acessibilidade") }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Habilitar controles", Modifier.weight(1f))
        NousSwitch(enabled, { enabled = it; if (!it) menuOpen = false },
            Modifier.testTag("physical-enable"))
    }
    HorizontalDivider(color = NousColors.Border)

    Text("01 · Botão físico", style = MaterialTheme.typography.titleMedium)
    Text("Pressione, segure e solte; deslize para fora para cancelar.",
        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    NousPhysicalReviewScope(candidate, directionalButton = true) {
        NousButton({ clicks++ }, Modifier.fillMaxWidth().testTag("physical-button"),
            enabled = enabled, style = NousButtonStyle.Secondary) { Text("Salvar") }
    }
    Text("Ações aceitas: $clicks", Modifier.testTag("physical-clicks"),
        color = NousColors.Secondary)
    HorizontalDivider(color = NousColors.Border)

    Text("02 · Interruptor físico", style = MaterialTheme.typography.titleMedium)
    NousPhysicalReviewScope(candidate) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (checked) "Ligado" else "Desligado", Modifier.weight(1f))
            NousSwitch(checked, { checked = it }, Modifier.testTag("physical-switch"), enabled = enabled)
        }
    }
    HorizontalDivider(color = NousColors.Border)

    Text("03 · Slider", style = MaterialTheme.typography.titleMedium)
    NousPhysicalReviewScope(candidate) {
        SpatialPrecisionSlider(slider, { slider = it }, "Intensidade",
            enabled = enabled, modifier = Modifier.fillMaxWidth().testTag("physical-slider"),
            display = { "${(it * 100).roundToInt()}%" })
    }
    HorizontalDivider(color = NousColors.Border)

    Text("04 · Precision Crown", style = MaterialTheme.typography.titleMedium)
    Text("Arraste pela coroa ou ajuste em passos de 5%.",
        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    NousPhysicalReviewScope(candidate) {
        // Dial has no public disabled parameter; keep the contract truthful.
        if (enabled) SpatialPrecisionDial(dial, { dial = it }, 0f..1f, .05f,
            "Precisão", "−", "+", Modifier.fillMaxWidth().testTag("physical-dial"),
            display = { "${(it * 100).roundToInt()}%" })
        else Text("Dial indisponível nesta condição.", color = NousColors.Secondary)
    }
    HorizontalDivider(color = NousColors.Border)

    Text("05 · Spatial Morph Menu", style = MaterialTheme.typography.titleMedium)
    Text("Abra, feche tocando fora e volte a abrir. Teste também junto à borda inferior.",
        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    NousPhysicalReviewScope(candidate) {
        Box(Modifier.align(Alignment.End)) {
            NousButton({ menuOpen = true }, Modifier.testTag("physical-menu"),
                enabled = enabled, style = NousButtonStyle.Secondary) { Text("Ações") }
            NousDropdownMenu(menuOpen, { menuOpen = false }) {
                for (label in listOf("Salvar nota", "Compartilhar", "Mover")) {
                    DropdownMenuItem(text = { Text(label) }, onClick = {
                        action = label
                        menuOpen = false
                    })
                }
            }
        }
    }
    Text("Última ação: $action", Modifier.testTag("physical-menu-result"), color = NousColors.Secondary)
    NousButton({
        menuOpen = false
        clicks = 0
        checked = false
        slider = .5f
        dial = .5f
        action = "Nenhuma"
        enabled = true
    }, Modifier.fillMaxWidth().testTag("physical-reset"), style = NousButtonStyle.Secondary) {
        Text("Reiniciar testes")
    }
    Spacer(Modifier.height(12.dp))
}
