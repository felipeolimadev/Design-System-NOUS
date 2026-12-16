package com.nous.designsystem.ui.glass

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
