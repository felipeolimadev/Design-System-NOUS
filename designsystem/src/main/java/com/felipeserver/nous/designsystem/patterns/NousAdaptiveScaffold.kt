package com.felipeserver.nous.designsystem.patterns

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import com.felipeserver.nous.designsystem.foundation.NousColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.materials.NousGlassHost

/** The content receives measured overlay padding. Apply it once to its scrolling content. */
@Composable
fun NousAdaptiveScaffold(modifier: Modifier = Modifier,
    top: @Composable BoxScope.() -> Unit = {},
    bottom: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.(PaddingValues) -> Unit) {
    var topPx by remember { mutableIntStateOf(0) }
    var bottomPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val padding = with(density) { PaddingValues(top = topPx.toDp(), bottom = bottomPx.toDp()) }
    NousGlassHost(modifier.fillMaxSize().safeDrawingPadding(), background = {
        Surface(Modifier.fillMaxSize(), color = NousColors.Canvas) { Box(Modifier.fillMaxSize()) { content(padding) } }
    }, content = {
        Box(Modifier.align(Alignment.TopCenter).onSizeChanged { topPx = it.height }, content = top)
        Box(Modifier.align(Alignment.BottomCenter).onSizeChanged { bottomPx = it.height }, content = bottom)
    })
}
