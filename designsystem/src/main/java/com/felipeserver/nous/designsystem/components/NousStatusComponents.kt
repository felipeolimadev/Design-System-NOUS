package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.patterns.NousEmptyState

@Composable
fun NousStatusBadge(label: String, status: NousStatus, modifier: Modifier = Modifier) {
    val colors = NousSemantic.status(status)
    Surface(modifier, shape = NousShapes.pill, color = colors.container, contentColor = colors.foreground) {
        Text(label, Modifier.padding(horizontal = NousSpacing.sm, vertical = NousSpacing.xs),
            style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun NousBanner(title: String, message: String, status: NousStatus, modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}) {
    val colors = NousSemantic.status(status)
    Surface(modifier.fillMaxWidth(), shape = NousShapes.card, color = colors.container, contentColor = colors.foreground) {
        Column(Modifier.padding(NousSpacing.lg), verticalArrangement = Arrangement.spacedBy(NousSpacing.sm)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            Row(content = actions)
        }
    }
}

@Composable
fun NousErrorState(icon: ImageVector, title: String, message: String, retryLabel: String,
    onRetry: () -> Unit, modifier: Modifier = Modifier) =
    NousEmptyState(icon, title, message, modifier, retryLabel, onRetry)

@Composable
fun NousSkeleton(modifier: Modifier = Modifier) {
    Box(modifier.background(NousColors.Muted, NousShapes.control))
}

@Composable
fun NousExpandableCard(title: String, expanded: Boolean, onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    NousCard(modifier) {
        NousButton({ onExpandedChange(!expanded) }, Modifier.fillMaxWidth(), style = NousButtonStyle.Text) {
            Text(title)
        }
        if (expanded) content()
    }
}

@Composable
fun NousBottomActionBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    NousFloatingActionGroup(modifier.fillMaxWidth(), content)
}
