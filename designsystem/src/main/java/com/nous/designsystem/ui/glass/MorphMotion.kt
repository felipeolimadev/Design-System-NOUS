package com.nous.designsystem.ui.glass

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** A scoped preference for morphing menus, independent of optical quality. */
enum class NousMorphMotion { FollowSystem, Reduced }

val LocalNousMorphMotion = staticCompositionLocalOf { NousMorphMotion.FollowSystem }

/** Does not write settings or change the motion of other component families. */
@Composable
fun ProvideNousMorphMotion(preference: NousMorphMotion, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousMorphMotion provides preference, content = content)
}

internal fun shouldReduceMorph(preference: NousMorphMotion, systemAnimationsOff: Boolean): Boolean =
    preference == NousMorphMotion.Reduced || systemAnimationsOff

/** Freeze the choice for one surface lifetime, before entering the overlay portal. */
@Composable
internal fun rememberReducedMorph(): Boolean {
    val preference = LocalNousMorphMotion.current
    val context = LocalContext.current
    return remember { shouldReduceMorph(preference, SystemAccessibility.animationsOff(context)) }
}

/** Artistic character, separate from accessibility and optical quality. Legacy is ABI-compatible opt-out. */
enum class NousMorphCharacter { Legacy, Precise }

val LocalNousMorphCharacter = staticCompositionLocalOf { NousMorphCharacter.Legacy }

/** Scope a precise, critically damped menu morph without rewriting saved motion preferences. */
@Composable
fun ProvideNousMorphCharacter(character: NousMorphCharacter, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousMorphCharacter provides character, content = content)
}

/** Capture before entering the portal; changing a preference cannot restart an active surface. */
@Composable
internal fun rememberMorphCharacter(): NousMorphCharacter {
    val character = LocalNousMorphCharacter.current
    return remember { character }
}

internal fun morphCharacterSpring(
    character: NousMorphCharacter,
    legacy: SpringSpec<Float>,
    preciseStiffness: Float,
): SpringSpec<Float> = if (character == NousMorphCharacter.Legacy) legacy
else spring(dampingRatio = 1f, stiffness = preciseStiffness, visibilityThreshold = .0005f)
