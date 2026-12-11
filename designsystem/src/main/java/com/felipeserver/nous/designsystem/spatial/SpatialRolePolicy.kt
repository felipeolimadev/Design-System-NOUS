package com.felipeserver.nous.designsystem.spatial

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion
import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import com.felipeserver.nous.designsystem.foundation.NousGeneratedTokens
import com.felipeserver.nous.designsystem.motion.NousMotion

/** Experimental role policy. Keep SpatialArtProfile constructor and legacy themes unchanged.
 * Geometry is in dp; timing in milliseconds. Values remain P0 candidates. */
@Immutable
data class SpatialRoleProfile internal constructor(
    val art: SpatialArtProfile,
    val navigationMaterial: SpatialMaterial,
    val contextualMaterial: SpatialMaterial,
    val navigationRadius: Int,
    val contextualRadius: Int,
    val feedbackMillis: Int,
    val transitionMillis: Int,
    val expansionMillis: Int
) {
    fun material(layer: SpatialLayer): SpatialMaterial = when (layer) {
        SpatialLayer.Canvas -> SpatialMaterial.Paper
        SpatialLayer.Content, SpatialLayer.Transient -> SpatialMaterial.Porcelain
        SpatialLayer.Navigation -> navigationMaterial
        SpatialLayer.Contextual -> contextualMaterial
    }

    fun duration(role: SpatialMotionPhase, reducedMotion: Boolean = false): Int =
        if (reducedMotion) 0 else when (role) {
            SpatialMotionPhase.Feedback -> feedbackMillis
            SpatialMotionPhase.Transition -> transitionMillis
            SpatialMotionPhase.Expansion -> expansionMillis
        }
}

enum class SpatialMotionPhase { Feedback, Transition, Expansion }

object SpatialRolePolicy {
    fun resolve(direction: SpatialDirection, profile: NousProductProfile): SpatialRoleProfile {
        val art = SpatialArtPolicy.resolve(direction, profile)
        val base = when (direction) {
            SpatialDirection.Editorial -> SpatialRoleProfile(art,
                SpatialMaterial.Frost, SpatialMaterial.Frost,
                NousGeneratedTokens.spatialEditorialNavigationRadius,
                NousGeneratedTokens.spatialEditorialContextualRadius,
                NousGeneratedTokens.spatialEditorialFeedbackMillis,
                NousGeneratedTokens.spatialEditorialTransitionMillis,
                NousGeneratedTokens.spatialEditorialExpansionMillis)
            SpatialDirection.Spatial -> SpatialRoleProfile(art,
                SpatialMaterial.Frost, SpatialMaterial.Optical,
                NousGeneratedTokens.spatialSpatialNavigationRadius,
                NousGeneratedTokens.spatialSpatialContextualRadius,
                NousGeneratedTokens.spatialSpatialFeedbackMillis,
                NousGeneratedTokens.spatialSpatialTransitionMillis,
                NousGeneratedTokens.spatialSpatialExpansionMillis)
            SpatialDirection.Tactile -> SpatialRoleProfile(art,
                SpatialMaterial.Porcelain, SpatialMaterial.Porcelain,
                NousGeneratedTokens.spatialTactileNavigationRadius,
                NousGeneratedTokens.spatialTactileContextualRadius,
                NousGeneratedTokens.spatialTactileFeedbackMillis,
                NousGeneratedTokens.spatialTactileTransitionMillis,
                NousGeneratedTokens.spatialTactileExpansionMillis)
        }
        // Product constraints apply independently of direction. Never force optics
        // over a precision instrument or turn a dense workspace into a glass plane.
        return when (profile) {
            NousProductProfile.Immersive -> base.copy(
                navigationMaterial = SpatialMaterial.Porcelain,
                contextualMaterial = SpatialMaterial.Porcelain,
                navigationRadius = minOf(base.navigationRadius, NousGeneratedTokens.spatialLimitsImmersiveNavigationRadius),
                contextualRadius = minOf(base.contextualRadius, NousGeneratedTokens.spatialLimitsImmersiveContextualRadius))
            NousProductProfile.Workspace -> base.copy(
                navigationMaterial = SpatialMaterial.Porcelain,
                navigationRadius = minOf(base.navigationRadius, NousGeneratedTokens.spatialLimitsWorkspaceNavigationRadius))
            NousProductProfile.Utility -> base.copy(
                navigationRadius = minOf(base.navigationRadius, NousGeneratedTokens.spatialLimitsUtilityNavigationRadius),
                expansionMillis = minOf(base.expansionMillis, NousGeneratedTokens.spatialLimitsUtilityExpansionMillis))
            NousProductProfile.Editorial -> base
        }
    }
}

val LocalSpatialRoleProfile = staticCompositionLocalOf {
    SpatialRolePolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial)
}

@Composable
internal fun <T> spatialMotionSpec(phase: SpatialMotionPhase = SpatialMotionPhase.Transition): FiniteAnimationSpec<T> {
    val duration = LocalSpatialRoleProfile.current.duration(phase, LocalReduceMotion.current)
    return if (duration == 0) snap() else tween(duration, easing = NousMotion.easing)
}
