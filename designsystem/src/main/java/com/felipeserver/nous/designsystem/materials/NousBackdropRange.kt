package com.felipeserver.nous.designsystem.materials

import kotlin.math.abs
import kotlin.math.pow

/** I03 pure diagnostic. These are provider samples BEFORE the lens, not window
 * pixels. A small grid cannot prove the extrema between sample positions. */
internal data class BackdropSample(val r: Float, val g: Float, val b: Float, val alpha: Float = 1f) {
    val valid: Boolean get() = r.isFinite() && r in 0f..1f && g.isFinite() && g in 0f..1f &&
        b.isFinite() && b in 0f..1f && alpha.isFinite() && alpha in 0f..1f
}

internal fun nousLinearSrgb(c: Float): Float =
    if (c <= .04045f) c / 12.92f else ((c + .055f) / 1.055f).pow(2.4f)

internal fun nousLuminance(sample: BackdropSample): Float =
    .2126f * nousLinearSrgb(sample.r) + .7152f * nousLinearSrgb(sample.g) + .0722f * nousLinearSrgb(sample.b)

/** A bounded envelope must be supplied by the source owner, and must also cover
 * the lens output if used for a protection decision. A diagnostic grid alone
 * returns bounded=false, even if all 144 points appear identical. */
internal fun summarizeBackdrop(samples: List<BackdropSample>, valid: BooleanArray,
    width: Int, height: Int, generation: Long, sampledAtMs: Long,
    base: BackdropSample? = null, envelope: ClosedFloatingPointRange<Float>? = null): BackdropRange? {
    if (width != 12 || height != 12 || samples.size != width * height ||
        valid.size != samples.size || generation < 0 || sampledAtMs < 0) return null
    if (base != null && (!base.valid || base.alpha != 1f)) return null
    val values = FloatArray(samples.size)
    for (i in samples.indices) {
        val s = samples[i]
        if (!valid[i] || !s.valid) return null
        val composite = if (s.alpha == 1f) s else {
            val b = base ?: return null
            val a = s.alpha
            BackdropSample(s.r * a + b.r * (1f-a), s.g * a + b.g * (1f-a), s.b * a + b.b * (1f-a))
        }
        values[i] = nousLuminance(composite)
    }
    var delta = 0f
    var pairs = 0
    for (y in 0 until height) for (x in 0 until width) {
        val i = y * width + x
        if (x + 1 < width) { delta += abs(values[i] - values[i+1]); pairs++ }
        if (y + 1 < height) { delta += abs(values[i] - values[i+width]); pairs++ }
    }
    if (pairs == 0) return null
    val min = values.min()
    val max = values.max()
    val busy = ((delta / pairs - .04f) / .12f).coerceIn(0f, 1f)
    val bounded = envelope != null && envelope.start.isFinite() && envelope.endInclusive.isFinite() &&
        envelope.start in 0f..1f && envelope.endInclusive in envelope.start..1f &&
        envelope.start <= min && envelope.endInclusive >= max
    return BackdropRange(if (bounded) envelope!!.start else min,
        if (bounded) envelope!!.endInclusive else max, busy, generation, sampledAtMs, bounded)
}

internal fun nousWorstContrast(inkY: Float, minY: Float, maxY: Float): Float {
    require(inkY.isFinite() && inkY in 0f..1f && minY.isFinite() && maxY.isFinite() &&
        minY in 0f..1f && maxY in minY..1f)
    val background = inkY.coerceIn(minY, maxY)
    return (maxOf(inkY, background) + .05f) / (minOf(inkY, background) + .05f)
}

/** Generation and monotonic time are owned by the host. No polling, readback,
 * or timer. This state is a diagnostic for I03, not wired to a visible surface. */
internal data class InkRead(val ink: Int, val ratio: Float, val solid: Boolean,
    val lastSampleMs: Long = -1L, val wins: Int = 0, val pendingInk: Int? = null,
    val generation: Long = -1L)

internal fun selectInk(range: BackdropRange?, current: InkRead?, nowMs: Long, generation: Long,
    preferredY: Float, alternateY: Float, solidY: Float): InkRead {
    fun solid(): InkRead {
        val a = nousWorstContrast(preferredY, solidY, solidY)
        val b = nousWorstContrast(alternateY, solidY, solidY)
        return if (a >= 4.5f || a >= b) InkRead(0, a, true) else InkRead(1, b, true)
    }
    if (range?.valid != true || range.generation != generation ||
        range.sampledAtMs > nowMs || nowMs - range.sampledAtMs > 200L) return solid()
    val a = nousWorstContrast(preferredY, range.minY, range.maxY)
    val b = nousWorstContrast(alternateY, range.minY, range.maxY)
    val prior = current?.takeIf { it.generation == generation && !it.solid }
    val currentInk = prior?.ink ?: 0
    val ratio = if (currentInk == 0) a else b
    val other = if (currentInk == 0) b else a
    // Safety overrides the hysteresis; atomic solid fallback, not a fade.
    if (ratio < 4.5f) return solid()
    if (other < maxOf(4.8f, ratio + .5f))
        return InkRead(currentInk, ratio, false, range.sampledAtMs, generation = generation)
    // A second distinct valid reading, at least 200ms after the first.
    // A repeated observation may update the measured ratio but never count as a win.
    if (prior != null && range.sampledAtMs - prior.lastSampleMs < 200L)
        return prior.copy(ratio = ratio)
    val next = 1 - currentInk
    val wins = if (prior?.pendingInk == next) prior.wins + 1 else 1
    return if (wins >= 2) InkRead(next, other, false, range.sampledAtMs, generation = generation)
    else InkRead(currentInk, ratio, false, range.sampledAtMs, wins, next, generation)
}
