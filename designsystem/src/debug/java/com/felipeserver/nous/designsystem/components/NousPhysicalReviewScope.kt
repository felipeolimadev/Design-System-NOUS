package com.felipeserver.nous.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.felipeserver.nous.designsystem.motion.LocalNousAcceptedHapticStudy

/** Debug-only bridge for the physical Sample. Never published in the release AAR.
 * Keep candidate selection explicit and scoped to the review specimen. */
@Composable
fun NousPhysicalReviewScope(candidate: Boolean, directionalButton: Boolean = false,
    content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalNousControlStudy provides NousControlStudy(
            if (candidate && directionalButton) NousControlFinish.Directional else NousControlFinish.Current,
            NousControlQuality.Full),
        LocalNousButtonPressureStudy provides candidate,
        LocalNousUnifiedContactStudy provides candidate,
        LocalNousAcceptedHapticStudy provides candidate,
        LocalNousSwitchReliefStudy provides candidate,
        LocalNousInstrumentReliefStudy provides candidate,
        LocalNousDialCrownStudy provides candidate,
        LocalNousMenuOriginStudy provides candidate,
        LocalNousMenuMorphStudy provides candidate,
        LocalNousMenuPolishedStudy provides candidate,
        content = content,
    )
}
