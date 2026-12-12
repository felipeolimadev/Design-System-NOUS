package com.felipeserver.nous.designsystem.patterns

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.components.*
import com.felipeserver.nous.designsystem.materials.NousGlassHost

@Composable
fun NousScreenHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = NousColors.Ink)
            subtitle?.let { Text(it, color = NousColors.Secondary, style = MaterialTheme.typography.bodyMedium) }
        }
        actions()
    }
}
@Composable
fun NousSettingsGroup(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = NousColors.Secondary)
        NousCard(content = content)
    }
}
@Composable
fun NousSettingsSwitch(title: String, description: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
                       modifier: Modifier = Modifier, enabled: Boolean = true) {
    SettingsToggle(title, description, checked, onCheckedChange, modifier, enabled)
}

@Composable
internal fun SettingsToggle(title: String, description: String?, checked: Boolean,
    onCheckedChange: (Boolean) -> Unit, modifier: Modifier, enabled: Boolean, tactile: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    SettingsLine(title, description, modifier,
        interaction = Modifier.toggleable(value = checked, interactionSource = source,
            indication = null, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        titleStyle = if (tactile) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
        titleColor = if (!enabled) NousColors.Secondary else if (tactile) NousColors.Ink else LocalContentColor.current,
        minHeight = if (tactile) 48.dp else NousSpacing.touchTarget,
        verticalPadding = if (tactile) 6.dp else 0.dp,
        horizontalSpacing = if (tactile) 12.dp else NousSpacing.md,
        descriptionSpacing = if (tactile) 3.dp else 0.dp) {
        NousSwitchTrack(checked, enabled, source, tactile)
    }
}
@Composable
fun NousEmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier,
                   actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(NousSpacing.xl), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(NousSpacing.md)) {
        Icon(icon, null, tint = NousColors.Olive, modifier = Modifier.size(NousSpacing.xxxl))
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message, color = NousColors.Secondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (actionLabel != null && onAction != null) NousButton(onAction) { Text(actionLabel) }
    }
}
@Composable
fun NousScaffold(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit,
                 floatingControls: @Composable BoxScope.() -> Unit = {}) {
    NousGlassHost(modifier = modifier.fillMaxSize(), background = {
        Surface(Modifier.fillMaxSize(), color = NousColors.Canvas) { Box(content = content) }
    }, content = floatingControls)
}
