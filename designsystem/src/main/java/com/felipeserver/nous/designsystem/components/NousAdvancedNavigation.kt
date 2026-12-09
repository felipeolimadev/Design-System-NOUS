package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import com.felipeserver.nous.designsystem.foundation.*

@Immutable
data class NousAction(val id: String, val label: String, val icon: ImageVector, val enabled: Boolean = true)

@Composable
fun NousActionToolbar(actions: List<NousAction>, onAction: (String) -> Unit,
    overflowLabel: String, modifier: Modifier = Modifier, maxVisible: Int = 4) {
    require(maxVisible >= 1 && actions.map { it.id }.distinct().size == actions.size)
    var open by remember { mutableStateOf(false) }
    NousFloatingActionGroup(modifier) {
        actions.take(maxVisible).forEach { action ->
            key(action.id) { NousIconButton(action.icon, action.label, { onAction(action.id) }, enabled = action.enabled) }
        }
        if (actions.size > maxVisible) {
            Box {
                NousButton({ open = true }, style = NousButtonStyle.Text) { Text(overflowLabel) }
                NousDropdownMenu(open, { open = false }) {
                    actions.drop(maxVisible).forEach { action ->
                        DropdownMenuItem(text = { Text(action.label) }, enabled = action.enabled,
                            onClick = { open = false; onAction(action.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun NousFloatingTopBar(title: String, modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {}, trailing: @Composable RowScope.() -> Unit = {}) {
    NousFloatingActionGroup(modifier.fillMaxWidth()) {
        leading()
        Text(title, Modifier.weight(1f).padding(horizontal = NousSpacing.sm), style = MaterialTheme.typography.titleMedium)
        trailing()
    }
}

@Composable
fun NousSplitToolbar(modifier: Modifier = Modifier, primary: @Composable () -> Unit,
    secondary: @Composable RowScope.() -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
        NousFloatingActionGroup(Modifier.weight(1f), secondary)
        primary()
    }
}

@Composable
fun NousSegmentedControl(options: List<Pair<String, String>>, selectedId: String, onSelect: (String) -> Unit,
    modifier: Modifier = Modifier) {
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
        options.forEach { (id, label) ->
            key(id) {
                NousOptionSurface(selectedId == id, { onSelect(id) }, Modifier.fillMaxWidth()) {
                    Text(label)
                }
            }
        }
    }
}

@Composable
fun NousAdaptiveNavigation(destinations: List<NousDestination>, selectedId: String, onSelect: (String) -> Unit,
    modifier: Modifier = Modifier, vertical: Boolean = false) {
    if (vertical) {
        NavigationRail(modifier, containerColor = NousColors.Surface) {
            destinations.forEach { item ->
                key(item.id) {
                    NavigationRailItem(selected = selectedId == item.id, onClick = { onSelect(item.id) },
                        icon = { Icon(item.icon, null) }, label = { Text(item.label) })
                }
            }
        }
    } else {
        // Flow allows full labels at larger font scales instead of forcing ellipsis.
        Column(modifier.selectableGroup()) {
            destinations.forEach { item ->
                key(item.id) {
                    Row(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
                        .selectable(selectedId == item.id, onClick = { onSelect(item.id) }, role = Role.Tab)
                        .padding(NousSpacing.sm), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                        Icon(item.icon, null, tint = if (selectedId == item.id) NousColors.Olive else NousColors.Secondary)
                        Text(item.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun NousCommandPalette(query: String, onQueryChange: (String) -> Unit, commands: List<NousAction>,
    onAction: (String) -> Unit, searchLabel: String, clearLabel: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
        NousSearchBar(query, onQueryChange, searchLabel, clearLabel)
        commands.filter { it.label.contains(query, ignoreCase = true) }.forEach { action ->
            key(action.id) {
                NousButton({ onAction(action.id) }, Modifier.fillMaxWidth(), action.enabled, NousButtonStyle.Text) {
                    Icon(action.icon, null)
                    Spacer(Modifier.width(NousSpacing.sm))
                    Text(action.label)
                }
            }
        }
    }
}
