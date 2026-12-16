package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.LucideIcons
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

/** Two distinct foreground policies, using the real row, field and focus-ring implementation. */
@Composable
internal fun FeedbackColorsLab(onExit: () -> Unit) {
    NousTheme {
        val dark = clear.dark
        LabSystemBars(dark)
        val editorialFocus = remember { FocusRequester() }
        val spatialFocus = remember { FocusRequester() }
        var focused by remember { mutableStateOf("None") }
        var actions by remember { mutableIntStateOf(0) }
        val editorial = NousFeedbackColors(
            rowIcon = if (dark) Color(0xFFB5D6AC) else Color(0xFF416548),
            focusRing = if (dark) Color(0xFFB5D6AC) else Color(0xFF416548),
            destructive = if (dark) Color(0xFFFFB2A0) else Color(0xFFA43D27),
            fieldError = if (dark) Color(0xFFFFB2A0) else Color(0xFFA43D27),
        )
        val spatial = NousFeedbackColors(
            rowIcon = if (dark) Color(0xFFACD0FF) else Color(0xFF285C9D),
            focusRing = if (dark) Color(0xFFACD0FF) else Color(0xFF285C9D),
            destructive = if (dark) Color(0xFFF9B4CD) else Color(0xFF9D365B),
            fieldError = if (dark) Color(0xFFF9B4CD) else Color(0xFF9D365B),
        )
        Column(Modifier.fillMaxSize().background(clear.canvas).statusBarsPadding().navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Feedback colors lab", style = ClearType.Headline, color = clear.ink)
            Text("Focus: $focused | Actions: $actions", style = ClearType.Label, color = clear.inkSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { editorialFocus.requestFocus() }) { Text("Focus editorial") }
                OutlinedButton(onClick = { spatialFocus.requestFocus() }) { Text("Focus spatial") }
            }
            FeedbackSpecimen("Editorial", editorial, editorialFocus, { if (it) focused = "Editorial" else if (focused == "Editorial") focused = "None" }, { actions++ })
            FeedbackSpecimen("Spatial", spatial, spatialFocus, { if (it) focused = "Spatial" else if (focused == "Spatial") focused = "None" }, { actions++ })
            OutlinedButton(onClick = onExit) { Text("Back to catalog") }
        }
    }
}

@Composable
private fun FeedbackSpecimen(
    title: String,
    colors: NousFeedbackColors,
    requester: FocusRequester,
    onFocused: (Boolean) -> Unit,
    onAction: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    ProvideNousFeedbackColors(colors) {
        Column(Modifier.fillMaxWidth().background(clear.solidPanel, RoundedCornerShape(20.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = ClearType.Title, color = clear.ink)
            GlassRow("$title library", onAction,
                modifier = Modifier.focusRequester(requester).onFocusChanged { onFocused(it.isFocused) },
                icon = LucideIcons.Bookmark, value = "12")
            GlassTextField(text, { text = it }, "$title invalid field", error = true)
            GlassRow("$title remove", onAction, icon = LucideIcons.BookmarkMinus, destructive = true)
        }
    }
}
