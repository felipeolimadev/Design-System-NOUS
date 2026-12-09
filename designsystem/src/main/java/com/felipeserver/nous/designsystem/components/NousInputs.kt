package com.felipeserver.nous.designsystem.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.iconography.NousIcons

@Composable
fun NousTextField(value: String, onValueChange: (String) -> Unit, label: String,
                  modifier: Modifier = Modifier, enabled: Boolean = true, isError: Boolean = false,
                  supportingText: String? = null, singleLine: Boolean = true) {
    OutlinedTextField(value, onValueChange, modifier, enabled = enabled, label = { Text(label) },
        isError = isError, singleLine = singleLine, shape = NousShapes.control,
        supportingText = supportingText?.let { message -> { Text(message) } })
}
@Composable
fun NousSearchBar(query: String, onQueryChange: (String) -> Unit, label: String,
                  clearLabel: String, modifier: Modifier = Modifier) {
    val clear: (@Composable () -> Unit)? = if (query.isNotEmpty()) { { NousIconButton(NousIcons.Close, clearLabel, { onQueryChange("") }) } } else null
    OutlinedTextField(value = query, onValueChange = onQueryChange, modifier = modifier.fillMaxWidth(),
        label = { Text(label) }, leadingIcon = { Icon(NousIcons.Search, null) },
        trailingIcon = clear,
        singleLine = true, shape = NousShapes.pill)
}
@Composable
fun NousSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Switch(checked, onCheckedChange, modifier, enabled = enabled)
@Composable
fun NousCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Checkbox(checked, onCheckedChange, modifier, enabled = enabled)
@Composable
fun NousSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier,
               valueRange: ClosedFloatingPointRange<Float> = 0f..1f, enabled: Boolean = true) =
    Slider(value, onValueChange, modifier, enabled = enabled, valueRange = valueRange)
