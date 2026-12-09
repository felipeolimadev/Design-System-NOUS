package com.felipeserver.nous.designsystem.motion

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalView
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion

enum class NousMotionRole { Feedback, Selection, Expand, Navigation, Content }
@Composable
fun <T> nousMotionSpec(role: NousMotionRole): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else when (role) {
        NousMotionRole.Feedback -> tween(NousMotion.Fast, easing = FastOutSlowInEasing)
        NousMotionRole.Selection -> tween(NousMotion.Standard, easing = LinearOutSlowInEasing)
        NousMotionRole.Expand -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        NousMotionRole.Navigation -> tween(NousMotion.Slow, easing = FastOutSlowInEasing)
        NousMotionRole.Content -> tween(NousMotion.Standard, easing = FastOutSlowInEasing)
    }

enum class NousHaptic { Selection, Confirm, LongPress }
@Composable
fun rememberNousHaptics(enabled: Boolean = true): (NousHaptic) -> Unit {
    val view = LocalView.current
    return { type ->
        if (enabled && view.isHapticFeedbackEnabled) {
            view.performHapticFeedback(when (type) {
                NousHaptic.Selection -> HapticFeedbackConstants.CLOCK_TICK
                NousHaptic.Confirm -> if (android.os.Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK
                NousHaptic.LongPress -> HapticFeedbackConstants.LONG_PRESS
            })
        }
    }
}
