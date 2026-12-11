package com.felipeserver.nous.designsystem.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.felipeserver.nous.designsystem.foundation.*

@Composable
fun NousDialog(title: String, message: String, confirmLabel: String, dismissLabel: String,
               onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
        text = { Text(message) }, containerColor = NousColors.Surface, shape = NousShapes.panel,
        confirmButton = { NousButton(onConfirm, style = NousButtonStyle.Primary) { Text(confirmLabel) } },
        dismissButton = { NousButton(onDismiss, style = NousButtonStyle.Text) { Text(dismissLabel) } })
}
@Composable
fun NousSnackbar(data: SnackbarData, modifier: Modifier = Modifier) {
    Snackbar(snackbarData = data, modifier = modifier, shape = NousShapes.card,
        containerColor = NousColors.Ink, contentColor = NousColors.Surface,
        actionColor = NousColors.OliveSoft, dismissActionContentColor = NousColors.Surface)
}
@Composable
fun NousProgress(modifier: Modifier = Modifier) { CircularProgressIndicator(modifier, color = NousColors.Olive) }
