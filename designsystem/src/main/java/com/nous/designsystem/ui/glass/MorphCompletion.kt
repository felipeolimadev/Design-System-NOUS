package com.nous.designsystem.ui.glass

/**
 * Per portal-entry completion. The normal animation and disposal fallback
 * converge here. Mark before calling the owner: it can remove the portal
 * synchronously or reenter completion. Main-thread confined.
 */
internal class MorphCompletion {
    private var completed = false

    fun complete(onGone: () -> Unit) {
        if (completed) return
        completed = true
        onGone()
    }
}
