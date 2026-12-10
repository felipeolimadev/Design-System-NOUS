package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.spatial.*

/** Sample-only study controls: not new public design-system components or approved tokens. */
private enum class StudyAxis(val label: String, val variants: List<String>) {
    Material("Materiais", listOf("A · Porcelain", "B · Frost", "C · Optical")),
    Geometry("Geometria", listOf("A · Raio 12", "B · Raio 28", "C · Assimétrica")),
    Typography("Tipografia", listOf("A · Serif normal", "B · Sans normal", "C · Sans semibold")),
    Density("Densidade", listOf("A · Espaço 8", "B · Espaço 12", "C · Espaço 20"))
}

@Composable
internal fun P0StudyLab() {
    var axisId by rememberSaveable { mutableStateOf(StudyAxis.Material.name) }
    var variant by rememberSaveable { mutableIntStateOf(0) }
    val axis = StudyAxis.valueOf(axisId)
    Text("Laboratório de fatores", style = MaterialTheme.typography.headlineSmall)
    Text("Amostra controlada: altere um grupo de propriedades por vez.", color = NousColors.Secondary)
    NousSelectField("Fator", StudyAxis.entries.map { it.name to it.label }, axisId, {
        axisId = it
        variant = 0
    })
    NousSelectField("Variante", axis.variants.mapIndexed { i, label -> i.toString() to label },
        variant.toString(), { variant = it.toInt() })
    // Keep the same product/profile and all unrelated properties in the control condition.
    val tag = "p0-factor-${axis.name.lowercase(java.util.Locale.ROOT)}-$variant"
    Box(Modifier.fillMaxWidth().testTag(tag).background(NousColors.Canvas).padding(4.dp)) {
        if (axis == StudyAxis.Material) {
            // Same layer, shape, foreground, scene, and content. Only material changes.
            NousGlassHost(Modifier.fillMaxWidth().height(206.dp), background = {
                Row(Modifier.fillMaxSize()) {
                    listOf(Color.Black, NousColors.Clay, NousColors.OliveSoft, Color.White).forEach { c ->
                        Box(Modifier.weight(1f).fillMaxHeight().background(c))
                    }
                }
            }, content = {
                val material = listOf(SpatialMaterial.Porcelain, SpatialMaterial.Frost, SpatialMaterial.Optical)[variant]
                SpatialSurface(material, SpatialLayer.Navigation,
                    Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 12.dp), NousColors.Canvas) {
                    SpecimenContents(StudyAxis.Material, 0)
                }
            })
        } else {
            val shape = when {
                axis != StudyAxis.Geometry || variant == 0 -> RoundedCornerShape(12.dp)
                variant == 1 -> RoundedCornerShape(28.dp)
                else -> RoundedCornerShape(topStart = 30.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 30.dp)
            }
            Surface(Modifier.fillMaxWidth(), shape = shape, color = NousColors.Surface,
                contentColor = NousColors.Ink, border = androidx.compose.foundation.BorderStroke(1.dp, NousColors.Border)) {
                SpecimenContents(axis, variant)
            }
        }
    }
}

@Composable
private fun SpecimenContents(axis: StudyAxis, variant: Int) {
    val gap = if (axis == StudyAxis.Density) listOf(8, 12, 20)[variant].dp else 12.dp
    val font = if (axis == StudyAxis.Typography && variant != 0) NousFonts.Interface else NousFonts.Editorial
    val weight = if (axis == StudyAxis.Typography && variant == 2) FontWeight.SemiBold else FontWeight.Normal
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = if (axis == StudyAxis.Material) Alignment.CenterHorizontally else Alignment.Start) {
        Text("ESTUDO / 01", style = MaterialTheme.typography.labelSmall)
        Text("A arte de observar", style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = font, fontWeight = weight, fontSize = 24.sp, lineHeight = 30.sp))
        Text("Uma pausa em meio ao ruído.", style = MaterialTheme.typography.bodyMedium)
        NousButton({}, Modifier.heightIn(min = 48.dp)) { Text("Continuar") }
    }
}
