package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*

@Immutable
data class NousDestination(val id: String, val label: String, val icon: ImageVector)
@Immutable
data class NousToolbarAction(val label: String, val icon: ImageVector, val enabled: Boolean = true)

/** Caller owns navigation state; compact mode still announces each label. */
@Composable
fun NousNavigationBar(destinations: List<NousDestination>, selectedId: String, onSelect: (String) -> Unit,
                      modifier: Modifier = Modifier, compact: Boolean = false) {
    NousGlassSurface(modifier, NousMaterial.Regular) {
        Row(Modifier.selectableGroup().padding(horizontal = NousSpacing.sm, vertical = NousSpacing.xs),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            destinations.forEach { item ->
                val selected = item.id == selectedId
                val tint = if (selected) NousColors.Olive else NousColors.Secondary
                Column(Modifier.weight(1f).heightIn(min = NousSpacing.touchTarget)
                    .selectable(selected = selected, onClick = { onSelect(item.id) }, role = Role.Tab)
                    .padding(NousSpacing.xs), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Icon(item.icon, contentDescription = if (compact) item.label else null, tint = tint, modifier = Modifier.size(22.dp))
                    if (!compact) Text(item.label, color = tint, style = MaterialTheme.typography.labelSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
@Composable
fun NousToolbar(actions: List<NousToolbarAction>, onAction: (Int) -> Unit, modifier: Modifier = Modifier) {
    NousGlassSurface(modifier, NousMaterial.Regular) {
        Row(Modifier.padding(horizontal = NousSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
            actions.forEachIndexed { index, action ->
                NousIconButton(action.icon, action.label, { onAction(index) }, enabled = action.enabled)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousTabBar(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    require(labels.isNotEmpty() && selectedIndex in labels.indices)
    PrimaryTabRow(selectedTabIndex = selectedIndex, modifier = modifier) {
        labels.forEachIndexed { index, label ->
            Tab(selected = index == selectedIndex, onClick = { onSelect(index) }, text = { Text(label) })
        }
    }
}
