package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpOffset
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
    Surface(modifier, shape=NousShapes.control,
        color=if(!enabled)NousColors.Muted else if(selected)NousColors.Olive else NousColors.Surface,
        contentColor=if(!enabled)NousColors.Secondary else if(selected)MaterialTheme.colorScheme.onPrimary else NousColors.Ink,
        border=BorderStroke(1.dp,if(selected&&enabled)NousColors.Olive else NousColors.Border),
        shadowElevation=if(selected&&enabled)1.dp else 0.dp) {
        Box(Modifier.heightIn(min=48.dp).toggleable(selected,enabled=enabled,role=Role.Checkbox,onValueChange={onClick()})
            .padding(horizontal=12.dp),contentAlignment=Alignment.Center){content()}
    }
}
@Composable
fun NousDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
                     content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.onPreviewKeyEvent { event ->
            if (event.key != Key.Escape) return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyUp) onDismissRequest()
            true
        },
        offset = DpOffset(0.dp, 4.dp),
        shape = NousShapes.menu,
        containerColor = NousColors.Surface,
        border = BorderStroke(1.dp, NousColors.Border),
        tonalElevation = 0.dp,
        shadowElevation = NousElevation.floating,
        content = content,
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismissRequest, shape = NousShapes.panel,
        containerColor = NousColors.Surface, content = content)
}
