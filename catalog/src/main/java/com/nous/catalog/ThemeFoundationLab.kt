package com.nous.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.nous.designsystem.ui.NousTheme
import com.nous.designsystem.ui.foundation.*
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.*

/** Two independent neutral fixtures, not product palettes. Same renderer and components. */
@Composable
internal fun ThemeFoundationLab(onExit: () -> Unit) {
    NousTheme {
        val dark = clear.dark
        LabSystemBars(dark)
        val editorial = NousThemeConfig(
            colors = NousColors(actionPrimary = Color(0xFF45684D), surfaceWash = if (dark) Color(0xFFB7CEB3).copy(alpha = .14f) else Color(0xFFF0F2E4).copy(alpha = .78f)),
            typography = NousTypography(actionLabel = ClearType.BodyStrong.copy(fontFamily = FontFamily.Serif), body = ClearType.Body.copy(fontFamily = FontFamily.Serif)),
            shapes = NousShapes(RoundedCornerShape(12.dp), RoundedCornerShape(18.dp), RoundedCornerShape(8.dp)),
        )
        val spatial = NousThemeConfig(
            colors = NousColors(actionPrimary = Color(0xFF315C9B), surfaceWash = if (dark) Color(0xFF9EBCE6).copy(alpha = .14f) else Color(0xFFE4EDF9).copy(alpha = .72f)),
            typography = NousTypography(actionLabel = ClearType.BodyStrong.copy(fontFamily = FontFamily.SansSerif), body = ClearType.Body.copy(fontFamily = FontFamily.SansSerif)),
            shapes = NousShapes(RoundedCornerShape(28.dp), RoundedCornerShape(32.dp), RoundedCornerShape(24.dp)),
        )
        GlassStage(
            wallpaper = {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    if (dark) listOf(Color(0xFF1C252B), Color(0xFF303A46), Color(0xFF182129))
                    else listOf(Color(0xFFE8E9DF), Color(0xFFD8E2EC), Color(0xFFF0EEE5))
                )))
            },
            screens = {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Theme foundation", color = clear.ink, style = ClearType.Headline)
                    Text("One renderer. Two independent scopes.", color = clear.inkSoft, style = ClearType.Body)
                    ThemeSpecimen("Editorial", "Warm geometry · serif", editorial, FontFamily.Serif)
                    ThemeSpecimen("Spatial", "Cool geometry · sans", spatial, FontFamily.SansSerif)
                    GlassTextAction("Back to catalog", onExit)
                }
            },
            chrome = {},
        )
    }
}

@Composable
private fun ThemeSpecimen(title: String, subtitle: String, config: NousThemeConfig, family: FontFamily) {
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(false) }
    ProvideNousTheme(config) {
        ProvideNousEditorialTypography(NousEditorialTypography(
            title = ClearType.Title.copy(fontFamily = family),
            label = ClearType.Label.copy(fontFamily = family),
        )) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(title, color = clear.ink, style = nousTextStyle(NousTextRole.Title))
                    Text(subtitle, color = clear.inkSoft, style = nousTextStyle(NousTextRole.Label))
                    GlassTextField(input, { input = it }, "Search sample")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTextAction(if (selected) "Selected" else "Select", { selected = !selected }, primary = true)
                        GlassTextAction("Cancel", { selected = false })
                    }
                }
            }
        }
    }
}
