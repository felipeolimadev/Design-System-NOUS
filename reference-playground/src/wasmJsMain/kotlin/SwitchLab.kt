import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.patterns.NousSettingsSwitch
import com.felipeserver.nous.designsystem.spatial.*
import kotlinx.browser.document
import kotlinx.browser.window

internal val switchLabVariants = setOf("NousSwitch", "NousSettingsSwitch", "SpatialTactileSwitch")
private const val storageKey = "nous-g32-switch-lab"

// Expose actual laid-out bounds only for real pointer-event browser QA.
// No DOM element simulates the Compose controls or changes their state.
private fun Modifier.probe(name: String) = onGloballyPositioned { coordinates ->
    val position = coordinates.positionInRoot()
    document.documentElement?.setAttribute("data-nous-g32-$name",
        listOf(position.x, position.y, coordinates.size.width, coordinates.size.height).joinToString(","))
}

@Composable
internal fun SwitchLab(component: String, dark: Boolean, systemReducedMotion: Boolean) {
    val initial = remember {
        runCatching { window.sessionStorage.getItem(storageKey) }.getOrNull()?.split(",").orEmpty()
    }
    var checked by remember { mutableStateOf(initial.getOrNull(0) == "true") }
    var enabled by remember { mutableStateOf(initial.getOrNull(1) != "false") }
    var rtl by remember { mutableStateOf(initial.getOrNull(2) == "true") }
    var reduced by remember { mutableStateOf(initial.getOrNull(3) == "true") }
    // Read the snapshot in composition, not inside SideEffect. Otherwise a
    // child scope may recompose without invalidating this scope, leaving
    // persisted state and browser diagnostics stale even as the UI updates.
    val state = listOf(checked, enabled, rtl, reduced).joinToString(",")
    val effectiveReduced = reduced || systemReducedMotion
    val accessibleStatus = "Notificações: " + (if (checked) "ligado" else "desligado") +
        ", " + (if (enabled) "habilitado" else "desabilitado") +
        ". Direção " + (if (rtl) "RTL" else "LTR") +
        ". Movimento " + (if (effectiveReduced) "reduzido" else "normal") + "."
    SideEffect {
        runCatching { window.sessionStorage.setItem(storageKey, state) }
        document.documentElement?.setAttribute("data-nous-g32-state", state)
        document.documentElement?.setAttribute("data-nous-g32-variant", component)
        document.documentElement?.setAttribute("data-nous-g32-motion-effective", effectiveReduced.toString())
        document.getElementById("g32-status")?.let { region ->
            region.removeAttribute("hidden")
            if (region.textContent != accessibleStatus) region.textContent = accessibleStatus
        }
    }
    OrganicSpatialTheme(NousProductProfile.Editorial, darkTheme = dark, reduceTransparency = true, reduceMotion = effectiveReduced) {
        CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Column(Modifier.fillMaxSize().background(NousColors.Surface).verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().background(NousColors.Canvas, NousShapes.card).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferência", style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
                    when (component) {
                        "NousSwitch" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NousSwitch(checked, { checked = it }, Modifier.probe("specimen").semantics {
                                contentDescription = "Notificações"
                            }, enabled = enabled)
                            Text("Notificações")
                        }
                        "NousSettingsSwitch" -> NousSettingsSwitch("Notificações", "Receber avisos", checked, { checked = it },
                            Modifier.fillMaxWidth().probe("specimen"), enabled = enabled)
                        else -> SpatialTactileSwitch("Notificações", "Receber avisos", checked, { checked = it },
                            Modifier.fillMaxWidth().probe("specimen"), enabled = enabled)
                    }
                    Text("Estado: " + (if (checked) "ligado" else "desligado") + " · " + (if (enabled) "habilitado" else "desabilitado"),
                        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
                }
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ajustar exemplo", style = MaterialTheme.typography.titleMedium)
                    NousSettingsSwitch("Valor ligado", null, checked, { checked = it }, Modifier.probe("value"))
                    NousSettingsSwitch("Controle habilitado", null, enabled, { enabled = it }, Modifier.probe("enabled"))
                    NousSettingsSwitch("Direção RTL", null, rtl, { rtl = it }, Modifier.probe("rtl"))
                    NousSettingsSwitch("Reduzir movimento", if (systemReducedMotion) "Preferência do sistema ativa" else null,
                        effectiveReduced, { reduced = it }, Modifier.probe("motion"), enabled = !systemReducedMotion)
                    NousButton({ checked = false; enabled = true; rtl = false; reduced = false },
                        Modifier.fillMaxWidth().probe("reset"), style = NousButtonStyle.Secondary) { Text("Restaurar exemplo") }
                    Text("Estado controlado pelo chamador. Retorno háptico não disponível no navegador.",
                        color = NousColors.Secondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
