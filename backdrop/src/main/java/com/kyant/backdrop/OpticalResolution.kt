package com.kyant.backdrop

import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil

/** Explicit experimental raster target; does not select a rendering profile. */
enum class OpticalResolution(val fraction: Float) {
    Full(1f), ThreeQuarters(.75f), Half(.5f), Quarter(.25f)
}

internal fun OpticalResolution.captureExtent(logical: IntSize): IntSize {
    fun extent(value: Int): Int = if (value <= 0) 0 else
        ceil(value.toDouble() * fraction).toInt().coerceAtLeast(1)
    return IntSize(extent(logical.width), extent(logical.height))
}

/** Squared raster distance converted to squared logical-pixel distance. */
internal fun logicalSpreadMultiplier(rasterScale: Float): Float = 1f / (rasterScale * rasterScale)
