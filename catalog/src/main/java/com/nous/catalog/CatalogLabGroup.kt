package com.nous.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import com.nous.designsystem.ui.desk.SettingRow
import com.nous.designsystem.ui.desk.SettingsPanel
import com.nous.designsystem.ui.desk.SettingsSection
import com.nous.designsystem.ui.theme.clear

/** Catalogue navigation only. Lab rendering and intent entry points remain unchanged. */
internal data class CatalogLabEntry(val label: String, val detail: String, val open: () -> Unit)

@Composable
internal fun CatalogLabGroup(title: String, icon: ImageVector, entries: List<CatalogLabEntry>) {
    val iconTile = if (clear.dark) Color(0xFF364F63) else Color(0xFF45586A)
    SettingsSection(title)
    SettingsPanel {
        entries.forEachIndexed { index, entry ->
            SettingRow(icon, iconTile, entry.label, entry.open,
                value = entry.detail, chevron = true, first = index == 0)
        }
    }
}
