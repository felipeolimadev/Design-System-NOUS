package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.ThemeChoice
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.glass.GlassIcon
import com.nous.designsystem.ui.theme.ClearType

/** Native, catalogue-owned choices. Keep library settings and consumer themes unchanged. */
@Composable
private fun <T> CatalogChoices(
    title: String,
    selected: T,
    options: List<Triple<T, String, String>>,
    onPick: (T) -> Unit,
) {
    val p = catalogEditorialPalette()
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = ClearType.Eyebrow, color = p.secondary)
        Column(Modifier.fillMaxWidth().clip(shape).background(p.panel)
            .border(1.dp, p.line, shape).selectableGroup().padding(4.dp)) {
            options.forEach { (value, name, detail) ->
                val active = selected == value
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (active) p.accent.copy(alpha = .12f) else Color.Transparent)
                        .selectable(selected = active, role = Role.RadioButton, onClick = { onPick(value) })
                        .heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(name, style = ClearType.BodyStrong, color = p.ink)
                        Text(detail, style = ClearType.Caption, color = p.secondary)
                    }
                    if (active) GlassIcon(LucideIcons.Check, null, Modifier.size(20.dp), tint = p.accent)
                    else Box(Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
internal fun CatalogStyleChoices(
    appearance: CatalogAppearance,
    onThemeChange: (ThemeChoice) -> Unit,
    onCleanChange: (Boolean) -> Unit,
    onBackdropChange: (CatalogBackdrop) -> Unit,
) {
    CatalogChoices("Theme", appearance.theme, listOf(
        Triple(ThemeChoice.System, "Auto", "Follow the Android theme"),
        Triple(ThemeChoice.Light, "Light", "Warm paper and mineral ink"),
        Triple(ThemeChoice.Dark, "Dark", "Graphite and soft light"),
    ), onThemeChange)
    CatalogChoices("Surface material", appearance.clean, listOf(
        Triple(false, "Liquid Glass", "Optical depth and translucent controls"),
        Triple(true, "Clean", "Solid surfaces and reduced optical effects"),
    ), onCleanChange)
    CatalogChoices("Catalogue backdrop", appearance.backdrop, listOf(
        Triple(CatalogBackdrop.Editorial, "Editorial", "Quiet paper or graphite"),
        Triple(CatalogBackdrop.Optical, "Optical test", "Fixed geometric light field for refraction"),
    ), onBackdropChange)
}
