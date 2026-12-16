package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified

/** Optional adjustment material, independent of selection and toggle colors.
 * The outline stays visible during the optical press transition. Null roles
 * preserve the historical rendering; the active track still uses accent.
 */
@Immutable
data class NousSliderAppearance(
    val inactiveTrack: Color? = null,
    val thumbFill: Color? = null,
    val thumbOutline: Color? = null,
) {
    init {
        require(listOfNotNull(inactiveTrack, thumbFill, thumbOutline).all {
            it.isSpecified && it.alpha == 1f
        })
    }
}

val LocalNousSliderAppearance = staticCompositionLocalOf { NousSliderAppearance() }

@Composable
fun ProvideNousSliderAppearance(appearance: NousSliderAppearance, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNousSliderAppearance provides appearance, content = content)
}

internal fun NousSliderAppearance.resolveTrack(legacy: Color): Color = inactiveTrack ?: legacy
internal fun NousSliderAppearance.resolveThumb(): Color = thumbFill ?: Color.White
