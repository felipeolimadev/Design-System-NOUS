package com.nous.designsystem.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.nous.designsystem.ui.glass.GlassSettings
import com.nous.designsystem.ui.glass.MotionSettings
import com.nous.designsystem.ui.glass.ProvideGlassHaptics
import com.nous.designsystem.ui.glass.ProvideScreenInk
import com.nous.designsystem.ui.theme.ClearTheme
import com.nous.designsystem.ui.theme.AppFont

/** NOUS library entry point; use GlassStage for layered, refractive content. */
@Composable
fun NousTheme(choice: ThemeChoice = ThemeChoice.System, cleanAppearance: Boolean = com.nous.designsystem.ui.theme.savedCleanAppearance(LocalContext.current), systemFontOverride: Boolean? = null, content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    LaunchedEffect(context, systemFontOverride) {
        GlassSettings.load(context)
        MotionSettings.load(context)
        if (systemFontOverride == null) AppFont.load(context) else AppFont.system = systemFontOverride
    }
    ClearTheme(choice, cleanAppearance) {
        PdfcraftTheme(choice) {
            ProvideGlassHaptics {
                ProvideScreenInk { content() }
            }
        }
    }
}
