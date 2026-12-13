package com.felipeserver.nous.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.felipeserver.nous.designsystem.iconography.NousIcons
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.motion.NousMotion
import kotlin.math.abs

@Immutable
data class NousAction(val id: String, val label: String, val icon: ImageVector, val enabled: Boolean = true)

@Composable
fun NousActionToolbar(actions: List<NousAction>, onAction: (String) -> Unit,
    overflowLabel: String, modifier: Modifier = Modifier, maxVisible: Int = 4) {
    require(maxVisible >= 1 && actions.map { it.id }.distinct().size == actions.size)
    var open by remember { mutableStateOf(false) }
    BoxWithConstraints(modifier) {
        val capacity = ((maxWidth - NousSpacing.sm) / NousSpacing.touchTarget).toInt().coerceAtLeast(1)
        val visible = if (actions.size <= minOf(maxVisible, capacity)) actions.size
            else minOf(maxVisible, (capacity - 1).coerceAtLeast(0))
        NousFloatingActionGroup {
            actions.take(visible).forEach { action ->
                key(action.id) { NousIconButton(action.icon, action.label, { onAction(action.id) }, enabled = action.enabled) }
            }
            if (actions.size > visible) {
                Box {
                    NousIconButton(NousIcons.More, overflowLabel, { open = true })
                    NousDropdownMenu(open, { open = false }) {
                        actions.drop(visible).forEach { action ->
                            DropdownMenuItem(text = { Text(action.label) }, enabled = action.enabled,
                                onClick = { open = false; onAction(action.id) })
                        }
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
    require(options.map { it.first }.distinct().size == options.size)
    BoxWithConstraints(modifier) {
        val compact = LocalDensity.current.fontScale > 1.3f || options.size > 4 ||
            maxWidth < 88.dp * options.size
        val rail = Modifier.fillMaxWidth().selectableGroup()
            .background(NousColors.Muted, NousShapes.control).padding(NousSpacing.xs)
        if (compact) {
            Column(rail) {
                options.forEach { (id, label) ->
                    key(id) { NousSegmentOption(label, selectedId == id, { onSelect(id) }, Modifier.fillMaxWidth()) }
                }
            }
        } else {
            HorizontalSegmentedControl(options, selectedId, onSelect, rail)
        }
    }
}

@Composable
private fun HorizontalSegmentedControl(
    options: List<Pair<String, String>>, selectedId: String, onSelect: (String) -> Unit,
    modifier: Modifier,
) {
    val reduced = LocalReduceMotion.current
    val ids = options.map { it.first }
    val measured = remember(ids) { mutableStateMapOf<String, Rect>() }
    val selectedIndex = ids.indexOf(selectedId)
    val previousIndex = remember(ids) { mutableIntStateOf(selectedIndex) }
    val distant = remember(ids, selectedIndex) {
        previousIndex.intValue >= 0 && selectedIndex >= 0 && abs(selectedIndex - previousIndex.intValue) > 1
    }
    SideEffect { previousIndex.intValue = selectedIndex }

    val palette = NousColors.current
    val pigment = if (palette.canvas.luminance() < .5f) {
        palette.ink.copy(alpha = .07f).compositeOver(palette.muted)
    } else palette.surface
    Box(modifier) {
        val bounds = measured[selectedId]
        if (bounds != null && !bounds.isEmpty) {
            val position = animateRectAsState(bounds,
                animationSpec = if (reduced || distant) snap()
                else spring(dampingRatio = 1f, stiffness = 900f),
                label = "NOUS segment recess")
            val reveal = remember(selectedId, reduced) { Animatable(if (distant && !reduced) 0f else 1f) }
            LaunchedEffect(reveal) {
                if (reveal.value < 1f) reveal.animateTo(1f, tween(180, easing = NousMotion.easing))
            }
            Canvas(Modifier.matchParentSize()) {
                val frame = position.value
                drawRoundRect(pigment, frame.topLeft, frame.size,
                    CornerRadius(NousGeneratedTokens.radiusCompact.toPx()), alpha = reveal.value)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            options.forEach { (id, label) ->
                key(id) {
                    NousSegmentOption(label, selectedId == id, { onSelect(id) },
                        Modifier.weight(1f).onPlaced { coordinates -> measured[id] = coordinates.boundsInParent() },
                        inline = true)
                }
            }
        }
    }
}

@Composable
private fun NousSegmentOption(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier,
    inline: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val contact = nousContactProgress(source)
    val shape = NousShapes.compact
    val focusFrame = if (focused) Modifier.zIndex(1f).nousFocusIndicator(shape, outside = true) else Modifier
    val ink = if (inline || selected) NousColors.Ink else NousColors.Secondary
    Box(modifier.then(focusFrame).selectable(selected = selected,
        interactionSource = source, indication = null, onClick = onClick, role = Role.RadioButton)) {
        Row(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
            .background(if (!inline && selected) NousColors.Surface else Color.Transparent, shape)
            .nousContactFace(shape, NousColors.Ink, contact).padding(horizontal = NousSpacing.xs),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(16.dp)) {
                if (selected) Icon(NousIcons.Check, null, Modifier.fillMaxSize(), tint = NousColors.Olive)
            }
            Spacer(Modifier.width(NousSpacing.xs))
            Text(label, color = ink, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun NousAdaptiveNavigation(destinations: List<NousDestination>, selectedId: String, onSelect: (String) -> Unit,
    modifier: Modifier = Modifier, vertical: Boolean = false) {
    BoxWithConstraints(modifier) {
        val largeText = LocalDensity.current.fontScale > 1.3f
        if (!vertical && maxWidth<600.dp && !largeText && destinations.size in 2..4 &&
            maxWidth >= 76.dp * destinations.size) {
            NousNavigationBar(destinations,selectedId,onSelect,Modifier.fillMaxWidth())
        } else {
            val rail = (vertical || maxWidth>=600.dp) && !largeText && destinations.size<=6
            Column((if(rail)Modifier.widthIn(max=104.dp) else Modifier.fillMaxWidth())
                .selectableGroup(),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                destinations.forEach { item -> key(item.id) {
                    val selected=item.id==selectedId
                    Surface(Modifier.fillMaxWidth(),shape=NousShapes.control,
                        color=if(selected)NousColors.Olive else NousColors.Surface,
                        contentColor=if(selected)MaterialTheme.colorScheme.onPrimary else NousColors.Ink,
                        border=androidx.compose.foundation.BorderStroke(1.dp,if(selected)NousColors.Olive else NousColors.Border)){
                        if(rail) Column(Modifier.fillMaxWidth().heightIn(min=56.dp)
                            .selectable(selected,onClick={onSelect(item.id)},role=Role.Tab).padding(6.dp),
                            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                            Icon(item.icon,null,Modifier.size(22.dp))
                            Text(item.label,style=MaterialTheme.typography.labelSmall,maxLines=1)
                        } else Row(Modifier.fillMaxWidth().heightIn(min=48.dp)
                            .selectable(selected,onClick={onSelect(item.id)},role=Role.Tab).padding(8.dp),
                            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            Icon(item.icon,null);Text(item.label,style=MaterialTheme.typography.labelLarge)
                        }
                    }
                } }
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

@Composable
fun NousContextualToolbar(selectionLabel: String, clearLabel: String, onClear: () -> Unit,
    actions: List<NousAction>, onAction: (String) -> Unit, overflowLabel: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
        NousFloatingTopBar(selectionLabel, leading = { NousIconButton(NousIcons.Close, clearLabel, onClear) })
        NousActionToolbar(actions, onAction, overflowLabel)
    }
}
