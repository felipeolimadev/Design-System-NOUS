package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.felipeserver.nous.designsystem.foundation.*

enum class NousButtonStyle { Primary, Secondary, Text }
@Composable
fun NousButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
               style: NousButtonStyle = NousButtonStyle.Primary, content: @Composable RowScope.() -> Unit) {
    val m = modifier.heightIn(min = NousSpacing.touchTarget)
    when (style) {
        NousButtonStyle.Primary -> Button(onClick, m, enabled, shape = NousShapes.pill, content = content)
        NousButtonStyle.Secondary -> OutlinedButton(onClick, m, enabled, shape = NousShapes.pill, content = content)
        NousButtonStyle.Text -> TextButton(onClick, m, enabled, shape = NousShapes.pill, content = content)
    }
}
@Composable
fun NousIconButton(icon: ImageVector, label: String, onClick: () -> Unit,
                   modifier: Modifier = Modifier, enabled: Boolean = true) {
    IconButton(onClick, modifier.sizeIn(minWidth = NousSpacing.touchTarget, minHeight = NousSpacing.touchTarget), enabled) {
        Icon(icon, contentDescription = label)
    }
}
@Composable
fun NousFloatingButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(onClick = onClick, modifier = modifier, shape = NousShapes.pill,
        containerColor = NousColors.Olive, contentColor = MaterialTheme.colorScheme.onPrimary) {
        Icon(icon, contentDescription = label)
    }
}
