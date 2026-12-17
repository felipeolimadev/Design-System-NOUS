package com.nous.designsystem.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.nous.designsystem.ui.foundation.NousProductProfile
import com.nous.designsystem.ui.foundation.NousThemeOverrides
import com.nous.designsystem.ui.foundation.ProvideNousProductProfile
import com.nous.designsystem.ui.foundation.resolveNousThemeChoice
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


/** Semantic theme entry point. Existing NousTheme calls remain unchanged.
 * Preferences and wallpaper still follow the existing host; the new semantic
 * config is local to this composition and does not write preferences.
 */
@Composable
fun NousTheme(
    config: com.nous.designsystem.ui.foundation.NousThemeConfig,
    choice: ThemeChoice = ThemeChoice.System,
    cleanAppearance: Boolean = com.nous.designsystem.ui.theme.savedCleanAppearance(LocalContext.current),
    systemFontOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    NousTheme(choice, cleanAppearance, systemFontOverride) {
        com.nous.designsystem.ui.foundation.ProvideNousTheme(config, content)
    }
}


/** Canonical profile entry point. The profile is immutable and never writes user preferences. */
@Composable
fun NousTheme(
    profile: NousProductProfile,
    choice: ThemeChoice = profile.appearance.defaultChoice,
    cleanAppearance: Boolean = com.nous.designsystem.ui.theme.savedCleanAppearance(LocalContext.current),
    systemFontOverride: Boolean? = null,
    overrides: NousThemeOverrides = NousThemeOverrides(),
    content: @Composable () -> Unit,
) {
    val resolvedChoice = resolveNousThemeChoice(profile, choice)
    NousTheme(choice = resolvedChoice, cleanAppearance = cleanAppearance, systemFontOverride = systemFontOverride) {
        ProvideNousProductProfile(profile, choice = resolvedChoice, overrides = overrides, content = content)
    }
}
