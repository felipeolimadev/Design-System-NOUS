package com.felipeserver.nous.designsystem.motion

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.time.TimeSource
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

internal val LocalNousAcceptedHapticStudy = staticCompositionLocalOf { false }
internal data class PendingPulse<T>(val id: Long, val from: T, val expected: T,
    val eventTime: Long, val kind: NousHaptic, val step: Boolean)

/** A local ephemeral intention, not domain state. Monotonic time is injected
 * for deterministic tests. No timer, persistent queue, or actuator in the core. */
internal class NousPulseGate<T>(private val now: () -> Long) {
    private var pending: PendingPulse<T>? = null
    private var sequence = 0L
    private var lastStep: Long? = null

    fun propose(from: T, expected: T, kind: NousHaptic, step: Boolean = false) {
        pending = if (from == expected) null else PendingPulse(++sequence, from, expected, now(), kind, step)
    }

    fun cancel() { pending = null }

    fun accept(actual: T, enabled: Boolean): NousHaptic? {
        val request = pending ?: return null
        val time = now()
        val elapsed = time - request.eventTime
        if (!enabled || elapsed !in 0L..250L ||
            (actual != request.expected && actual != request.from)) {
            cancel()
            return null
        }
        if (actual != request.expected) return null
        cancel()
        if (request.step) {
            val previous = lastStep
            if (previous != null && time - previous < 60L) return null
            lastStep = time
        }
        return request.kind
    }
}

@Composable
internal fun <T> rememberNousPulseGate(actual: T, enabled: Boolean,
    dispatch: (NousHaptic) -> Unit): NousPulseGate<T> {
    val gate = remember {
        val origin = TimeSource.Monotonic.markNow()
        NousPulseGate<T> { origin.elapsedNow().inWholeMilliseconds }
    }
    SideEffect { gate.accept(actual, enabled)?.let(dispatch) }
    return gate
}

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
