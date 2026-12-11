package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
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
                val tint = if (selected) MaterialTheme.colorScheme.onPrimary else NousColors.Ink
                Column(Modifier.weight(1f).heightIn(min = NousSpacing.touchTarget)
                    .selectable(selected = selected, onClick = { onSelect(item.id) }, role = Role.Tab)
                    .background(if(selected) NousColors.Olive else Color.Transparent,NousShapes.control)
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
    Row(modifier.fillMaxWidth().selectableGroup().background(NousColors.Muted,NousShapes.control).padding(3.dp),
        horizontalArrangement=Arrangement.spacedBy(3.dp)) {
        labels.forEachIndexed { index,label ->
            val selected=index==selectedIndex
            val fill by animateColorAsState(if(selected)NousColors.Olive else Color.Transparent,label="NOUS tab selection")
            Box(Modifier.weight(1f).heightIn(min=48.dp).background(fill,NousShapes.control)
                .selectable(selected,role=Role.Tab,onClick={onSelect(index)}).padding(horizontal=8.dp),
                contentAlignment=Alignment.Center){
                Text(label,color=if(selected)MaterialTheme.colorScheme.onPrimary else NousColors.Ink,
                    style=MaterialTheme.typography.labelLarge,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
    }
}
