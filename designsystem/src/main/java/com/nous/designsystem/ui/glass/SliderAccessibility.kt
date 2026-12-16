package com.nous.designsystem.ui.glass

internal fun validAccessibleSliderRange(range: ClosedFloatingPointRange<Float>): Boolean =
    range.start.isFinite() && range.endInclusive.isFinite() && range.start < range.endInclusive

/** Null denotes an invalid or unchanged accessibility request. */
internal fun accessibleSliderTarget(
    current: Float,
    requested: Float,
    range: ClosedFloatingPointRange<Float>,
): Float? {
    if (!validAccessibleSliderRange(range) || !current.isFinite() || !requested.isFinite()) return null
    val target = requested.coerceIn(range.start, range.endInclusive)
    return target.takeIf { it != current.coerceIn(range.start, range.endInclusive) }
}

/** Keyboard adjustment is five percent of the range per step, in logical value space.
 * Compute in Double to avoid overflow for large but finite Float endpoints.
 */
internal fun keyboardSliderTarget(
    current: Float,
    range: ClosedFloatingPointRange<Float>,
    increase: Boolean,
): Float? {
    if (!validAccessibleSliderRange(range) || !current.isFinite()) return null
    val start = range.start.toDouble()
    val end = range.endInclusive.toDouble()
    val delta = (end - start) * .05
    val requested = (current.toDouble().coerceIn(start, end) +
        if (increase) delta else -delta).coerceIn(start, end).toFloat()
    return accessibleSliderTarget(current, requested, range)
}

/** Left/right follow the visual track; up/down always increase/decrease. */
internal fun horizontalSliderIncrease(towardRight: Boolean, isLtr: Boolean): Boolean =
    towardRight == isLtr
