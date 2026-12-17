package com.nous.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.foundation.NousMaterial
import com.nous.designsystem.ui.foundation.nousMaterial
import com.nous.designsystem.ui.glass.GlassIcon
import com.nous.designsystem.ui.glass.pressable
import com.nous.designsystem.ui.theme.ClearType
import com.nous.designsystem.ui.theme.clear

/** Catalog-only identity; does not change the Artefact defaults or any product theme. */
internal data class CatalogEditorialPalette(
    val ground: Color, val light: Color, val shade: Color, val panel: Color,
    val ink: Color, val secondary: Color, val accent: Color, val line: Color,
    val tabAccent: Color,
)

@Composable
internal fun catalogEditorialPalette(): CatalogEditorialPalette =
    if (clear.dark) CatalogEditorialPalette(
        Color(0xFF1B2228), Color(0xFF303B43), Color(0xFF171D22), Color(0xFF252E35),
        Color(0xFFEAF0F1), Color(0xFFB3BFC5), Color(0xFFA8C5D2), Color(0xFF3C4951),
        Color(0xFFA8C5D2),
    ) else CatalogEditorialPalette(
        Color(0xFFF0EEE9), Color(0xFFF9F7F1), Color(0xFFDCE3E7), Color(0xFFFAF9F6),
        Color(0xFF233039), Color(0xFF4D5C65), Color(0xFF3D6577), Color(0xFFD7DDE0),
        Color(0xFFB6C9D2),
    )

/** A quiet static light field, recorded by the original GlassStage. */
@Composable
internal fun CatalogEditorialBackdrop() {
    val p = catalogEditorialPalette()
    val optical = LocalCatalogAppearance.current.backdrop == CatalogBackdrop.Optical
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
        0f to p.light, .42f to p.ground, 1f to p.shade
    ))) {
        if (optical) Canvas(Modifier.fillMaxSize()) {
            // Static field: fixed geometry, no animation or per-frame shader policy.
            // Keep the header quiet, and expose edges to controls over the lower field.
            val w = size.width
            val h = size.height
            drawCircle(p.accent.copy(alpha = .16f), radius = w * .60f,
                center = Offset(w * .95f, h * .42f))
            drawCircle(p.secondary.copy(alpha = .15f), radius = w * .43f,
                center = Offset(w * .10f, h * .67f))
            drawRect(p.accent.copy(alpha = .12f),
                topLeft = Offset(w * .12f, h * .78f),
                size = Size(w * .76f, h * .11f))
            for (i in 0..5) {
                val x = w * (.19f + .12f * i)
                drawLine(p.accent.copy(alpha = .22f), Offset(x,h*.78f),
                    Offset(x,h*.89f), strokeWidth = 2.dp.toPx())
            }
        }
    }
}

/** Catalogue navigation only. Lab rendering and intent entry points remain unchanged. */
internal data class CatalogLabEntry(
    val label: String, val detail: String, val refined: Boolean = false, val open: () -> Unit,
)

@Composable
internal fun CatalogRefinementMark() {
    val p = catalogEditorialPalette()
    Row(verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        GlassIcon(LucideIcons.Check, null, Modifier.size(14.dp), tint = p.accent)
        Text("Refined", color = p.accent, style = ClearType.Label)
    }
}

@Composable
internal fun CatalogAllSpecimenHeading(id: String) {
    val p = catalogEditorialPalette()
    val item = catalogSpecimens.first { it.id == id }
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(item.title, color = p.ink, style = ClearType.Title)
        if (catalogRefined(id)) CatalogRefinementMark()
    }
}

@Composable
internal fun CatalogLabGroup(title: String, icon: ImageVector, entries: List<CatalogLabEntry>, count: Int = entries.size) {
    val p = catalogEditorialPalette()
    val shape = RoundedCornerShape(22.dp)
    val ordinalStyle = ClearType.Label.copy(fontFeatureSettings = "tnum")
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Measure actual scaled glyphs rather than assuming a fixed two-digit width.
    val ordinalWidth = with(density) {
        (entries.indices.maxOfOrNull { index ->
            measurer.measure(
                text = (index + 1).toString().padStart(2, '0'),
                style = ordinalStyle, softWrap = false, maxLines = 1,
            ).size.width
        } ?: 0).toDp().plus(1.dp).coerceAtLeast(25.dp)
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            GlassIcon(icon, null, Modifier.size(20.dp), tint = p.accent)
            Text(title, style = ClearType.Title, color = p.ink, modifier = Modifier.weight(1f))
            Text(count.toString().padStart(2, '0'), style = ClearType.Label,
                color = p.secondary)
        }
        // Editorial content is solid by intent. Reserve the optical layer
        // for the navigation above; no per-row blur or redundant glass.
        Column(Modifier.fillMaxWidth()
            .nousMaterial(NousMaterial.Editorial, shape, solidSurface = p.panel)
            .border(1.dp, p.line, shape)
            .padding(vertical = 4.dp)) {
            entries.forEachIndexed { index, entry ->
                if (index > 0) Box(Modifier.fillMaxWidth().padding(start = ordinalWidth + 29.dp, end = 16.dp)
                    .height(1.dp).background(p.line))
                Row(Modifier.fillMaxWidth().pressable(entry.open)
                    .heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text((index + 1).toString().padStart(2, '0'), color = p.accent,
                        style = ordinalStyle, maxLines = 1, softWrap = false,
                        modifier = Modifier.width(ordinalWidth))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(entry.label, color = p.ink, style = ClearType.Body.copy(
                            fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp))
                        Text(entry.detail, color = p.secondary, style = ClearType.Label.copy(
                            fontWeight = FontWeight.Normal, lineHeight = 17.sp))
                        if (entry.refined) CatalogRefinementMark()
                    }
                    GlassIcon(LucideIcons.ChevronRight, null, Modifier.size(17.dp), tint = p.secondary)
                }
            }
        }
    }
}


/** Content-first section: solid editorial panel or an open optical specimen.
 * The hierarchy is catalogue-specific; the real components stay in the slots.
 */
@Composable
internal fun CatalogSpecimen(
    index: String,
    title: String,
    detail: String,
    solid: Boolean = true,
    refined: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = catalogEditorialPalette()
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(index, color = p.accent, style = ClearType.Label.copy(fontFeatureSettings = "tnum"))
            Text(title, color = p.ink, style = ClearType.Title, modifier = Modifier.weight(1f))
        }
        if (refined) CatalogRefinementMark()
        Text(detail, color = p.secondary, style = ClearType.Label)
        Column(Modifier.fillMaxWidth().then(
            if (solid) Modifier.nousMaterial(NousMaterial.Editorial, shape, solidSurface = p.panel)
                .border(1.dp, p.line, shape).padding(vertical = 6.dp)
            else Modifier),
            verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}
