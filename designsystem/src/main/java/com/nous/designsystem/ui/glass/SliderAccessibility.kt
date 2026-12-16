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
