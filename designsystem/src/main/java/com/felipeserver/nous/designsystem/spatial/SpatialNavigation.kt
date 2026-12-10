package com.felipeserver.nous.designsystem.spatial

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.motion.*

/** Independently surfaced groups. Caller controls all destinations and actions. */
@Composable
fun SpatialSplitBar(actions: List<NousAction>, onAction: (String) -> Unit, overflowLabel: String,
    modifier: Modifier = Modifier, leading: NousAction? = null, contextLabel: String? = null) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) SpatialSurface(SpatialMaterial.Frost, SpatialLayer.Navigation,
            estimatedBackdrop = NousColors.Canvas) {
            NousIconButton(leading.icon, leading.label, { onAction(leading.id) }, enabled = leading.enabled)
        }
        if (contextLabel != null) Text(contextLabel, Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium, color = NousColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        else Spacer(Modifier.weight(1f))
        if (actions.isNotEmpty()) Box(Modifier.widthIn(max = 160.dp)) {
            NousActionToolbar(actions, onAction, overflowLabel, maxVisible = 2)
        }
    }
}
@Composable
fun SpatialDock(destinations: List<NousDestination>, selectedId: String, onSelect: (String) -> Unit,
    moreLabel: String, modifier: Modifier = Modifier, compact: Boolean = false, vertical: Boolean = false) {
    require(destinations.map { it.id }.distinct().size == destinations.size)
    var overflow by remember { mutableStateOf(false) }
    BoxWithConstraints(modifier) {
        val narrow = LocalDensity.current.fontScale > 1.3f || maxWidth < 300.dp
        val cap = ((maxWidth - 16.dp) / 48.dp).toInt().coerceAtLeast(1)
        val count = if (compact) 1 else minOf(4, cap).let { if (destinations.size > it) (it - 1).coerceAtLeast(0) else it }
        val shown = if (compact) destinations.filter { it.id == selectedId }.take(1) else destinations.take(count)
        val rest = destinations.filter { d -> shown.none { it.id == d.id } }
        if (vertical) {
            NousAdaptiveNavigation(destinations, selectedId, onSelect, vertical = true)
        } else SpatialSurface(SpatialMaterial.Frost, SpatialLayer.Navigation, estimatedBackdrop = NousColors.Canvas) {
            Row(Modifier.selectableGroup().padding(4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                shown.forEach { item ->
                    key(item.id) {
                        val selected = item.id == selectedId
                        Surface(shape = SpatialGeometry.capsule,
                            color = if (selected) NousColors.OliveSoft else androidx.compose.ui.graphics.Color.Transparent,
                            contentColor = NousColors.Ink) {
                            Row(Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp)
                                .selectable(selected, role = Role.Tab, onClick = { onSelect(item.id) })
                                .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(item.icon, contentDescription = item.label, tint = NousColors.Ink)
                                if (selected && !compact && !narrow && shown.size <= 2) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(item.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                if (rest.isNotEmpty()) Box {
                    NousIconButton(NousIcons.More, moreLabel, { overflow = true })
                    NousDropdownMenu(overflow, { overflow = false }) {
                        rest.forEach { item ->
                            DropdownMenuItem(text = { Text(item.label) }, onClick = { overflow = false; onSelect(item.id) })
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SpatialMorphMenu(expanded: Boolean, onExpandedChange: (Boolean) -> Unit,
    label: String, closeLabel: String, actions: List<NousAction>, onAction: (String) -> Unit,
    modifier: Modifier = Modifier) {
    val haptic = rememberNousHaptics()
    val reduced = LocalReduceMotion.current
    val art = LocalSpatialArtProfile.current
    val radius by animateDpAsState(
        targetValue = if (expanded) art.panelRadius.dp else 32.dp,
        animationSpec = NousMotion.standard(), label = "Spatial menu corner")
    val anim = if (reduced) Modifier else Modifier.animateContentSize(nousMotionSpec(NousMotionRole.Expand), alignment = Alignment.TopStart)
    // The outer slot can fill the parent; the visible surface does not.
    // Collapsed and expanded content share the same leading anchor.
    Box(modifier, contentAlignment = Alignment.TopStart) {
        Surface(
            modifier = anim.then(if (expanded) Modifier.fillMaxWidth() else Modifier.wrapContentWidth()),
            shape = RoundedCornerShape(radius),
            color = NousColors.Surface, contentColor = NousColors.Ink,
            border = BorderStroke(1.dp, NousColors.Border),
            shadowElevation = if (expanded) 4.dp else 2.dp
        ) {
            if (!expanded) {
                Row(Modifier.heightIn(min = 48.dp)
                    .clickable(role = Role.Button) {
                        haptic(NousHaptic.Selection); onExpandedChange(true)
                    }.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(NousIcons.Add, null, tint = NousColors.Olive)
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                        NousIconButton(NousIcons.Close, closeLabel, { onExpandedChange(false) })
                    }
                    actions.forEach { action -> key(action.id) {
                        NousButton({ onExpandedChange(false); onAction(action.id) },
                            Modifier.fillMaxWidth(), action.enabled, NousButtonStyle.Text) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(action.icon, null); Text(action.label)
                            }
                        }
                    } }
                }
            }
        }
    }
}
@Composable
fun SpatialContextCapsule(selectionLabel: String, clearLabel: String, onClear: () -> Unit,
    actions: List<NousAction>, onAction: (String) -> Unit, moreLabel: String, modifier: Modifier = Modifier) {
    SpatialSurface(SpatialMaterial.Frost, SpatialLayer.Contextual, modifier, NousColors.Canvas) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            NousIconButton(NousIcons.Close, clearLabel, onClear)
            Text(selectionLabel, Modifier.weight(1f).padding(horizontal = 4.dp), maxLines = 1,
                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
            Box(Modifier.widthIn(max = 144.dp)) { NousActionToolbar(actions, onAction, moreLabel, maxVisible = 2) }
        }
    }
}
