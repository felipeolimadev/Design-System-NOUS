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
            NousStatus.Warning -> if (dark) NousStatusColors(NousGeneratedTokens.darkWarning, NousGeneratedTokens.darkWarningSoft) else NousStatusColors(NousGeneratedTokens.lightWarning, NousGeneratedTokens.lightWarningSoft)
            NousStatus.Error -> if (dark) NousStatusColors(NousGeneratedTokens.darkError, NousGeneratedTokens.darkErrorSoft) else NousStatusColors(NousGeneratedTokens.lightError, NousGeneratedTokens.lightErrorSoft)
            NousStatus.Info -> if (dark) NousStatusColors(NousGeneratedTokens.darkInfo, NousGeneratedTokens.darkInfoSoft) else NousStatusColors(NousGeneratedTokens.lightInfo, NousGeneratedTokens.lightInfoSoft)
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
