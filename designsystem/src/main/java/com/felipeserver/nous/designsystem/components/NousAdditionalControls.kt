package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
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
    SettingsLine(title, description, modifier,
        titleColor = if (LocalNousSpecimenState.current == "Disabled") NousColors.Secondary else NousColors.Ink,
        trailing = trailing)
}

/** Shared row layout. Interaction belongs to the caller; the trailing drawing is decorative
 * when used by SettingsToggle. Preserve the standalone row's non-interactive contract. */
@Composable
internal fun SettingsLine(title: String, description: String?, modifier: Modifier,
    interaction: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
    titleColor: Color = NousColors.Ink,
    minHeight: Dp = NousSpacing.touchTarget,
    verticalPadding: Dp = 0.dp,
    horizontalSpacing: Dp = NousSpacing.md,
    descriptionSpacing: Dp = 0.dp,
    trailing: @Composable () -> Unit) {
    Row(modifier.fillMaxWidth().heightIn(min = minHeight)
        .then(interaction).padding(vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(descriptionSpacing)) {
            Text(title, style = titleStyle, color = titleColor)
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
                Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){
                    Box(Modifier.size(22.dp).border(1.dp,if(id==selectedId)NousColors.Olive else NousColors.Secondary,CircleShape),
                        contentAlignment=Alignment.Center){
                        if(id==selectedId)Box(Modifier.size(12.dp).background(NousColors.Olive,CircleShape))
                    }
                }
                Spacer(Modifier.width(NousSpacing.md))
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
