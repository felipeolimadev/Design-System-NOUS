package com.felipeserver.nous.spatial.sample

import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.felipeserver.nous.designsystem.foundation.LocalReduceMotion
import com.felipeserver.nous.designsystem.foundation.NousColors
import androidx.compose.foundation.background

/** Only the illustration or row face is painted. The parent owns input and semantics. */
@Composable
internal fun Modifier.sampleContactFace(source: MutableInteractionSource, shape: Shape): Modifier {
    val focused by source.collectIsFocusedAsState()
    val contact = if (LocalReduceMotion.current) {
        val pressed by source.collectIsPressedAsState()
        if (pressed) Modifier.background(NousColors.Ink.copy(alpha = .06f), shape) else Modifier
    } else {
        Modifier.clip(shape).indication(source, ripple())
    }
    return then(contact).then(if (focused) Modifier.border(2.dp, NousColors.Secondary, shape) else Modifier)
}
