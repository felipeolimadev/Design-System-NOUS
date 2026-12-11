package com.felipeserver.nous.designsystem.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousRangeSlider(value: ClosedFloatingPointRange<Float>, onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier, valueRange: ClosedFloatingPointRange<Float> = 0f..1f, enabled: Boolean = true) {
    val start = value.start.coerceIn(valueRange.start, valueRange.endInclusive)
    val end = value.endInclusive.coerceIn(valueRange.start, valueRange.endInclusive)
    val state = remember(valueRange) {
        RangeSliderState(startValue = start, endValue = end, trackRange = valueRange)
    }
    // Preserve the controlled public API. Move the far endpoint first when an
    // external update shifts the entire interval past the previous interval.
    SideEffect {
        if (start > state.endValue) {
            if (state.endValue != end) state.endValue = end
            if (state.startValue != start) state.startValue = start
        } else {
            if (state.startValue != start) state.startValue = start
            if (state.endValue != end) state.endValue = end
        }
    }
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(.00001f)
    val startFraction = ((start - valueRange.start) / span).coerceIn(0f,1f)
    val endFraction = ((end - valueRange.start) / span).coerceIn(0f,1f)
    RangeSlider(state = state, onValueChange = onValueChange, modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled, startThumb = { NousInstrumentThumb(enabled) },
        endThumb = { NousInstrumentThumb(enabled) },
        track = { NousInstrumentTrack(startFraction, endFraction, enabled) })
}

@Composable
fun NousSearchField(query: String, onQueryChange: (String) -> Unit, label: String, clearLabel: String,
    suggestions: List<Pair<String, String>>, onSuggestion: (String) -> Unit, modifier: Modifier = Modifier,
    loading: Boolean = false, emptyLabel: String? = null) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(NousSpacing.xs)) {
        NousSearchBar(query, onQueryChange, label, clearLabel)
        if (loading) NousProgress(Modifier.align(Alignment.CenterHorizontally))
        else if (suggestions.isEmpty() && emptyLabel != null) Text(emptyLabel, color = NousColors.Secondary)
        else suggestions.forEach { (id, text) ->
            key(id) {
                NousButton({ onSuggestion(id) }, Modifier.fillMaxWidth(), style = NousButtonStyle.Text) { Text(text) }
            }
        }
    }
}

@Composable
fun NousListItem(title: String, modifier: Modifier = Modifier, subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null, enabled: Boolean = true) {
    val body: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().heightIn(min = NousSpacing.touchTarget).padding(  NousSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(NousSpacing.md), verticalAlignment = Alignment.CenterVertically) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                subtitle?.let { Text(it, color = NousColors.Secondary, style = MaterialTheme.typography.bodyMedium) }
            }
            trailing?.invoke()
        }
    }
    if (onClick == null) Surface(modifier, color = NousColors.Surface, shape = NousShapes.control, content = body)
    else Surface(onClick, modifier, enabled = enabled, color = NousColors.Surface, shape = NousShapes.control, content = body)
}

@Composable
fun NousMediaCard(title: String, modifier: Modifier = Modifier, description: String? = null,
    media: @Composable () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    NousCard(modifier) {
        media()
        Text(title, style = MaterialTheme.typography.titleLarge)
        description?.let { Text(it, color = NousColors.Secondary) }
        Row(content = actions)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NousTooltip(label: String, content: @Composable () -> Unit) {
    TooltipBox(positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } }, state = rememberTooltipState(), content = content)
}

@Composable
fun NousPermissionRationale(title: String, message: String, continueLabel: String, cancelLabel: String,
    onContinue: () -> Unit, onCancel: () -> Unit) =
    NousDialog(title, message, continueLabel, cancelLabel, onContinue, onCancel)

/** The caller owns the actual scroll/collapse state and all navigation. */
@Composable
fun NousCollapsingHeader(title: String, subtitle: String?, fraction: Float, modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}) {
    val collapsed = fraction.coerceIn(0f, 1f) >= .75f
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = if (collapsed) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineLarge)
            if (!collapsed && subtitle != null) Text(subtitle, color = NousColors.Secondary)
        }
        actions()
    }
}

enum class NousActionVariant { Primary, Tonal, Destructive }
@Composable
fun NousActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    variant: NousActionVariant = NousActionVariant.Primary, enabled: Boolean = true, loading: Boolean = false) {
    val status = NousSemantic.status(NousStatus.Error)
    val p = NousColors.current
    val base = when(variant) {
        NousActionVariant.Primary -> p.olive
        NousActionVariant.Tonal -> p.oliveSoft
        NousActionVariant.Destructive -> status.foreground
    }
    val ink = when(variant) {
        NousActionVariant.Primary -> MaterialTheme.colorScheme.onPrimary
        NousActionVariant.Tonal -> p.ink
        NousActionVariant.Destructive -> status.container
    }
    NousTactileAction(onClick, modifier, enabled, base, ink, NousShapes.control, loading=loading) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color=if(enabled) ink else p.secondary, strokeWidth=2.dp)
            Spacer(Modifier.width(NousSpacing.sm))
        }
        Text(label)
    }
}
