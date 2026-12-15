package com.felipeserver.nous.designsystem.materials

import android.os.Build
import android.app.ActivityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.*
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile
import dev.chrisbanes.haze.glass.hazeGlass

@Immutable
data class NousGlassStyle(val diffusion: Float = .72f, val refraction: Float = .35f) {
    init { require(diffusion in 0f..1f && refraction in 0f..1f) }
}
enum class NousMaterial { Solid, Regular, Thin, Dense }
enum class NousGlassMode { Solid, Optical }
val LocalReduceTransparency = staticCompositionLocalOf { false }
internal val LocalNousGlassStyle = staticCompositionLocalOf { NousGlassStyle() }
internal val LocalNousReferenceOptics = staticCompositionLocalOf { false }
private val LocalNousHazeState = staticCompositionLocalOf<HazeState?> { null }

// I01 candidate only. The existing public profiles remain the A control.
internal val LocalNousRenderPlanStudy = staticCompositionLocalOf { false }
internal val LocalNousRenderBackdrop = staticCompositionLocalOf<BackdropRange?> { null }
internal val LocalNousRenderHighContrast = staticCompositionLocalOf { false }
internal val LocalNousRenderPlanObserver = staticCompositionLocalOf<((RenderPlan) -> Unit)?> { null }
private val LocalNousRenderHostIdentity = staticCompositionLocalOf<Any?> { null }

// Use a conservative API 33 floor for the optical path; older devices receive a solid fallback.
internal fun resolveGlassMode(material: NousMaterial, reduce: Boolean, opticalAvailable: Boolean): NousGlassMode = when {
    reduce || material == NousMaterial.Solid -> NousGlassMode.Solid
    material == NousMaterial.Dense -> NousGlassMode.Solid // Separate windows cannot sample the host reliably.
    opticalAvailable -> NousGlassMode.Optical
    else -> NousGlassMode.Solid
}
@Composable
private fun canSample() = Build.VERSION.SDK_INT >= 33 && !LocalReduceTransparency.current &&
    !LocalInspectionMode.current && LocalView.current.isHardwareAccelerated

/** Internal capability check for experimental callers. A missing host must
 * use the caller's own opaque finish, not a generic glass fallback. */
@Composable
internal fun isNousOpticalHostAvailable(): Boolean =
    LocalNousHazeState.current != null && canSample()

@Composable
private fun currentNousRenderHostIdentity(): Any? = LocalView.current

/** Android capability boundary. A different Compose view/window is conservatively
 * not the same source plane. The candidate never captures a Popup. */
@Composable
internal fun rememberNousRenderCapabilities(): Capabilities {
    val context = LocalContext.current
    val supported = Build.VERSION.SDK_INT >= 33 && !LocalInspectionMode.current
    val identity = currentNousRenderHostIdentity()
    val lowMemory = remember(context) {
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice ?: true
    }
    return Capabilities(optical = supported, procedural = supported,
        sameHost = LocalNousHazeState.current != null && identity != null &&
            identity === LocalNousRenderHostIdentity.current,
        accelerated = LocalView.current.isHardwareAccelerated, lowMemory = lowMemory)
}

/** Place scrollable content in background; place floating controls in content, outside the sampled source. */
@Composable
fun NousGlassHost(modifier: Modifier = Modifier, background: @Composable BoxScope.() -> Unit,
                  content: @Composable BoxScope.() -> Unit) {
    val state = if (canSample()) rememberHazeState() else null
    val identity = if (LocalNousRenderPlanStudy.current && state != null) currentNousRenderHostIdentity() else null
    Box(modifier) {
        Box(Modifier.fillMaxSize().then(if (state != null) Modifier.hazeSource(state) else Modifier), content = background)
        CompositionLocalProvider(LocalNousHazeState provides state,
            LocalNousRenderHostIdentity provides identity) { content() }
    }
}

@Composable
private fun opticalEffect(state: HazeState, shape: RoundedCornerShape, material: NousMaterial): Modifier {
    val settings = LocalNousGlassStyle.current
    val strength = settings.refraction
    val reference = LocalNousReferenceOptics.current
    val frost = when {
        !reference -> (1f + settings.diffusion * 18f).dp
        material == NousMaterial.Thin -> (2f + settings.diffusion * 40f).dp
        else -> (settings.diffusion * 16f).dp
    }
    val displacement = (strength * if (reference) 2.75f else 34f).dp
    val colorSpread = if (reference) 0f else strength * .5f
    val canvas = NousColors.Canvas
    val dark = canvas.luminance() < .5f
    val veil = NousColors.GlassVeil.copy(alpha = (if (material == NousMaterial.Thin) .07f else .11f) + settings.diffusion * .14f)
    val fallback = NousColors.Surface
    val style = remember(shape, canvas, veil, material, strength, frost, displacement, colorSpread, fallback, reference) {
        val regularOptics = GlassOptics.regular
        val profile = when {
            !reference -> regularOptics.refractionProfile
            material == NousMaterial.Thin -> RefractionProfile.Edge(6.dp)
            else -> RefractionProfile.Edge(4.dp)
        }
        GlassStyle.regular.then {
            shape(shape)
            backgroundColor(canvas)
            tint(veil)
            fallbackColor(fallback)
            whitePoint(if (dark) -.23f else .55f)
            contrast(if (dark) -.31f else 0f)
            ambientResponse(if (dark) .08f else .15f)
            specularIntensity(if (dark) .38f else .48f)
            chromaMultiplier(if (dark) 1.25f else 1.5f)
            rimHighlight(if (dark) .25f else .7f, 1.dp, 0f)
            optics(regularOptics.copy(
                blurRadius = OpticalSizeValue.Fixed(frost),
                refractionStrength = strength,
                refractionDisplacement = displacement,
                refractionProfile = profile,
            ))
            chromaticAberrationStrength(colorSpread)
        }
    }
    val performance = when (LocalNousOpticalQuality.current) {
        NousOpticalQuality.Full -> HazePerformanceMode.Quality
        NousOpticalQuality.Balanced -> HazePerformanceMode.Balanced
        NousOpticalQuality.Opaque, null -> HazePerformanceMode.Default
    }
    // Reuse the same modifier and source input for unchanged optical parameters.
    return remember(state, style, performance) {
        Modifier.hazeGlass(input = HazeInput.Sources(state), style = style, performanceMode = performance)
    }
}

@Composable
fun NousGlassSurface(modifier: Modifier = Modifier, material: NousMaterial = NousMaterial.Regular,
                     shape: RoundedCornerShape = NousShapes.pill, content: @Composable BoxScope.() -> Unit) =
    NousGlassSurfaceImpl(modifier, material, shape, null, content)

/** The already-resolved candidate plan applies only to this surface, never descendants. */
@Composable
internal fun NousResolvedGlassSurface(modifier: Modifier, material: NousMaterial,
    shape: RoundedCornerShape, plan: RenderPlan, content: @Composable BoxScope.() -> Unit) =
    NousGlassSurfaceImpl(modifier, material, shape, plan, content)

@Composable
private fun NousGlassSurfaceImpl(modifier: Modifier, material: NousMaterial,
    shape: RoundedCornerShape, plan: RenderPlan?, content: @Composable BoxScope.() -> Unit) {
    val state = LocalNousHazeState.current
    val mode = if (plan != null) {
        if (plan.path == Path.Glass && state != null) NousGlassMode.Optical else NousGlassMode.Solid
    } else resolveGlassMode(material, LocalReduceTransparency.current, state != null && canSample())
    val decoration = if (mode == NousGlassMode.Optical && state != null) opticalEffect(state, shape, material)
        else Modifier.background(NousColors.Surface).border(1.dp, NousColors.Border, shape)
    Box(modifier.shadow(NousElevation.floating, shape).clip(shape).then(decoration),
        propagateMinConstraints = true, content = content)
}
