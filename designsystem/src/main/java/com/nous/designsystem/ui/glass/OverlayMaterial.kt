package com.nous.designsystem.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Optional product material. Null preserves the original Artefact rendering. */
@Immutable
data class OverlayMaterial(
    val wash: Color,
    val ink: Color,
    val accent: Color,
    val selected: Color,
    val edge: Color,
    val radius: Dp = 18.dp,
    val blur: Dp = 24.dp,
    val highlight: Float = 0.45f,
    val destructive: Color,
    val dialogRadius: Dp = radius,
    val sheetRadius: Dp = radius,
    val continuousDialog: Boolean = false,
)

val LocalOverlayMaterial = staticCompositionLocalOf<OverlayMaterial?> { null }

internal fun OverlayMaterial.style(base: GlassStyle) = base.copy(
    blur = maxOf(base.blur, 1f), tint = 1f, brightness = 0f,
    saturation = 1f, highlight = highlight,
)
