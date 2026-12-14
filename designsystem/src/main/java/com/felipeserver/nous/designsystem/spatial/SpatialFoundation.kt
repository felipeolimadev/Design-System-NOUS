package com.felipeserver.nous.designsystem.spatial

import android.graphics.Paint
import android.os.Build
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.felipeserver.nous.designsystem.foundation.*
import com.felipeserver.nous.designsystem.materials.*

/** Experimental, additive API. No changes to legacy theme defaults. */
enum class SpatialDirection { Editorial, Spatial, Tactile }
enum class SpatialMaterial { Paper, Porcelain, Frost, Optical, Graphite, Mineral }
enum class SpatialLayer { Canvas, Content, Navigation, Contextual, Transient }
val LocalSpatialDirection = staticCompositionLocalOf { SpatialDirection.Editorial }

/** Candidate direction profiles: shared brand, distinct emphasis. Values are
 * experimental until visual comparison and token review. */
@Immutable
data class SpatialArtProfile(val displaySize: Int, val displayLine: Int, val panelRadius: Int,
    val sectionGap: Int, val contentRadius: Int, val navigationElevation: Int, val technicalHeadlines: Boolean)

object SpatialArtPolicy {
    fun resolve(direction: SpatialDirection, profile: NousProductProfile): SpatialArtProfile {
        val candidate = when (direction) {
            SpatialDirection.Editorial -> SpatialArtProfile(
                NousGeneratedTokens.spatialEditorialDisplaySize,
                NousGeneratedTokens.spatialEditorialDisplayLine,
                NousGeneratedTokens.spatialEditorialPanelRadius,
                NousGeneratedTokens.spatialEditorialSectionGap,
                NousGeneratedTokens.spatialEditorialContentRadius,
                NousGeneratedTokens.spatialEditorialNavigationElevation,
                NousGeneratedTokens.spatialEditorialTechnicalHeadlines == 1)
            SpatialDirection.Spatial -> SpatialArtProfile(
                NousGeneratedTokens.spatialSpatialDisplaySize,
                NousGeneratedTokens.spatialSpatialDisplayLine,
                NousGeneratedTokens.spatialSpatialPanelRadius,
                NousGeneratedTokens.spatialSpatialSectionGap,
                NousGeneratedTokens.spatialSpatialContentRadius,
                NousGeneratedTokens.spatialSpatialNavigationElevation,
                NousGeneratedTokens.spatialSpatialTechnicalHeadlines == 1)
            SpatialDirection.Tactile -> SpatialArtProfile(
                NousGeneratedTokens.spatialTactileDisplaySize,
                NousGeneratedTokens.spatialTactileDisplayLine,
                NousGeneratedTokens.spatialTactilePanelRadius,
                NousGeneratedTokens.spatialTactileSectionGap,
                NousGeneratedTokens.spatialTactileContentRadius,
                NousGeneratedTokens.spatialTactileNavigationElevation,
                NousGeneratedTokens.spatialTactileTechnicalHeadlines == 1)
        }
        return when (profile) {
            NousProductProfile.Immersive -> candidate.copy(sectionGap = minOf(candidate.sectionGap, NousGeneratedTokens.spatialLimitsImmersiveGap))
            NousProductProfile.Utility -> candidate.copy(sectionGap = minOf(candidate.sectionGap, NousGeneratedTokens.spatialLimitsUtilityGap))
            else -> candidate
        }
    }
}
val LocalSpatialArtProfile = staticCompositionLocalOf { SpatialArtPolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial) }

object SpatialGeometry {
    val content = RoundedCornerShape(NousGeneratedTokens.spatialGeometryContentRadius.dp)
    val panel = RoundedCornerShape(NousGeneratedTokens.spatialGeometryPanelRadius.dp)
    val editorial = RoundedCornerShape(
        topStart = NousGeneratedTokens.spatialGeometryEditorialLargeRadius.dp,
        topEnd = NousGeneratedTokens.spatialGeometryEditorialSmallRadius.dp,
        bottomEnd = NousGeneratedTokens.spatialGeometryEditorialLargeRadius.dp,
        bottomStart = NousGeneratedTokens.spatialGeometryEditorialSmallRadius.dp)
    val capsule = RoundedCornerShape(NousGeneratedTokens.spatialGeometryCapsulePercent)
    val touch = NousGeneratedTokens.spatialGeometryTouchTarget.dp
    val gutter = NousGeneratedTokens.spatialGeometryGutter.dp
}
@Composable
fun OrganicSpatialTheme(profile: NousProductProfile, direction: SpatialDirection = SpatialDirection.Editorial,
    darkTheme: Boolean = isSystemInDarkTheme(), reduceTransparency: Boolean = false,
    reduceMotion: Boolean = false, content: @Composable () -> Unit) {
    NousProductTheme(profile, darkTheme, reduceTransparency, reduceMotion) {
        val roles = remember(direction, profile) { SpatialRolePolicy.resolve(direction, profile) }
        val art = roles.art
        val headingFont = if (art.technicalHeadlines) NousFonts.Interface else NousFonts.Editorial
        val type = NousEditorialTypography.copy(
            displaySmall = NousEditorialTypography.displaySmall.copy(fontFamily = headingFont,
                fontSize = art.displaySize.sp, lineHeight = art.displayLine.sp,
                fontWeight = if (art.technicalHeadlines) FontWeight.SemiBold else FontWeight.Normal),
            headlineLarge = NousEditorialTypography.headlineLarge.copy(fontFamily = headingFont),
            headlineMedium = NousEditorialTypography.headlineMedium.copy(fontFamily = headingFont),
            headlineSmall = NousEditorialTypography.headlineSmall.copy(fontFamily = headingFont))
        val panel = RoundedCornerShape(art.panelRadius.dp)
        val small = RoundedCornerShape(art.contentRadius.dp)
        CompositionLocalProvider(LocalSpatialDirection provides direction, LocalSpatialArtProfile provides art,
            LocalContentColor provides NousColors.Ink, LocalSpatialRoleProfile provides roles) {
            // Explicit candidate roles; legacy themes retain their mappings.
            val scheme = spatialColorScheme(MaterialTheme.colorScheme, darkTheme)
            MaterialTheme(colorScheme = scheme, typography = type,
                shapes = Shapes(extraSmall = small, small = small,
                    medium = if (direction == SpatialDirection.Editorial) SpatialGeometry.editorial else small,
                    large = panel, extraLarge = panel), content = content)
        }
    }
}
@Composable
fun SpatialSurface(material: SpatialMaterial, layer: SpatialLayer, modifier: Modifier = Modifier,
    estimatedBackdrop: Color? = null, content: @Composable BoxScope.() -> Unit) {
    // Explicit material specimens retain their old geometry, independent of role recommendations.
    val art = LocalSpatialArtProfile.current
    val overlay = layer == SpatialLayer.Navigation || layer == SpatialLayer.Contextual
    SpatialSurfaceImpl(material, layer, modifier, estimatedBackdrop,
        if (overlay) SpatialGeometry.capsule else RoundedCornerShape(art.panelRadius.dp), content)
}

/** Shared role chrome; callers who explicitly request a material remain unaffected. */
@Composable
internal fun SpatialRoleSurface(layer: SpatialLayer, modifier: Modifier = Modifier,
    estimatedBackdrop: Color? = null, content: @Composable BoxScope.() -> Unit) {
    val roles = LocalSpatialRoleProfile.current
    val radius = when (layer) {
        SpatialLayer.Navigation -> roles.navigationRadius
        SpatialLayer.Contextual -> roles.contextualRadius
        else -> roles.art.panelRadius
    }
    SpatialSurfaceImpl(roles.material(layer), layer, modifier, estimatedBackdrop,
        RoundedCornerShape(radius.dp), content)
}

@Composable
private fun SpatialSurfaceImpl(material: SpatialMaterial, layer: SpatialLayer, modifier: Modifier,
    estimatedBackdrop: Color?, shape: RoundedCornerShape, content: @Composable BoxScope.() -> Unit) {
    val quality = rememberNousOpticalQuality()
    val optical = material == SpatialMaterial.Frost || material == SpatialMaterial.Optical
    val allowedLayer = layer == SpatialLayer.Navigation || layer == SpatialLayer.Contextual
    val art = LocalSpatialArtProfile.current
    val finish = SpatialFinishPolicy.resolve(material, layer, NousColors.current, art)
    val foreground = finish.foreground
    val study = LocalNousRenderPlanStudy.current
    val measured = if (study) remember { mutableStateOf(IntSize.Zero) } else null
    val surfaceModifier = if (measured != null) modifier.onSizeChanged { measured.value = it } else modifier
    val plan = if (measured != null) {
        val size = measured.value
        val intent = SurfaceIntent(material, layer, quality, size.width, size.height,
            LocalDensity.current.density, NousColors.current, art, RenderProfile.Spatial,
            LocalReduceTransparency.current, LocalNousRenderHighContrast.current, estimatedBackdrop)
        val caps = rememberNousRenderCapabilities()
        val background = LocalNousRenderBackdrop.current
        val resolved = remember(intent, caps, background) { resolvePlan(intent, caps, background) }
        val observer = LocalNousRenderPlanObserver.current
        LaunchedEffect(resolved, observer) { observer?.invoke(resolved) }
        resolved
    } else null
    val glass = if (plan != null) plan.opticalFinish else if (optical && allowedLayer && isNousOpticalHostAvailable() &&
        NousMaterialPolicy.allowsOptics(foreground, estimatedBackdrop)) {
        SpatialOpticalPolicy.resolve(material, quality, NousColors.current)
    } else null
    if (glass != null) {
        CompositionLocalProvider(LocalContentColor provides foreground,
            LocalNousGlassStyle provides glass.style, LocalNousOpticalQuality provides quality) {
            val opticalContent: @Composable BoxScope.() -> Unit = {
                Box(Modifier.background(glass.scrim), propagateMinConstraints = true, content = content)
            }
            if (plan != null) NousResolvedGlassSurface(surfaceModifier, glass.material, shape, plan, opticalContent)
            else NousGlassSurface(surfaceModifier, glass.material, shape, opticalContent)
        }
    } else {
        val hardware=LocalView.current.isHardwareAccelerated
        val procedural=if (plan != null) plan.path == Path.Procedural
            else hardware && Build.VERSION.SDK_INT>=33 && quality==NousOpticalQuality.Full && !optical
        val dark=NousColors.Canvas.luminance()<.5f
        val finishName=when(material){SpatialMaterial.Paper->if(layer==SpatialLayer.Canvas)"Smooth" else "FineGrain";SpatialMaterial.Porcelain->"Satin";else->"Default"}
        Surface(surfaceModifier, shape = shape, color = finish.base, contentColor = foreground,
            border = finish.border?.let { BorderStroke(1.dp, it) },
            shadowElevation = finish.elevation.dp) {
            Box(Modifier.background(Brush.verticalGradient(listOf(finish.top, finish.base, finish.bottom)))
                .then(if(procedural) Modifier.drawWithCache {
                    // Large areas fall back to existing bounded solid finish; avoid unbounded GPU work.
                    val shader=if(size.width*size.height<=1500000f) SpatialProceduralMaterials.create(material,finishName,
                        dark,finish.base,foreground,foreground,density,size.width/density,size.height/density) else null
                    val paint=shader?.let { s->Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader=s } }
                    onDrawBehind { if(paint!=null)drawIntoCanvas { canvas->canvas.nativeCanvas.drawRect(0f,0f,size.width,size.height,paint) } }
                } else Modifier), content = content)
        }
    }
}
@Composable
fun SpatialEditorialHeader(index: String, title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LocalSpatialArtProfile.current.sectionGap.dp)) {
        Text(index, color = NousColors.Secondary, style = MaterialTheme.typography.labelSmall)
        Text(title, style = MaterialTheme.typography.displaySmall, color = NousColors.Ink)
        subtitle?.let { Text(it, color = NousColors.Secondary, style = MaterialTheme.typography.bodyLarge) }
    }
}
@Composable
fun SpatialMetadata(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(NousGeneratedTokens.spatialGeometryMetadataGap.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalContentColor.current.copy(alpha = .8f))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
    }
}
