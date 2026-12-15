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

    enum class Event { StageCapture, BackdropCapture, EffectHit, EffectMiss, EffectUpdate, ShaderCompile, ShaderLookup, LensUniformBatch }
    private val counters = AtomicLongArray(Event.entries.size)
    @Volatile private var enabled = false

    fun start() { Event.entries.forEach { counters.set(it.ordinal, 0) }; enabled = true }
    fun stop(): Map<String, Long> {
        enabled = false
        return Event.entries.associate { it.name to counters.get(it.ordinal) }
    }
    internal fun count(event: Event) { if (enabled) counters.incrementAndGet(event.ordinal) }
}
