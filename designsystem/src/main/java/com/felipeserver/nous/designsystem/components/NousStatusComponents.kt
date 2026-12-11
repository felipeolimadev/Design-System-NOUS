package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
        Row(
            Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget)
                .clickable(role = Role.Button) { onExpandedChange(!expanded) }
                .semantics {
                    if (expanded) collapse { onExpandedChange(false); true }
                    else expand { onExpandedChange(true); true }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(NousSpacing.md)
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = NousColors.Ink)
            val ink = NousColors.Olive
            Canvas(Modifier.size(24.dp)) {
                val dy = size.height * (if (expanded) -.11f else .11f)
                val tip = Offset(center.x, center.y + dy)
                val dx = size.width * .22f
                drawLine(ink, Offset(center.x - dx, center.y - dy), tip, 1.8.dp.toPx(), StrokeCap.Round)
                drawLine(ink, Offset(center.x + dx, center.y - dy), tip, 1.8.dp.toPx(), StrokeCap.Round)
            }
        }
        if (expanded) {
            HorizontalDivider(color = NousColors.Border)
            content()
        }
    }
}

@Composable
fun NousBottomActionBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    NousFloatingActionGroup(modifier.fillMaxWidth(), content)
}
