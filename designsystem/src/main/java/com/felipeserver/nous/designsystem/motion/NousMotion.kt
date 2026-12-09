package com.felipeserver.nous.designsystem.motion

import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion

object NousMotion {
    const val Fast = 120
    const val Standard = 220
    const val Slow = 320
    val easing = FastOutSlowInEasing
    @Composable fun <T> standard(): FiniteAnimationSpec<T> =
        if (LocalReduceMotion.current) snap() else tween(Standard, easing = easing)
}
