package com.nous.designsystem.ui.glass

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics

/** Menu content is measured throughout the morph, but not actionable until settled. */
internal val LocalMorphMenuInteractive = staticCompositionLocalOf { true }

internal fun morphMenuReady(shut: Boolean, measured: Boolean, progress: Float, running: Boolean): Boolean =
    !shut && measured && !running && progress >= 1f

/**
 * Keeps the measured content in place while excluding it from the accessibility
 * tree and consuming pointer changes before descendants during the handoff.
 * Standard rows also disable their own click actions. This is not a global
 * focus trap for arbitrary custom menu bodies.
 */
internal fun Modifier.morphMenuInteraction(ready: Boolean): Modifier =
    if (ready) this else clearAndSetSemantics {}.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }
