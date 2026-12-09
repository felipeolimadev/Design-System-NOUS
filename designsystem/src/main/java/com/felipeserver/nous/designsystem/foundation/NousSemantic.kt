package com.felipeserver.nous.designsystem.foundation

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class NousStatus { Success, Warning, Error, Info }
@Immutable
data class NousStatusColors(val foreground: Color, val container: Color)

object NousSemantic {
    @Composable
    fun status(status: NousStatus): NousStatusColors {
        val dark = NousColors.Canvas.luminance() < .5f
        return when (status) {
            NousStatus.Success -> NousStatusColors(NousColors.Offline, NousColors.OfflineSoft)
            NousStatus.Warning -> if (dark) NousStatusColors(Color(0xFFFFD58A), Color(0xFF49371A)) else NousStatusColors(Color(0xFF704900), Color(0xFFFFE9BC))
            NousStatus.Error -> if (dark) NousStatusColors(Color(0xFFFFB4A9), Color(0xFF5A211C)) else NousStatusColors(Color(0xFF922D24), Color(0xFFFFE2DD))
            NousStatus.Info -> if (dark) NousStatusColors(Color(0xFFB8D5F0), Color(0xFF263D53)) else NousStatusColors(Color(0xFF28587C), Color(0xFFE1EFFB))
        }
    }
    fun contrast(a: Color, b: Color): Float {
        val l1 = a.luminance()
        val l2 = b.luminance()
        return (maxOf(l1, l2) + .05f) / (minOf(l1, l2) + .05f)
    }
}
val LocalNousProductProfile = staticCompositionLocalOf { NousProductProfile.Editorial }
@Composable
fun NousProductScope(profile: NousProductProfile, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousProductProfile provides profile, content = content)
}
