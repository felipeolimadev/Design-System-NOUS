package com.felipeserver.nous.designsystem.materials

import androidx.compose.ui.graphics.Color
import com.felipeserver.nous.designsystem.foundation.NousPalette
import com.felipeserver.nous.designsystem.spatial.SpatialArtProfile
import com.felipeserver.nous.designsystem.spatial.SpatialFinishPolicy
import com.felipeserver.nous.designsystem.spatial.SpatialLayer
import com.felipeserver.nous.designsystem.spatial.SpatialMaterial
import com.felipeserver.nous.designsystem.spatial.SpatialOpticalPolicy
import com.felipeserver.nous.designsystem.spatial.SpatialOpticalFinish

/** I01: shared immutable decision, independent of Android, Haze and resource ownership.
 * Capabilities are supplied by the current platform adapter, never inferred from a profile. */
internal data class Capabilities(val optical: Boolean, val procedural: Boolean,
    val sameHost: Boolean, val accelerated: Boolean, val lowMemory: Boolean)

internal data class BackdropRange(val minY: Float, val maxY: Float,
    val busy: Float, val generation: Long, val sampledAtMs: Long, val bounded: Boolean) {
    val valid: Boolean get() = bounded && minY.isFinite() && maxY.isFinite() &&
        minY in 0f..1f && maxY in minY..1f && busy.isFinite() && busy in 0f..1f &&
        generation >= 0L && sampledAtMs >= 0L
}

internal enum class Path { Solid, Procedural, Glass }
internal enum class RenderProfile { Classic, Spatial, Reference }

internal data class SurfaceIntent(
    val material: SpatialMaterial,
    val layer: SpatialLayer,
    val quality: NousOpticalQuality,
    val widthPx: Int,
    val heightPx: Int,
    val density: Float,
    val palette: NousPalette,
    val art: SpatialArtProfile,
    val profile: RenderProfile,
    val reduceTransparency: Boolean = false,
    val highContrast: Boolean = false,
    val estimatedBackdrop: Color? = null,
    val finishId: String = when (material) {
        SpatialMaterial.Paper -> if (layer == SpatialLayer.Canvas) "Smooth" else "FineGrain"
        SpatialMaterial.Porcelain -> "Satin"
        else -> "Default"
    },
)

internal data class RenderPlan(val path: Path, val finishId: String,
    val ink: Color, val protection: Float, val reason: String,
    val opticalFinish: SpatialOpticalFinish? = null)

internal const val NOUS_PROCEDURAL_PIXEL_LIMIT = 1_500_000L

/**
 * Pure I01 decision. Background is a caller-validated conservative envelope, not
 * a screenshot or an estimate certified by this function. I03 adds time/generation
 * validation and hysteresis before this boundary. Until then never retain an unsafe
 * plan from previous, and never treat estimatedBackdrop alone as a bounded image.
 *
 * Existing classic adapters keep their profile calibration. Spatial/Reference reuse
 * SpatialOpticalPolicy, including Balanced's single application and its scrim.
 */
@Suppress("UNUSED_PARAMETER")
internal fun resolvePlan(intent: SurfaceIntent, caps: Capabilities,
    background: BackdropRange?, previous: RenderPlan? = null): RenderPlan {
    val finish = SpatialFinishPolicy.resolve(intent.material, intent.layer, intent.palette, intent.art)
    val ink = finish.foreground
    fun solid(reason: String) = RenderPlan(Path.Solid, intent.finishId, ink, 1f, reason)
    if (intent.widthPx <= 0 || intent.heightPx <= 0 ||
        !intent.density.isFinite() || intent.density <= 0f) return solid("invalid-extent")
    val pixels = intent.widthPx.toLong() * intent.heightPx.toLong()
    val optical = intent.material == SpatialMaterial.Frost || intent.material == SpatialMaterial.Optical
    if (intent.reduceTransparency) return solid("reduce-transparency")
    if (!optical) {
        if (intent.quality != NousOpticalQuality.Full) return solid("quality")
        if (!caps.accelerated || !caps.procedural) return solid("procedural-unavailable")
        if (caps.lowMemory) return solid("low-memory")
        if (pixels > NOUS_PROCEDURAL_PIXEL_LIMIT) return solid("procedural-area")
        return RenderPlan(Path.Procedural, intent.finishId, ink, 1f, "procedural-eligible")
    }
    if (intent.layer != SpatialLayer.Navigation && intent.layer != SpatialLayer.Contextual)
        return solid("optical-layer")
    if (intent.quality == NousOpticalQuality.Opaque) return solid("quality")
    if (!caps.sameHost) return solid("no-same-host")
    if (!caps.accelerated || !caps.optical) return solid("optical-unavailable")
    if (caps.lowMemory && intent.quality == NousOpticalQuality.Full) return solid("low-memory")
    if (intent.highContrast) return solid("high-contrast")
    if (background?.valid != true) return solid("unknown-backdrop")
    // Preserve the legacy estimatedBackdrop compatibility gate if provided. A
    // bounded envelope is still required; the old caller color is not a live sample.
    if (intent.estimatedBackdrop != null &&
        !NousMaterialPolicy.allowsOptics(ink, intent.estimatedBackdrop)) return solid("contrast")
    // Existing safeScrim proves a conservative envelope over all opaque sRGB
    // backdrops; do not derive a lower veil from unverified lens output.
    val glass = if (intent.profile == RenderProfile.Classic) {
        // Keep the original Classic calibration. An unknown estimate is not
        // eligible even with an otherwise bounded source in the candidate.
        if (intent.estimatedBackdrop == null) return solid("unknown-estimate")
        val profile = if (intent.material == SpatialMaterial.Frost) NousOpticalProfile.Frost else NousOpticalProfile.Clear
        val decision = NousMaterialPolicy.resolve(profile, intent.quality, false)
        val minimum = SpatialOpticalPolicy.resolve(intent.material, intent.quality, intent.palette)
            ?: return solid("contrast")
        SpatialOpticalFinish(decision.material, decision.style, minimum.scrim)
    } else SpatialOpticalPolicy.resolve(intent.material, intent.quality, intent.palette)
        ?: return solid("contrast")
    val protection = if (intent.profile == RenderProfile.Reference && intent.material == SpatialMaterial.Frost)
        maxOf(.80f, glass.scrim.alpha) else glass.scrim.alpha
    return RenderPlan(Path.Glass, intent.finishId, ink, protection, "glass-eligible",
        glass.copy(scrim = glass.scrim.copy(alpha = protection)))
}
