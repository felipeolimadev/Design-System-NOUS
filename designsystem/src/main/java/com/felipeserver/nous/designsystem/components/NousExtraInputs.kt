package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousSymbols

@Composable
fun NousChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true) = NousOptionSurface(selected, onClick, modifier, enabled) { Text(label) }

@Composable
fun NousSelectField(label: String, options: List<Pair<String, String>>, selectedId: String?,
    onSelect: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(enabled) { if (!enabled) open = false }
    val palette = NousColors.current
    val selected = options.firstOrNull { it.first == selectedId }?.second
    Box(modifier) {
        NousTactileAction(
            onClick = { open = true }, modifier = Modifier.fillMaxWidth(), enabled = enabled,
            base = palette.muted, foreground = palette.ink, shape = NousShapes.control,
            raised = false,
        ) {
            Row(Modifier.fillMaxWidth().padding(vertical = NousSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = if (selected == null) MaterialTheme.typography.bodyMedium
                        else MaterialTheme.typography.labelMedium,
                        color = if (enabled && selected != null) palette.secondary else LocalContentColor.current)
                    if (selected != null) Text(selected, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(NousSymbols.ChevronDown, null, Modifier.size(20.dp))
            }
        }
        NousDropdownMenu(open && enabled, { open = false }) {
            options.forEach { (id, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; onSelect(id) })
            }
        }
    }
}

@Composable
fun NousStepper(value: Int, range: IntRange, onValueChange: (Int) -> Unit,
    decrementLabel: String, incrementLabel: String, modifier: Modifier = Modifier) {
    require(!range.isEmpty() && value in range)
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
        NousButton({ onValueChange(value - 1) }, enabled = value > range.first, style = NousButtonStyle.Secondary) { Text(decrementLabel) }
        Text(value.toString(), style = MaterialTheme.typography.titleMedium)
        NousButton({ onValueChange(value + 1) }, enabled = value < range.last, style = NousButtonStyle.Secondary) { Text(incrementLabel) }
    }
}

@Composable
fun NousPasswordField(value: String, onValueChange: (String) -> Unit, label: String,
    showLabel: String, hideLabel: String, modifier: Modifier = Modifier) {
    val preview = LocalNousSpecimenState.current
    // Preview is an initial state, never a permanent override of user input.
    var visible by remember(preview) { mutableStateOf(preview == "Visible") }
    val shown = visible
    val enabled = preview != "Disabled"
    OutlinedTextField(value, onValueChange, modifier, enabled=enabled, colors=nousFieldColors(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (shown) VisualTransformation.None else PasswordVisualTransformation(),
        shape = NousShapes.control, trailingIcon = {
            NousButton({ visible = !visible }, enabled=enabled, style=NousButtonStyle.Text) { Text(if (shown) hideLabel else showLabel) }
        })
}
