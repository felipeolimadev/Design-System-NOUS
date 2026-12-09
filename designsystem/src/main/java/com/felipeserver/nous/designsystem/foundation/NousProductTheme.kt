package com.felipeserver.nous.designsystem.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.felipeserver.nous.designsystem.materials.NousGlassStyle

/** Opt-in Organic Editorial 2.0. Existing NousTheme retains its current appearance. */
@Composable
fun NousProductTheme(profile: NousProductProfile, darkTheme: Boolean = isSystemInDarkTheme(),
    reduceTransparency: Boolean = false, reduceMotion: Boolean = false, content: @Composable () -> Unit) {
    val glass = when (profile) {
        NousProductProfile.Editorial -> NousGlassStyle(.72f, .35f)
        NousProductProfile.Utility -> NousGlassStyle(.85f, .18f)
        NousProductProfile.Immersive -> NousGlassStyle(.45f, .30f)
        NousProductProfile.Workspace -> NousGlassStyle(.78f, .22f)
    }
    NousTheme(darkTheme, reduceTransparency, reduceMotion, glass) {
        NousProductScope(profile) {
            val error = NousSemantic.status(NousStatus.Error)
            val scheme = MaterialTheme.colorScheme.copy(
                error = error.foreground, onError = error.container,
                errorContainer = error.container, onErrorContainer = error.foreground,
                surfaceBright = NousColors.Surface, surfaceDim = NousColors.Canvas
            )
            MaterialTheme(colorScheme = scheme, shapes = MaterialTheme.shapes,
                typography = NousEditorialTypography, content = content)
        }
    }
}
