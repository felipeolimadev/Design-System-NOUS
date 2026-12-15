package com.nous.designsystem.ui.foundation

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur as backdropBlur
import com.nous.designsystem.ui.glass.*
import com.nous.designsystem.ui.theme.clear

/** Material intent, independent of product colors and adaptive quality. */
enum class NousMaterial { Editorial, StaticTranslucent, Frosted, Refractive }

internal fun resolveNousMaterial(requested: NousMaterial, opaque: Boolean, opticalSupported: Boolean): NousMaterial =
    when {
        opaque -> NousMaterial.Editorial
        !opticalSupported && (requested == NousMaterial.Frosted || requested == NousMaterial.Refractive) ->
            NousMaterial.Editorial
        else -> requested
    }

/**
 * Explicit, opt-in surface material. Editorial and StaticTranslucent never
 * read LocalBackdrop or create an optical draw modifier. Frosted only blurs;
 * Refractive uses the existing renderer. Reduction of transparency and Clean
 * appearance take precedence, as does a caller's additional opaque constraint.
 * No child backdrop host, semantics, elevation or interaction are added:
 * the caller supplies those separately. Existing Glass APIs are unchanged.
 */
@Composable
fun Modifier.nousMaterial(
    material: NousMaterial,
    shape: Shape,
    wash: Color = LocalNousThemeConfig.current.colors.surfaceWash ?: clear.glass,
    solidSurface: Color = clear.solidPanel,
    blur: Dp = 12.dp,
    styleOverride: GlassStyle? = null,
    forceOpaque: Boolean = false,
): Modifier {
    require(blur.value.isFinite() && blur.value >= 0f)
    val resolved = resolveNousMaterial(material, solidGlass || forceOpaque, Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
    if (resolved == NousMaterial.Editorial) {
        val color = if (solidSurface.isSpecified) solidSurface.copy(alpha = 1f) else clear.solidPanel
        return clip(shape).background(color)
    }
    if (resolved == NousMaterial.Refractive) {
        return glass(shape, wash = wash, blur = blur, styleOverride = styleOverride, solidSurface = solidSurface)
    }

    val style = performanceStyle(styleOverride ?: GlassSettings.style)
    val dark = clear.dark
    val rimAlpha = if (style.contour == GlassContour.None) 0f else style.edgeStrength.coerceIn(0f, 1f)
    val rim = Brush.verticalGradient(listOf(
        Color.White.copy(alpha = rimAlpha * if (dark) .16f else .70f),
        Color.White.copy(alpha = rimAlpha * if (dark) .03f else .18f),
    ))
    val optical = if (resolved == NousMaterial.Frosted && blur.value > 0f && style.blur > 0f) {
        val backdrop = LocalBackdrop.current
        this.drawPlainBackdrop(
            backdrop = backdrop, shape = { shape },
            effects = { backdropBlur(blur.toPx() * style.blur) },
        )
    } else this
    return optical.clip(shape)
        .background(if (wash.isSpecified) wash.glassTint(style) else Color.Transparent)
        .border(1.dp, rim, shape)
}
