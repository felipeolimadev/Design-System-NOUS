package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*

@Composable
fun NousCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier, shape = NousShapes.card, color = NousColors.Surface, border = BorderStroke(1.dp, NousColors.Border)) {
        Column(Modifier.fillMaxWidth().padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm), content = content)
    }
}
@Composable
fun NousOptionSurface(selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
                      enabled: Boolean = true, content: @Composable () -> Unit) {
    // FilterChip supplies selected semantics and an accessible click target.
    FilterChip(selected = selected, onClick = onClick, modifier = modifier, enabled = enabled,
        label = content, shape = NousShapes.control,
        colors = FilterChipDefaults.filterChipColors(containerColor = NousColors.Canvas, selectedContainerColor = NousColors.OliveSoft,
            labelColor = NousColors.Secondary, selectedLabelColor = NousColors.Ink))
}
@Composable
fun NousDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
                     content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest, modifier = modifier,
        shape = NousShapes.menu, containerColor = NousColors.Surface, border = BorderStroke(1.dp, NousColors.Border),
        tonalElevation = 0.dp, shadowElevation = NousElevation.floating, content = content)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismissRequest, shape = NousShapes.panel,
        containerColor = NousColors.Surface, content = content)
}
