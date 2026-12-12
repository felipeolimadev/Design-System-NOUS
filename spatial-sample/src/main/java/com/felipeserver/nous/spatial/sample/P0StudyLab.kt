package com.felipeserver.nous.spatial.sample

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import kotlin.math.pow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*
import com.felipeserver.nous.designsystem.motion.NousMotion
import com.felipeserver.nous.designsystem.spatial.*

/** Sample-only study controls: not new public design-system components or approved tokens. */
private enum class StudyAxis(val label: String, val variants: List<String>) {
    Material("Materiais", listOf("A · Porcelain", "B · Frost", "C · Optical")),
    Geometry("Geometria", listOf("A · Conteúdo", "B · Painel", "C · Assimétrica", "D · Superelipse contínua")),
    Typography("Tipografia", listOf("A · Editorial mista", "B · Manrope normal", "C · Manrope semibold", "D · Source Serif óptica")),
    Density("Densidade", listOf("A · Espaço 8", "B · Espaço 12", "C · Espaço 20")),
    Interaction("Interação", listOf("A · Imediata", "B · Contínua", "C · Tátil")),
    States("Estados", listOf("A · Padrão", "B · Erro", "C · Desabilitado"))
}

@Composable
internal fun P0StudyLab(initialInteractionVariant: Int? = null) {
    // Debug review can start on a specific factor. Normal gallery is unchanged.
    val initial = initialInteractionVariant?.takeIf { it in 0..2 }
    var axisId by rememberSaveable { mutableStateOf(
        if (initial == null) StudyAxis.Material.name else StudyAxis.Interaction.name
    ) }
    var variant by rememberSaveable { mutableIntStateOf(initial ?: 0) }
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
        } else if (axis == StudyAxis.Interaction) {
            LivingSelectionStudy(variant)
        } else if (axis == StudyAxis.States) {
            FoundationStateSpecimen(variant)
        } else {
            val shape = when {
                axis != StudyAxis.Geometry -> RoundedCornerShape(12.dp)
                variant == 0 -> SpatialGeometry.content
                variant == 1 -> SpatialGeometry.panel
                variant == 2 -> SpatialGeometry.editorial
                else -> ContinuousSuperellipseShape(SpatialGeometry.panel.topStart)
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
    when (axis) {
        StudyAxis.Typography -> EditorialTypographySpecimen(variant)
        StudyAxis.Geometry -> GeometrySpecimen(variant)
        else -> {
            val gap = if (axis == StudyAxis.Density) listOf(8, 12, 20)[variant].dp else 12.dp
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = if (axis == StudyAxis.Material) Alignment.CenterHorizontally else Alignment.Start) {
                Text("ESTUDO / 01", style = MaterialTheme.typography.labelSmall)
                Text("A arte de observar", style = MaterialTheme.typography.headlineMedium)
                Text("Uma pausa em meio ao ruído.", style = MaterialTheme.typography.bodyMedium)
                NousButton({}, Modifier.heightIn(min = 48.dp)) { Text("Continuar") }
            }
        }
    }
}

@Composable
private fun GeometrySpecimen(variant: Int) {
    val labels = listOf("Conteúdo · raio 12dp", "Painel · raio 28dp",
        "Editorial · cantos assimétricos", "Superelipse · expoente 4")
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("P0 / GEOMETRIA SEMÂNTICA", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text(labels[variant], style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
        Box(Modifier.fillMaxWidth().background(NousColors.Muted, SpatialGeometry.content).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().background(NousColors.Surface, SpatialGeometry.content)
                .padding(14.dp).testTag("p0-geometry-inner")) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Conteúdo interno", style = MaterialTheme.typography.titleSmall)
                    Text("Inset de 16dp · raio interno de 12dp",
                        style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
                }
            }
        }
        Text("A forma externa muda; o papel do conteúdo permanece consistente.",
            style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary)
    }
}

/** Sample-only symmetric, convex superellipse corner approximation. */
internal class ContinuousSuperellipseShape(
    private val radius: androidx.compose.foundation.shape.CornerSize,
    private val exponent: Double = 4.0
) : androidx.compose.ui.graphics.Shape {
    @Suppress("UNUSED_PARAMETER")
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val r = radius.toPx(size, density).coerceAtMost(minOf(size.width, size.height) / 2f)
        if (r <= 0f) return androidx.compose.ui.graphics.Outline.Rectangle(
            androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        val power = 2.0 / exponent
        fun sinPower(angle: Double) = kotlin.math.sin(angle).coerceAtLeast(0.0).pow(power).toFloat()
        fun cosPower(angle: Double) = kotlin.math.cos(angle).coerceAtLeast(0.0).pow(power).toFloat()
        val path = androidx.compose.ui.graphics.Path()
        path.moveTo(r, 0f)
        path.lineTo(size.width - r, 0f)
        for (step in 0..48) {
            val angle = Math.PI / 2.0 * step / 48.0
            path.lineTo(size.width - r + r * sinPower(angle), r - r * cosPower(angle))
        }
        path.lineTo(size.width, size.height - r)
        for (step in 0..48) {
            val angle = Math.PI / 2.0 * step / 48.0
            path.lineTo(size.width - r + r * cosPower(angle), size.height - r + r * sinPower(angle))
        }
        path.lineTo(r, size.height)
        for (step in 0..48) {
            val angle = Math.PI / 2.0 * step / 48.0
            path.lineTo(r - r * sinPower(angle), size.height - r + r * cosPower(angle))
        }
        path.lineTo(0f, r)
        for (step in 0..48) {
            val angle = Math.PI / 2.0 * step / 48.0
            path.lineTo(r - r * cosPower(angle), r - r * sinPower(angle))
        }
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

private data class TypographySpecimenRow(
    val id: String,
    val label: String,
    val sample: String,
    val style: TextStyle
)

/** Experiment only: reuse the bundled serif, with explicit optical sizing per role.
 * Leave the library font family, text metrics and weight selection unchanged. */
@OptIn(ExperimentalTextApi::class)
@Composable
private fun opticalEditorialRole(style: TextStyle): TextStyle {
    val family = remember(style.fontSize) {
        FontFamily(listOf(400, 500, 600, 700).map { weight ->
            Font(com.felipeserver.nous.designsystem.R.font.nous_source_serif,
                weight = FontWeight(weight),
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(weight), FontVariation.opticalSizing(style.fontSize)))
        })
    }
    return style.copy(fontFamily = family)
}

@Composable
private fun EditorialTypographySpecimen(variant: Int) {
    val base = NousEditorialTypography
    val sans = base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = NousFonts.Interface),
        displayMedium = base.displayMedium.copy(fontFamily = NousFonts.Interface),
        displaySmall = base.displaySmall.copy(fontFamily = NousFonts.Interface),
        headlineLarge = base.headlineLarge.copy(fontFamily = NousFonts.Interface),
        headlineMedium = base.headlineMedium.copy(fontFamily = NousFonts.Interface),
        headlineSmall = base.headlineSmall.copy(fontFamily = NousFonts.Interface)
    )
    val strong = sans.copy(
        displayLarge = sans.displayLarge.copy(fontWeight = FontWeight.SemiBold),
        displayMedium = sans.displayMedium.copy(fontWeight = FontWeight.SemiBold),
        displaySmall = sans.displaySmall.copy(fontWeight = FontWeight.SemiBold),
        headlineLarge = sans.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
        headlineMedium = sans.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = sans.headlineSmall.copy(fontWeight = FontWeight.SemiBold)
    )
    val optical = if (variant == 3) base.copy(
        displayLarge = opticalEditorialRole(base.displayLarge),
        displayMedium = opticalEditorialRole(base.displayMedium),
        displaySmall = opticalEditorialRole(base.displaySmall),
        headlineLarge = opticalEditorialRole(base.headlineLarge),
        headlineMedium = opticalEditorialRole(base.headlineMedium),
        headlineSmall = opticalEditorialRole(base.headlineSmall)
    ) else base
    val styles = when (variant) { 0 -> base; 1 -> sans; 2 -> strong; else -> optical }
    val variantLabel = listOf("Editorial mista", "Manrope normal", "Manrope semibold", "Source Serif óptica")[variant]
    val rows = listOf(
        TypographySpecimenRow("displayLarge", "DISPLAY LARGE · PT-BR", "Atenção.", styles.displayLarge),
        TypographySpecimenRow("displayMedium", "DISPLAY MEDIUM · PT-BR", "Ideias com espaço.", styles.displayMedium),
        TypographySpecimenRow("displaySmall", "DISPLAY SMALL · PT-BR", "Uma pausa necessária.", styles.displaySmall),
        TypographySpecimenRow("headlineLarge", "HEADLINE LARGE · PT-BR", "Interfaces que respiram.", styles.headlineLarge),
        TypographySpecimenRow("headlineMedium", "HEADLINE MEDIUM · PT-BR", "A arte de observar.", styles.headlineMedium),
        TypographySpecimenRow("headlineSmall", "HEADLINE SMALL · PT-BR", "O detalhe também importa.", styles.headlineSmall),
        TypographySpecimenRow("titleLarge", "TITLE LARGE", "Biblioteca pessoal", styles.titleLarge),
        TypographySpecimenRow("titleMedium", "TITLE MEDIUM", "Leitura em andamento", styles.titleMedium),
        TypographySpecimenRow("titleSmall", "TITLE SMALL", "Última atualização", styles.titleSmall),
        TypographySpecimenRow("bodyLarge", "BODY LARGE · PT-BR", "Uma boa interface organiza a informação sem disputar atenção. A hierarquia tipográfica orienta a leitura e permite que o conteúdo respire.", styles.bodyLarge),
        TypographySpecimenRow("bodyMedium", "BODY MEDIUM · EN", "Good interfaces make complex information easier to scan without turning every element into a headline.", styles.bodyMedium),
        TypographySpecimenRow("bodySmall", "BODY SMALL", "Atualizado há 2 minutos · 12/12/2026", styles.bodySmall),
        TypographySpecimenRow("labelLarge", "LABEL LARGE", "CONTINUAR LENDO", styles.labelLarge),
        TypographySpecimenRow("labelMedium", "LABEL MEDIUM", "PORTUGUÊS · BRASIL", styles.labelMedium),
        TypographySpecimenRow("labelSmall", "LABEL SMALL", "12 DE DEZEMBRO · 2026", styles.labelSmall)
    )
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("P0 / ESCALA EDITORIAL", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text(variantLabel, style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
        rows.forEachIndexed { index, row ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(row.label, style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
                Text(row.sample, style = row.style, color = NousColors.Ink,
                    modifier = Modifier.testTag("p0-type-role-${row.id}"))
            }
            if (index == 5 || index == 8 || index == 11) HorizontalDivider(color = NousColors.Border)
        }
        HorizontalDivider(color = NousColors.Border)
        Text("DADOS / MONO", style = MaterialTheme.typography.labelSmall, color = NousColors.Secondary)
        Text("R$ 1.234,56 · ISO 100 · 1/250 s · EV −0,3 · 4,2 GB · 62%",
            style = styles.bodySmall.copy(fontFamily = NousFonts.Technical),
            color = NousColors.Ink, modifier = Modifier.testTag("p0-type-role-numerals"))
    }
}

/** Neutral P0 fixture: one field and one action on the same opaque content plane.
 * The caller owns text; changing the specimen state must not reset it.
 * No colors, shapes, interaction behavior or API are reimplemented here. */
@Composable
private fun FoundationStateSpecimen(variant: Int) {
    var value by rememberSaveable { mutableStateOf("Amostra") }
    var actions by rememberSaveable { mutableIntStateOf(0) }
    val enabled = variant != 2
    val error = variant == 1
    SpatialSurface(SpatialMaterial.Porcelain, SpatialLayer.Content, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Entrada e ação", style = MaterialTheme.typography.titleMedium)
            NousTextField(value, { value = it }, "Nome",
                Modifier.fillMaxWidth().testTag("p0-state-field"),
                enabled = enabled, isError = error,
                supportingText = when {
                    error -> "Revise o valor informado."
                    !enabled -> "Edição indisponível."
                    else -> "Informe um valor."
                })
            NousButton({ actions++ }, Modifier.testTag("p0-state-action"),
                enabled = enabled && !error) { Text("Confirmar") }
            Text("Confirmações: $actions", style = MaterialTheme.typography.bodySmall,
                color = NousColors.Secondary, modifier = Modifier.testTag("p0-state-count"))
        }
    }
}

/** Isolated P0 comparison, opaque by design. No shared API or real optical
 * refraction is introduced. Only indicator motion/press differs by variant. */
@Composable
private fun LivingSelectionStudy(variant: Int) {
    val choices = listOf("all" to "Todos", "read" to "Lidos", "saved" to "Salvos")
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val sources = remember { List(choices.size) { MutableInteractionSource() } }
    val shape = SpatialGeometry.capsule
    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Seleção por tarefa", style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = maxWidth < 260.dp || LocalDensity.current.fontScale > 1.3f
            if (stacked) {
                Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    choices.forEachIndexed { index, (id, label) ->
                        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .background(NousColors.Surface, shape)
                            .selectable(selected = selected == index, interactionSource = sources[index],
                                indication = null, role = Role.RadioButton, onClick = { selected = index })
                            .testTag("p0-living-choice-$id"), contentAlignment = Alignment.CenterStart) {
                            ContactStudyFace(selected == index, variant, sources[index], Modifier.matchParentSize())
                            Text(if (selected == index) "✓ $label" else label,
                                Modifier.padding(8.dp), color = NousColors.Ink)
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxWidth().background(NousColors.Muted, shape)) {
                    Row(Modifier.fillMaxWidth().selectableGroup()) {
                        choices.forEachIndexed { index, (id, label) ->
                            Box(Modifier.weight(1f).heightIn(min = 48.dp)
                                .selectable(selected = selected == index, interactionSource = sources[index],
                                    indication = null, role = Role.RadioButton,
                                    onClick = { selected = index })
                                .testTag("p0-living-choice-$id").padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center) {
                                ContactStudyFace(selected == index, variant, sources[index],
                                    Modifier.matchParentSize().padding(vertical = 4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(16.dp)) {
                                        if (selected == index) Icon(
                                            com.felipeserver.nous.designsystem.iconography.NousSymbols.Check,
                                            null, Modifier.fillMaxSize(), tint = NousColors.Olive)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    // Rasterize only the label into a local layer. Selection and
                                    // contact repaint the face below it without blending onto glyphs.
                                    Text(
                                        label,
                                        Modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
                                        color = NousColors.Ink,
                                        style = MaterialTheme.typography.labelLarge,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                    // Reserve the same optical space after the text as before it.
                                    // The check belongs to the selected cell, not to the label's center.
                                    Spacer(Modifier.width(4.dp))
                                    Box(Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Text("Indicador opaco · estado e rótulos preservados", color = NousColors.Secondary,
            style = MaterialTheme.typography.bodySmall)
    }
}


private val StudyPressEasing = CubicBezierEasing(.20f, 0f, 0f, 1f)

@Composable
private fun ContactStudyFace(selected: Boolean, variant: Int,
    source: MutableInteractionSource, modifier: Modifier) {
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val reduced = LocalReduceMotion.current
    val roles = LocalSpatialRoleProfile.current
    val contact = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = when {
            variant == 0 || reduced -> snap()
            pressed -> tween(90, easing = StudyPressEasing)
            else -> spring(dampingRatio = 1f, stiffness = 900f)
        },
        label = "NOUS study contact",
    )
    val selection = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (variant == 0 || reduced) snap()
            else tween(roles.duration(SpatialMotionPhase.Transition), easing = NousMotion.easing),
        label = "NOUS study selection",
    )
    val pigment = NousColors.OliveSoft
    val ink = NousColors.Ink
    val shape = SpatialGeometry.capsule
    Canvas(modifier.then(if (focused) Modifier.border(2.dp, NousColors.Secondary, shape) else Modifier)) {
        val depth = contact.value
        val inset = if (variant == 2 && !reduced) 1.dp.toPx() * depth else 0f
        val width = (size.width * (.82f + .18f * selection.value) - inset * 2).coerceAtLeast(0f)
        val height = (size.height - inset * 2).coerceAtLeast(0f)
        if (width > 0f && height > 0f) {
            val position = Offset((size.width - width) / 2, (size.height - height) / 2)
            val face = Size(width, height)
            val corner = CornerRadius(minOf(width, height) / 2f)
            if (selected) drawRoundRect(pigment, position, face, corner)
            if (depth > 0f) {
                val strength = if (variant == 2) .10f else .05f
                drawRoundRect(ink.copy(alpha = depth * strength), position, face, corner)
            }
        }
    }
}
