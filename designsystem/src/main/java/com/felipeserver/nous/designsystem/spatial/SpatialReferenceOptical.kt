package com.felipeserver.nous.designsystem.spatial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.NousColors
import com.felipeserver.nous.designsystem.materials.LocalNousGlassStyle
import com.felipeserver.nous.designsystem.materials.NousGlassMode
import com.felipeserver.nous.designsystem.materials.LocalNousOpticalQuality
import com.felipeserver.nous.designsystem.materials.LocalNousReferenceOptics
import com.felipeserver.nous.designsystem.materials.NousGlassSurface
import com.felipeserver.nous.designsystem.materials.NousOpticalQuality
import com.felipeserver.nous.designsystem.materials.isNousOpticalHostAvailable

/** Experimental specimen only. Production role defaults and public component geometry stay unchanged. */
@Composable
fun SpatialReferenceOpticalSurface(
    material: SpatialMaterial,
    quality: NousOpticalQuality,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) = SpatialReferenceOpticalSurface(material, quality, modifier, onModeResolved = null, content = content)

/** Reports the resolved rendering branch without including diagnostics in accessibility content. */
@Composable
fun SpatialReferenceOpticalSurface(
    material: SpatialMaterial,
    quality: NousOpticalQuality,
    modifier: Modifier = Modifier,
    onModeResolved: ((NousGlassMode) -> Unit)?,
    content: @Composable BoxScope.() -> Unit
) {
    require(material == SpatialMaterial.Frost || material == SpatialMaterial.Optical)
    val shape = RoundedCornerShape(18.dp)
    val available = isNousOpticalHostAvailable()
    val finish = if (available) SpatialOpticalPolicy.resolve(material, quality, NousColors.current) else null
    if (onModeResolved != null) SideEffect {
        onModeResolved(if (finish == null) NousGlassMode.Solid else NousGlassMode.Optical)
    }
    if (finish == null) {
        Box(modifier.clip(shape).background(NousColors.Surface).border(1.dp, NousColors.Border, shape),
            propagateMinConstraints = true, content = content)
    } else {
        CompositionLocalProvider(
            LocalNousGlassStyle provides finish.style,
            LocalNousOpticalQuality provides quality,
            LocalNousReferenceOptics provides true,
        ) {
            NousGlassSurface(modifier, finish.material, shape) {
                val scrim = if (material == SpatialMaterial.Frost) {
                    finish.scrim.copy(alpha = maxOf(finish.scrim.alpha, .80f))
                } else finish.scrim
                Box(Modifier.matchParentSize().background(scrim))
                val dark = NousColors.Canvas.luminance() < .5f
                Box(Modifier.matchParentSize().border(1.dp, Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = if (dark) .25f else if (material == SpatialMaterial.Optical) .65f else .36f),
                    Color.Black.copy(alpha = if (material == SpatialMaterial.Optical) .18f else .08f)
                )), shape))
                content()
            }
        }
    }
}
