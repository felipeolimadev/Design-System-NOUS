// NOUS: opt-in render budget policy for Artefact/Backdrop surfaces.
package com.nous.designsystem.ui.glass

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.MessageQueue
import android.os.PowerManager
import android.os.SystemClock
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
    var thermalPressured by mutableStateOf(false)
    var thermalStatus by mutableStateOf<Int?>(null)
    val tier: GlassRenderTier get() = resolveGlassTier(profile, moving, pressured || thermalPressured)
    val throttle: Boolean get() = profile != GlassPerformanceProfile.Quality && moving

    fun setMoving(source: Any, active: Boolean) {
        if (active) motions.add(source) else motions.remove(source)
        moving = motions.isNotEmpty()
    }
}

private val LocalGlassPerformance = staticCompositionLocalOf<GlassPerformanceState?> { null }

/** Observable quality level for diagnostics; not a request to change render policy. */
enum class GlassQualityLevel { Full, Moving, Economy }

/** Read inside a performance host. Without a host the original full-quality path is used. */
@Composable
fun currentGlassQualityLevel(): GlassQualityLevel = when (LocalGlassPerformance.current?.tier) {
    GlassRenderTier.Moving -> GlassQualityLevel.Moving
    GlassRenderTier.Economy -> GlassQualityLevel.Economy
    else -> GlassQualityLevel.Full
}

/** Explicit Performance is a user policy, unlike temporary Adaptive pressure. */
@Composable
internal fun explicitGlassPerformance(): Boolean =
    LocalGlassPerformance.current?.profile == GlassPerformanceProfile.Performance

/**
 * Emit the initial level and subsequent observed transitions, outside composition.
 * Snapshot coalescing may omit intermediate transitions within one snapshot.
 * No listener or mutable global state is added to hosts without this observer.
 */
@Composable
fun ObserveGlassQuality(onLevel: (GlassQualityLevel) -> Unit) {
    val state = LocalGlassPerformance.current
    val latest by rememberUpdatedState(onLevel)
    LaunchedEffect(state) {
        snapshotFlow {
            when (state?.tier) {
                GlassRenderTier.Moving -> GlassQualityLevel.Moving
                GlassRenderTier.Economy -> GlassQualityLevel.Economy
                else -> GlassQualityLevel.Full
            }
        }.collect { latest(it) }
    }
}

/** Thermal signal exposed only when a thermal-aware host has a valid Android reading. */
@Composable
fun currentGlassThermalStatus(): Int? = LocalGlassPerformance.current?.thermalStatus

@Composable
fun currentGlassThermalPressure(): Boolean = LocalGlassPerformance.current?.thermalPressured ?: false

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
    GlassPerformanceHostImpl(profile, window, deadlineAware = false, thermalAware = false, content = content)
}

/**
 * Experimental opt-in Adaptive host using observed HWUI deadlines on Android 12+.
 * No deadline evidence on older releases; motion adaptation remains available.
 * Quality and Performance retain their existing tier behavior.
 */
@Composable
fun GlassDeadlinePerformanceHost(
    profile: GlassPerformanceProfile = GlassPerformanceProfile.Adaptive,
    window: Window? = null,
    content: @Composable () -> Unit,
) {
    GlassPerformanceHostImpl(profile, window, deadlineAware = true, thermalAware = false, content = content)
}

/**
 * Optional thermal constraint for the experimental deadline host.
 * Only Adaptive reacts to thermal pressure; Quality and Performance remain fixed.
 */
enum class GlassThermalPolicy { Ignore, ReduceAtSevere }

@Composable
fun GlassDeadlinePerformanceHost(
    thermalPolicy: GlassThermalPolicy,
    profile: GlassPerformanceProfile = GlassPerformanceProfile.Adaptive,
    window: Window? = null,
    content: @Composable () -> Unit,
) {
    GlassPerformanceHostImpl(profile, window, deadlineAware = true,
        thermalAware = thermalPolicy == GlassThermalPolicy.ReduceAtSevere, content = content)
}

@Composable
private fun GlassPerformanceHostImpl(
    profile: GlassPerformanceProfile,
    window: Window?,
    deadlineAware: Boolean,
    thermalAware: Boolean,
    content: @Composable () -> Unit,
) {
    val state = remember(profile, deadlineAware, thermalAware) { GlassPerformanceState(profile) }
    val inspection = LocalInspectionMode.current
    DisposableEffect(window, state, inspection, deadlineAware) {
        val handler = Handler(Looper.getMainLooper())
        val budget = GlassFrameBudget()
        val deadlineBudget = DeadlinePressure()
        val recover = Runnable { budget.reset(); deadlineBudget.reset(); state.pressured = false }
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0L) {
                val duration = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                val late = if (deadlineAware) {
                    if (Build.VERSION.SDK_INT >= 31) {
                        // Use a single identity domain throughout the host lifetime.
                        // Vsync ID is available on API 36; on earlier versions use actual vsync timestamp.
                        val identity = if (Build.VERSION.SDK_INT >= 36)
                            metrics.getMetric(FrameMetrics.FRAME_TIMELINE_VSYNC_ID)
                        else metrics.getMetric(FrameMetrics.VSYNC_TIMESTAMP)
                        val decision = deadlineBudget.offer(
                            DeadlinePressure.Frame(identity, duration, metrics.getMetric(FrameMetrics.DEADLINE)),
                            dropped,
                        )
                        state.pressured = decision.pressured
                        decision.late == true
                    } else false
                } else {
                    val refresh = window?.decorView?.display?.refreshRate?.takeIf { it >= 30f } ?: 60f
                    val target = (1_000_000_000.0 / refresh).toLong()
                    state.pressured = budget.report(duration, target)
                    duration > target * 1.15
                }
                if (late) {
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
    // Separate thermal recovery from frame recovery. A quiet frame stream must
    // not clear a device thermal constraint. Register only for explicit Adaptive hosts.
    if (thermalAware && profile == GlassPerformanceProfile.Adaptive && !inspection && window != null) {
        DisposableEffect(window, state) {
            val manager = window.context.getSystemService(PowerManager::class.java)
            val handler = Handler(Looper.getMainLooper())
            val policy = ThermalPressure()
            var disposed = false
            val recover = object : Runnable {
                override fun run() {
                    if (disposed) return
                    // Re-read current status instead of trusting an old cool callback.
                    val status = runCatching { manager?.currentThermalStatus }.getOrNull() ?: -1
                    val now = SystemClock.elapsedRealtime()
                    state.thermalPressured = policy.update(status, now)
                    state.thermalStatus = policy.status
                    policy.remainingRecoveryMs(now)?.let { handler.postDelayed(this, it.coerceAtLeast(1L)) }
                }
            }
            fun accept(status: Int) {
                if (disposed) return
                val now = SystemClock.elapsedRealtime()
                state.thermalPressured = policy.update(status, now)
                state.thermalStatus = policy.status
                handler.removeCallbacks(recover)
                policy.remainingRecoveryMs(now)?.let { handler.postDelayed(recover, it.coerceAtLeast(1L)) }
            }
            val listener = PowerManager.OnThermalStatusChangedListener { status -> accept(status) }
            val registered = manager != null && runCatching {
                manager.addThermalStatusListener(window.context.mainExecutor, listener)
            }.isSuccess
            if (registered) accept(runCatching { manager?.currentThermalStatus }.getOrNull() ?: -1)
            onDispose {
                disposed = true
                handler.removeCallbacks(recover)
                if (registered) runCatching { manager?.removeThermalStatusListener(listener) }
                state.thermalStatus = null
                state.thermalPressured = false
            }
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
