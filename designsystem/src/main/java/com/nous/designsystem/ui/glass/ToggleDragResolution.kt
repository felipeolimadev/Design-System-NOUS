package com.nous.designsystem.ui.glass

/** Resolve from the synchronous gesture accumulator, never a spring target
 * that may still represent an earlier pointer sample.
 */
internal fun resolveToggleRelease(checked: Boolean, didDrag: Boolean, gestureFraction: Float): Boolean =
    if (didDrag) gestureFraction >= .5f else !checked

/** Apply the last unconsumed horizontal sample as well as MOVE samples. */
internal fun advanceToggleFraction(fraction: Float, dx: Float, width: Float, isLtr: Boolean): Float {
    if (!dx.isFinite() || !width.isFinite() || width <= 0f) return fraction
    return (fraction + (if (isLtr) dx else -dx) / width).coerceIn(0f, 1f)
}
