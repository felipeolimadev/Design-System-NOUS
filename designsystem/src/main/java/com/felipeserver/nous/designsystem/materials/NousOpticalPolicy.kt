package com.felipeserver.nous.designsystem.materials

import android.app.ActivityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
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
    val decision = NousMaterialPolicy.resolve(profile, quality,
        LocalReduceTransparency.current || !NousMaterialPolicy.allowsOptics(foreground, estimatedBackdrop))
    if (decision.material == NousMaterial.Solid || decision.material == NousMaterial.Dense) {
        val ink = profile == NousOpticalProfile.Ink
        Surface(modifier, shape = NousShapes.pill,
            color = if (ink) NousDarkPalette.surface else NousColors.Surface,
            contentColor = if (ink) NousDarkPalette.ink else NousColors.Ink) { Box(content = content) }
    } else {
        CompositionLocalProvider(LocalNousGlassStyle provides decision.style, LocalNousOpticalQuality provides quality) {
            NousGlassSurface(modifier, decision.material, content = content)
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
