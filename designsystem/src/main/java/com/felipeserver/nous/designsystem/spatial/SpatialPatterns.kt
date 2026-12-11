package com.felipeserver.nous.designsystem.spatial

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.first
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.NousGlassHost

/** Measured top/bottom overlays; content must consume padding once. IME lifts the dock. */
@Composable
fun SpatialScaffold(modifier: Modifier = Modifier, top: @Composable BoxScope.() -> Unit = {},
    bottom: @Composable BoxScope.() -> Unit = {}, contextual: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.(PaddingValues) -> Unit) {
    var t by remember { mutableIntStateOf(0) }; var b by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val insets = with(density) { PaddingValues(top = t.toDp(), bottom = b.toDp()) }
    NousGlassHost(modifier.fillMaxSize().background(NousColors.Canvas).safeDrawingPadding().imePadding(), background = {
        Surface(Modifier.fillMaxSize(), color = NousColors.Canvas, contentColor = NousColors.Ink) { Box(Modifier.fillMaxSize()) { content(insets) } }
    }, content = {
        CompositionLocalProvider(LocalContentColor provides NousColors.Ink) {
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().onSizeChanged { t = it.height }, content = top)
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { b = it.height }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(content = contextual)
                    Box(content = bottom)
                }
            }
        }
    })
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpatialDetentSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) =
    SpatialDetentSheet(onDismiss, initiallyExpanded = false, content = content)

/**
 * Opens the native exploratory sheet. [initiallyExpanded] is an opening
 * preference, not a controlled state: subsequent native gestures remain free.
 * Short content has no partial anchor and naturally opens expanded.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpatialDetentSheet(onDismiss: () -> Unit, initiallyExpanded: Boolean,
    content: @Composable ColumnScope.() -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    LaunchedEffect(state) {
        if (initiallyExpanded) {
            // Let the modal's own show() establish its native anchor first.
            snapshotFlow { state.currentValue }.first { it != SheetValue.Hidden }
            if (state.currentValue == SheetValue.PartiallyExpanded) state.expand()
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, shape = SpatialGeometry.panel,
        containerColor = NousColors.Surface, contentColor = NousColors.Ink,
        contentWindowInsets = { WindowInsets.safeDrawing.union(WindowInsets.ime) },
        content = {
            Column(Modifier.fillMaxWidth().testTag("spatial-detent-sheet-body")
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        })
}
/**
 * An expanded, solid modal panel for tasks with a confirmation action.
 * The scrollable body yields space to a stationary footer; the modal window
 * owns system/keyboard insets independently of the underlying scaffold.
 * Keep SpatialDetentSheet for exploratory partial detents.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpatialActionSheet(onDismiss: () -> Unit,
    footer: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = NousColors.Surface, contentColor = NousColors.Ink,
        contentWindowInsets = { WindowInsets.safeDrawing.union(WindowInsets.ime) }) {
        Column(Modifier.fillMaxWidth().testTag("spatial-action-sheet-body").padding(horizontal = 20.dp).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth().weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
            footer()
        }
    }
}
/** Two unequal modules on roomy layouts, stacked when text is enlarged or width is tight. */
@Composable
fun SpatialEditorialGrid(modifier: Modifier = Modifier, feature: @Composable () -> Unit,
    secondary: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= 340.dp && LocalDensity.current.fontScale <= 1.3f) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1.35f)) { feature() }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), content = secondary)
            }
        } else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            feature(); secondary()
        }
    }
}
