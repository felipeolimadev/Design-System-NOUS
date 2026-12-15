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
        NativeEffectCreate, NativeEffectCreateCpuNs, EffectLayerAssignment, EffectLayerAssignmentCpuNs,
        EffectUniformBatch, EffectUniformCpuNs, ExportBackdropReuse,
        ScaledBackdropCapture, ScaledBackdropLogicalPixels,
        PrimarySourceDraw, SecondarySourceDraw, SelectionSourceDraw, StaticSecondaryDraw,
        DispersionUniformBatch,
    }
    private val counters = AtomicLongArray(Event.entries.size)
    @Volatile private var enabled = false

    fun start() { Event.entries.forEach { counters.set(it.ordinal, 0) }; enabled = true }
    fun stop(): Map<String, Long> {
        enabled = false
        return Event.entries.associate { it.name to counters.get(it.ordinal) }
    }
    /**
     * Opt-in diagnostic labels for composite controls, not effect quality or
     * actual GPU passes. Call inside the source recording callback (once per
     * invocation); StaticSecondary is native decoration, not optical capture.
     */
    enum class SourceRole { Primary, Secondary, Selection, StaticSecondary }

    fun recordSourceDraw(role: SourceRole) {
        if (!enabled) return
        count(when (role) {
            SourceRole.Primary -> Event.PrimarySourceDraw
            SourceRole.Secondary -> Event.SecondarySourceDraw
            SourceRole.Selection -> Event.SelectionSourceDraw
            SourceRole.StaticSecondary -> Event.StaticSecondaryDraw
        })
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

/** CPU-side duration only. Counts each native factory call, including chain creation. */
internal inline fun <T> measureNativeEffect(create: () -> T): T {
    val started = GlassDiagnostics.beginTiming()
    try {
        return create().also { GlassDiagnostics.count(GlassDiagnostics.Event.NativeEffectCreate) }
    } finally {
        GlassDiagnostics.endTiming(GlassDiagnostics.Event.NativeEffectCreateCpuNs, started)
    }
}

/** Uniform configuration on the caller thread, excluding native effect creation. */
internal inline fun <T> measureEffectUniforms(configure: () -> T): T {
    val started = GlassDiagnostics.beginTiming()
    try {
        return configure().also { GlassDiagnostics.count(GlassDiagnostics.Event.EffectUniformBatch) }
    } finally {
        GlassDiagnostics.endTiming(GlassDiagnostics.Event.EffectUniformCpuNs, started)
    }
}
