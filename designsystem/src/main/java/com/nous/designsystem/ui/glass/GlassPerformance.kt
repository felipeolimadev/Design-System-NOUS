// NOUS: opt-in render budget policy for Artefact/Backdrop surfaces.
package com.nous.designsystem.ui.glass

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.MessageQueue
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import com.kyant.backdrop.GlassShaderWarmup
import com.kyant.backdrop.throttleBackdrops
import kotlinx.coroutines.flow.collect

enum class GlassPerformanceProfile { Quality, Adaptive, Performance }

internal enum class GlassRenderTier { Full, Moving, Economy }

/** Only changes tiers after sustained missed budgets; a single slow frame cannot switch optics. */
internal class GlassFrameBudget {
    var pressured = false
        private set
    private var slow = 0
    private var fast = 0

    fun report(durationNanos: Long, budgetNanos: Long): Boolean {
        if (durationNanos <= 0 || budgetNanos <= 0) return pressured
        if (durationNanos > budgetNanos * 1.15) {
            fast = 0
            slow++
            if (slow >= 4) pressured = true
        } else {
            slow = 0
            fast++
            if (fast >= 12) pressured = false
        }
        return pressured
    }

    fun reset() { slow = 0; fast = 0; pressured = false }
}

internal fun resolveGlassTier(profile: GlassPerformanceProfile, moving: Boolean, pressured: Boolean) = when (profile) {
    GlassPerformanceProfile.Quality -> GlassRenderTier.Full
    GlassPerformanceProfile.Performance -> GlassRenderTier.Economy
    GlassPerformanceProfile.Adaptive -> if (pressured) GlassRenderTier.Economy else if (moving) GlassRenderTier.Moving else GlassRenderTier.Full
}

/** Never changes shape, wash, ink, selected contour, or accessibility preferences. */
internal fun GlassStyle.forRenderTier(tier: GlassRenderTier): GlassStyle = when (tier) {
    GlassRenderTier.Full -> this
    GlassRenderTier.Moving -> copy(refractionHeight = refractionHeight * 0.85f, refractionAmount = refractionAmount * 0.85f,
        chromaticAberration = false, depthEffect = false)
    GlassRenderTier.Economy -> copy(blur = blur * 0.8f, refractionHeight = refractionHeight * 0.65f,
        refractionAmount = refractionAmount * 0.65f, chromaticAberration = false, depthEffect = false)
}

internal class GlassPerformanceState(val profile: GlassPerformanceProfile) {
    private val motions = mutableSetOf<Any>()
    private var moving by mutableStateOf(false)
    var pressured by mutableStateOf(false)
    val tier: GlassRenderTier get() = resolveGlassTier(profile, moving, pressured)
    val throttle: Boolean get() = profile != GlassPerformanceProfile.Quality && moving

    fun setMoving(source: Any, active: Boolean) {
        if (active) motions.add(source) else motions.remove(source)
        moving = motions.isNotEmpty()
    }
}

private val LocalGlassPerformance = staticCompositionLocalOf<GlassPerformanceState?> { null }

/** Consumers that do not opt in retain the upstream visual behavior. */
@Composable
internal fun performanceStyle(base: GlassStyle): GlassStyle =
    base.forRenderTier(LocalGlassPerformance.current?.tier ?: GlassRenderTier.Full)

@Composable
fun Modifier.glassPerformanceThrottle(): Modifier {
    val state = LocalGlassPerformance.current ?: return this
    if (state.profile == GlassPerformanceProfile.Quality) return this
    return this.throttleBackdrops { state.throttle }
}

/** Call beside actual scroll/animation state, not per list item. Multiple sources may overlap. */
@Composable
fun GlassPerformanceMotion(moving: () -> Boolean) {
    val state = LocalGlassPerformance.current ?: return
    if (state.profile == GlassPerformanceProfile.Quality) return
    val source = remember { Any() }
    val current by rememberUpdatedState(moving)
    LaunchedEffect(state, source) {
        try { snapshotFlow { current() }.collect { state.setMoving(source, it) } }
        finally { state.setMoving(source, false) }
    }
}

/**
 * One host per window/scene. FrameMetrics is end-to-end frame timing, not GPU utilization.
 * Pressure falls back after 12 good frames or 700 ms without another late frame.
 */
@Composable
fun GlassPerformanceHost(
    profile: GlassPerformanceProfile = GlassPerformanceProfile.Adaptive,
    window: Window? = null,
    content: @Composable () -> Unit,
) {
    val state = remember(profile) { GlassPerformanceState(profile) }
    val inspection = LocalInspectionMode.current
    DisposableEffect(window, state, inspection) {
        val handler = Handler(Looper.getMainLooper())
        val budget = GlassFrameBudget()
        val recover = Runnable { budget.reset(); state.pressured = false }
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0L) {
                val refresh = window?.decorView?.display?.refreshRate?.takeIf { it >= 30f } ?: 60f
                val target = (1_000_000_000.0 / refresh).toLong()
                val duration = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                state.pressured = budget.report(duration, target)
                if (duration > target * 1.15) {
                    handler.removeCallbacks(recover)
                    handler.postDelayed(recover, 700L)
                }
            }
        }
        val registered = !inspection && window != null && profile == GlassPerformanceProfile.Adaptive &&
            runCatching { window.addOnFrameMetricsAvailableListener(listener, handler) }.isSuccess
        onDispose {
            if (registered) window?.removeOnFrameMetricsAvailableListener(listener)
            handler.removeCallbacks(recover)
        }
    }
    DisposableEffect(inspection) {
        val handler = Handler(Looper.getMainLooper())
        val queue = Looper.getMainLooper().queue
        var cancelled = false
        var idle: MessageQueue.IdleHandler? = null
        lateinit var schedule: Runnable
        schedule = Runnable {
            if (!cancelled) {
                idle = MessageQueue.IdleHandler {
                    idle = null
                    val more = runCatching { GlassShaderWarmup.next() }.getOrDefault(false)
                    if (more && !cancelled) handler.postDelayed(schedule, 32L)
                    false
                }
                queue.addIdleHandler(idle!!)
            }
        }
        if (!inspection && Build.VERSION.SDK_INT >= 33) handler.postDelayed(schedule, 250L)
        onDispose {
            cancelled = true
            handler.removeCallbacks(schedule)
            idle?.let { queue.removeIdleHandler(it) }
        }
    }
    CompositionLocalProvider(LocalGlassPerformance provides state, content = content)
}
