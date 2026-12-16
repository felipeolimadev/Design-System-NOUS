package com.nous.designsystem.ui.glass

/** Resolve from the synchronous gesture accumulator, never a spring target
 * that may still represent an earlier pointer sample.
 */
internal fun resolveToggleRelease(checked: Boolean, didDrag: Boolean, gestureFraction: Float): Boolean =
    if (didDrag) gestureFraction >= .5f else !checked
