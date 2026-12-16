package com.nous.designsystem.ui.foundation

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.nous.designsystem.ui.theme.CardTone

/** Optional roles for cards that historically choose their own tone. Caller-provided
 * collection/stack tones remain authoritative. Geometry and text use existing Foundation roles.
 */
@Immutable
data class NousCardAppearance(
    val checklist: CardTone? = null,
    val note: CardTone? = null,
    val voice: CardTone? = null,
    val edge: Color? = null,
    val lightStrength: Float? = null,
    val useToneInClean: Boolean = false,
) {
    init {
        require(edge == null || edge.isSpecified)
        require(lightStrength == null || lightStrength.isFinite() && lightStrength in 0f..1f)
        require(listOfNotNull(checklist, note, voice).all { tone ->
            listOf(tone.top, tone.bottom, tone.ink, tone.accent).all { it.isSpecified && it.alpha == 1f }
        })
    }
}

val LocalNousCardAppearance = staticCompositionLocalOf { NousCardAppearance() }

internal fun cardTone(override: CardTone?, legacy: CardTone): CardTone = override ?: legacy
