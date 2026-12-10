package com.felipeserver.nous.designsystem.spatial

import androidx.compose.foundation.BorderStroke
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
            SpatialDirection.Editorial -> SpatialArtProfile(38, 46, 24, 12, 12, 2, false)
            SpatialDirection.Spatial -> SpatialArtProfile(34, 42, 32, 10, 18, 4, false)
            SpatialDirection.Tactile -> SpatialArtProfile(32, 40, 20, 8, 10, 3, true)
        }
        return when (profile) {
            NousProductProfile.Immersive -> candidate.copy(sectionGap = minOf(candidate.sectionGap, 8))
            NousProductProfile.Utility -> candidate.copy(sectionGap = minOf(candidate.sectionGap, 10))
            else -> candidate
        }
    }
}
val LocalSpatialArtProfile = staticCompositionLocalOf { SpatialArtPolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial) }

object SpatialGeometry {
    val content = RoundedCornerShape(12.dp)
    val panel = RoundedCornerShape(28.dp)
    val editorial = RoundedCornerShape(topStart = 30.dp, topEnd = 12.dp, bottomEnd = 30.dp, bottomStart = 12.dp)
    val capsule = RoundedCornerShape(50)
    val touch = 48.dp
    val gutter = 20.dp
}
@Composable
fun OrganicSpatialTheme(profile: NousProductProfile, direction: SpatialDirection = SpatialDirection.Editorial,
    darkTheme: Boolean = isSystemInDarkTheme(), reduceTransparency: Boolean = false,
    reduceMotion: Boolean = false, content: @Composable () -> Unit) {
    NousProductTheme(profile, darkTheme, reduceTransparency, reduceMotion) {
        val art = remember(direction, profile) { SpatialArtPolicy.resolve(direction, profile) }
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
            LocalContentColor provides NousColors.Ink) {
            MaterialTheme(colorScheme = MaterialTheme.colorScheme, typography = type,
                shapes = Shapes(extraSmall = small, small = small,
                    medium = if (direction == SpatialDirection.Editorial) SpatialGeometry.editorial else small,
                    large = panel, extraLarge = panel), content = content)
        }
    }
}
@Composable
fun SpatialSurface(material: SpatialMaterial, layer: SpatialLayer, modifier: Modifier = Modifier,
    estimatedBackdrop: Color? = null, content: @Composable BoxScope.() -> Unit) {
    val quality = rememberNousOpticalQuality()
    val optical = material == SpatialMaterial.Frost || material == SpatialMaterial.Optical
    val allowedLayer = layer == SpatialLayer.Navigation || layer == SpatialLayer.Contextual
    val art = LocalSpatialArtProfile.current
    val shape = if (allowedLayer) SpatialGeometry.capsule else RoundedCornerShape(art.panelRadius.dp)
    val dark = NousColors.Canvas.luminance() < .5f
    val foreground = when (material) {
        SpatialMaterial.Graphite -> NousDarkPalette.ink
        SpatialMaterial.Mineral -> if (dark) NousDarkPalette.canvas else NousLightPalette.surface
        else -> NousColors.Ink
    }
    val background = when (material) {
        SpatialMaterial.Paper -> NousColors.Canvas
        SpatialMaterial.Graphite -> NousDarkPalette.surface
        SpatialMaterial.Mineral -> NousColors.Olive
        else -> NousColors.Surface
    }
    if (optical && allowedLayer && quality != NousOpticalQuality.Opaque &&
        NousMaterialPolicy.allowsOptics(foreground, estimatedBackdrop)) {
        CompositionLocalProvider(LocalContentColor provides foreground) {
            NousOpticalSurface(if (material == SpatialMaterial.Frost) NousOpticalProfile.Frost else NousOpticalProfile.Clear,
                modifier, quality, estimatedBackdrop, content)
        }
    } else {
        Surface(modifier, shape = shape, color = background, contentColor = foreground,
            border = if (material == SpatialMaterial.Mineral || material == SpatialMaterial.Graphite) null else BorderStroke(1.dp, NousColors.Border),
            shadowElevation = if (allowedLayer) art.navigationElevation.dp else 0.dp) { Box(content = content) }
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalContentColor.current.copy(alpha = .8f))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = NousFonts.Technical))
    }
}
