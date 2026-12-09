package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*

@Composable
fun NousFloatingActionGroup(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    NousGlassSurface(modifier, NousMaterial.Regular) {
        Row(Modifier.padding(NousSpacing.xs), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

@Composable
fun NousSettingsRow(title: String, modifier: Modifier = Modifier, description: String? = null,
                    trailing: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = NousColors.Secondary) }
        }
        trailing()
    }
}

@Composable
fun NousRadioGroup(options: List<Pair<String, String>>, selectedId: String?, onSelect: (String) -> Unit,
                   modifier: Modifier = Modifier) {
    Column(modifier.selectableGroup()) {
        options.forEach { (id, label) ->
            Row(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
                .selectable(id == selectedId, onClick = { onSelect(id) }, role = Role.RadioButton),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = id == selectedId, onClick = null)
                Spacer(Modifier.width(NousSpacing.md))
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
