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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.felipeserver.nous.designsystem.materials.LocalNousRenderPlanStudy
import com.felipeserver.nous.designsystem.materials.LocalNousRenderBackdrop
import com.felipeserver.nous.designsystem.materials.LocalNousRenderHighContrast
import com.felipeserver.nous.designsystem.materials.LocalNousRenderPlanObserver
import com.felipeserver.nous.designsystem.materials.LocalReduceTransparency
import com.felipeserver.nous.designsystem.materials.SurfaceIntent
import com.felipeserver.nous.designsystem.materials.RenderProfile
import com.felipeserver.nous.designsystem.materials.resolvePlan
import com.felipeserver.nous.designsystem.materials.rememberNousRenderCapabilities
import com.felipeserver.nous.designsystem.materials.NousResolvedGlassSurface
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
    val study = LocalNousRenderPlanStudy.current
    val measured = if (study) remember { mutableStateOf(IntSize.Zero) } else null
    val surfaceModifier = if (measured != null) modifier.onSizeChanged { measured.value = it } else modifier
    val plan = if (measured != null) {
        val size = measured.value
        val intent = SurfaceIntent(material, SpatialLayer.Contextual, quality, size.width, size.height,
            LocalDensity.current.density, NousColors.current, LocalSpatialArtProfile.current,
            RenderProfile.Reference, LocalReduceTransparency.current, LocalNousRenderHighContrast.current)
        val caps = rememberNousRenderCapabilities()
        val background = LocalNousRenderBackdrop.current
        val resolved = remember(intent, caps, background) { resolvePlan(intent, caps, background) }
        val observer = LocalNousRenderPlanObserver.current
        LaunchedEffect(resolved, observer) { observer?.invoke(resolved) }
        resolved
    } else null
    val finish = if (plan != null) plan.opticalFinish
        else if (isNousOpticalHostAvailable()) SpatialOpticalPolicy.resolve(material, quality, NousColors.current) else null
    if (onModeResolved != null) SideEffect {
        onModeResolved(if (finish == null) NousGlassMode.Solid else NousGlassMode.Optical)
    }
    if (finish == null) {
        Box(surfaceModifier.clip(shape).background(NousColors.Surface).border(1.dp, NousColors.Border, shape),
            propagateMinConstraints = true, content = content)
    } else {
        CompositionLocalProvider(
            LocalNousGlassStyle provides finish.style,
            LocalNousOpticalQuality provides quality,
            LocalNousReferenceOptics provides true,
        ) {
            val opticalContent: @Composable BoxScope.() -> Unit = {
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
            if (plan != null) NousResolvedGlassSurface(surfaceModifier, finish.material, shape, plan, opticalContent)
            else NousGlassSurface(surfaceModifier, finish.material, shape, opticalContent)
        }
    }
}
