package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Component spacing roles, independent of palette, optical quality and font scale.
 * Defaults exactly preserve the previous row/field layout. Optional minimum heights
 * make a product's accessible target policy explicit without modifying old calls.
 */
@Immutable
data class NousSpacing(
    val rowHorizontal: Dp = 18.dp,
    val rowVertical: Dp = 9.dp,
    val rowIconGap: Dp = 14.dp,
    val rowValueGap: Dp = 8.dp,
    val fieldHorizontal: Dp = 16.dp,
    val fieldVertical: Dp = 14.dp,
    val rowMinHeight: Dp? = null,
    val fieldMinHeight: Dp? = null,
) {
    init {
        require(listOf(rowHorizontal, rowVertical, rowIconGap, rowValueGap, fieldHorizontal, fieldVertical)
            .all { it.value.isFinite() && it.value >= 0f })
        require(listOfNotNull(rowMinHeight, fieldMinHeight)
            .all { it.value.isFinite() && it.value >= 48f })
    }
}

val LocalNousSpacing = staticCompositionLocalOf { NousSpacing() }

/** Replaces only the spacing scope; provide above GlassStage for portal content. */
@Composable
fun ProvideNousSpacing(spacing: NousSpacing, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousSpacing provides spacing, content = content)
}
