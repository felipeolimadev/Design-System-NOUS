package com.kyant.backdrop

import androidx.compose.runtime.mutableStateOf
import java.util.concurrent.atomic.AtomicLongArray

/** Experimental switches are process-local, opt-in, and reset on process restart. */
data class GlassExperiments(
    val recordedStage: Boolean = false,
    val effectCache: Boolean = false,
    val selectiveInvalidation: Boolean = false,
)

object GlassDiagnostics {
    private val options = mutableStateOf(GlassExperiments())
    val experiments: GlassExperiments get() = options.value
    fun configure(value: GlassExperiments) { options.value = value }

    enum class Event {
        StageCapture, BackdropCapture, EffectHit, EffectMiss, EffectUpdate, ShaderCompile, ShaderLookup, LensUniformBatch,
        ExportCapture, StageCapturePixels, BackdropCapturePixels, ExportCapturePixels,
        StageRecordCpuNs, BackdropRecordCpuNs, ExportRecordCpuNs, EffectUpdateCpuNs, ShaderCompileCpuNs,
    }
    private val counters = AtomicLongArray(Event.entries.size)
    @Volatile private var enabled = false

    fun start() { Event.entries.forEach { counters.set(it.ordinal, 0) }; enabled = true }
    fun stop(): Map<String, Long> {
        enabled = false
        return Event.entries.associate { it.name to counters.get(it.ordinal) }
    }
    internal fun count(event: Event) { if (enabled) counters.incrementAndGet(event.ordinal) }
    // No clock read, allocation or atomic update while the recorder is inactive.
    internal fun beginTiming(): Long = if (enabled) System.nanoTime() else 0L
    internal fun endTiming(event: Event, started: Long) {
        if (started != 0L && enabled) counters.addAndGet(event.ordinal, (System.nanoTime() - started).coerceAtLeast(0L))
    }
    internal fun pixels(event: Event, width: Int, height: Int) {
        if (enabled) counters.addAndGet(event.ordinal, width.coerceAtLeast(0).toLong() * height.coerceAtLeast(0).toLong())
    }
}
