package com.felipeserver.nous.designsystem.materials

import android.app.ActivityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.felipeserver.nous.designsystem.spatial.*
import com.felipeserver.nous.designsystem.foundation.*

enum class NousOpticalProfile { Paper, Frost, Clear, Dense, Ink }
enum class NousOpticalQuality { Full, Balanced, Opaque }
internal val LocalNousOpticalQuality = staticCompositionLocalOf<NousOpticalQuality?> { null }
@Immutable
data class NousOpticalDecision(val material: NousMaterial, val style: NousGlassStyle)
object NousMaterialPolicy {
    fun resolve(profile: NousOpticalProfile, quality: NousOpticalQuality, reduceTransparency: Boolean): NousOpticalDecision {
        val base = when (profile) {
            NousOpticalProfile.Paper, NousOpticalProfile.Ink -> NousOpticalDecision(NousMaterial.Solid, NousGlassStyle(0f, 0f))
            NousOpticalProfile.Frost -> NousOpticalDecision(NousMaterial.Regular, NousGlassStyle(.82f, .25f))
            NousOpticalProfile.Clear -> NousOpticalDecision(NousMaterial.Thin, NousGlassStyle(.45f, .35f))
            NousOpticalProfile.Dense -> NousOpticalDecision(NousMaterial.Dense, NousGlassStyle(0f, 0f))
        }
        return when {
            reduceTransparency || quality == NousOpticalQuality.Opaque -> base.copy(material = NousMaterial.Solid)
            quality == NousOpticalQuality.Balanced -> base.copy(style = NousGlassStyle(base.style.diffusion * .8f, base.style.refraction * .5f))
            else -> base
        }
    }
    // Unknown or insufficient contrast uses a solid material; a caller-provided color is not a live GPU sample.
    fun allowsOptics(foreground: Color, estimatedBackdrop: Color?): Boolean =
        estimatedBackdrop != null && NousSemantic.contrast(foreground, estimatedBackdrop) >= 4.5f
}

@Composable
fun NousOpticalSurface(profile: NousOpticalProfile, modifier: Modifier = Modifier,
    quality: NousOpticalQuality = NousOpticalQuality.Balanced,
    estimatedBackdrop: Color? = null, content: @Composable BoxScope.() -> Unit) {
    val foreground = NousColors.Ink
    val study = LocalNousRenderPlanStudy.current
    val measured = if (study) remember { mutableStateOf(IntSize.Zero) } else null
    val surfaceModifier = if (measured != null) modifier.onSizeChanged { measured.value = it } else modifier
    // Classic retains its own presets and always uses the legacy estimate gate
    // in addition to the candidate's conservative envelope.
    val plan = if (measured != null && (profile == NousOpticalProfile.Frost || profile == NousOpticalProfile.Clear)) {
        val size = measured.value
        val material = if (profile == NousOpticalProfile.Frost) SpatialMaterial.Frost else SpatialMaterial.Optical
        val intent = SurfaceIntent(material, SpatialLayer.Contextual, quality, size.width, size.height,
            LocalDensity.current.density, NousColors.current, LocalSpatialArtProfile.current,
            RenderProfile.Classic, LocalReduceTransparency.current, LocalNousRenderHighContrast.current, estimatedBackdrop)
        val caps = rememberNousRenderCapabilities()
        val background = LocalNousRenderBackdrop.current
        val resolved = remember(intent, caps, background) { resolvePlan(intent, caps, background) }
        val observer = LocalNousRenderPlanObserver.current
        LaunchedEffect(resolved, observer) { observer?.invoke(resolved) }
        resolved
    } else null
    val decision = if (plan == null) NousMaterialPolicy.resolve(profile, quality,
        LocalReduceTransparency.current || !NousMaterialPolicy.allowsOptics(foreground, estimatedBackdrop))
    else plan.opticalFinish?.let { NousOpticalDecision(it.material, it.style) }
        ?: NousOpticalDecision(NousMaterial.Solid, NousGlassStyle(0f, 0f))
    if (decision.material == NousMaterial.Solid || decision.material == NousMaterial.Dense) {
        val ink = profile == NousOpticalProfile.Ink
        Surface(surfaceModifier, shape = NousShapes.pill,
            color = if (ink) NousDarkPalette.surface else NousColors.Surface,
            contentColor = if (ink) NousDarkPalette.ink else NousColors.Ink) { Box(content = content) }
    } else {
        CompositionLocalProvider(LocalNousGlassStyle provides decision.style, LocalNousOpticalQuality provides quality) {
            if (plan != null) {
                NousResolvedGlassSurface(surfaceModifier, decision.material, NousShapes.pill, plan) {
                    Box(Modifier.background(NousColors.Surface.copy(alpha = plan.protection)),
                        propagateMinConstraints = true, content = content)
                }
            } else NousGlassSurface(surfaceModifier, decision.material, content = content)
        }
    }
}

@Composable
fun rememberNousOpticalQuality(): NousOpticalQuality {
    val context = LocalContext.current
    val reduce = LocalReduceTransparency.current
    return remember(context, reduce) {
        val lowRam = context.getSystemService(ActivityManager::class.java)?.isLowRamDevice ?: true
        when {
            reduce || android.os.Build.VERSION.SDK_INT < 33 -> NousOpticalQuality.Opaque
            lowRam -> NousOpticalQuality.Balanced
            else -> NousOpticalQuality.Full
        }
    }
}
